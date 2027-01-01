package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


/** Speichert die Bibliothek als JSON-Datei und lädt sie beim Start wieder. */
public class LibraryStorage {

    private static final Logger LOG = Logger.getLogger(LibraryStorage.class.getName());

    /** Standardort: <Benutzerordner>/.fh-play/library.json */
    public static final Path DEFAULT_FILE =
            Path.of(System.getProperty("user.home"), ".fh-play", "library.json");

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;

    public LibraryStorage() {
        this(DEFAULT_FILE);
    }

    public LibraryStorage(Path file) {
        this.file = file;
    }

    /** Schreibt alle Songs in die JSON-Datei. */
    public void save(List<Song> songs) {
        List<SongEntry> entries = new ArrayList<>();
        for (Song song : songs) {
            entries.add(SongEntry.from(song));
        }
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, gson.toJson(entries), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Bibliothek konnte nicht gespeichert werden: " + file, e);
        }
    }

    /** Liest die Songs aus der JSON-Datei. Fehlt die Datei oder ist sie defekt, kommt eine leere Liste zurück. */
    public List<Song> load() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            List<SongEntry> entries = gson.fromJson(json, new TypeToken<List<SongEntry>>() {}.getType());
            if (entries == null) {
                return List.of();
            }
            List<Song> songs = new ArrayList<>();
            for (SongEntry entry : entries) {
                songs.add(entry.toSong());
            }
            return songs;
        } catch (IOException | RuntimeException e) {
            // defekte Datei -> kein Absturz, leere Bibliothek
            LOG.log(Level.WARNING, "Bibliothek konnte nicht geladen werden: " + file, e);
            return List.of();
        }
    }

        /** Merkt sich die importierten Musikordner (folders.json neben library.json). */
    public void saveFolders(List<Path> folders) {
        List<String> entries = new ArrayList<>();
        for (Path folder : folders) {
            entries.add(folder.toString());
        }
        Path foldersFile = file.resolveSibling("folders.json");
        try {
            Path parent = foldersFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(foldersFile, gson.toJson(entries), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Ordnerliste konnte nicht gespeichert werden: " + foldersFile, e);
        }
    }

    /** Liest die gemerkten Musikordner. Fehlt die Datei oder ist sie defekt, kommt eine leere Liste zurück. */
    public List<Path> loadFolders() {
        Path foldersFile = file.resolveSibling("folders.json");
        if (!Files.exists(foldersFile)) {
            return List.of();
        }
        try {
            String json = Files.readString(foldersFile, StandardCharsets.UTF_8);
            List<String> entries = gson.fromJson(json, new TypeToken<List<String>>() {}.getType());
            if (entries == null) {
                return List.of();
            }
            List<Path> folders = new ArrayList<>();
            for (String entry : entries) {
                folders.add(Path.of(entry));
            }
            return folders;
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.WARNING, "Ordnerliste konnte nicht geladen werden: " + foldersFile, e);
            return List.of();
        }
    }
    
    
        /** Merkt sich einen weiteren Musikordner (ohne doppelte Einträge). */
    public void addFolder(Path ordner) {
        List<Path> folders = new ArrayList<>(loadFolders());
        if (!folders.contains(ordner)) {
            folders.add(ordner);
            saveFolders(folders);
        }
    }/** true, wenn die Audiodatei des Songs gelöscht oder verschoben wurde. */
    public static boolean dateiFehlt(Song song) {
        return !Files.exists(song.file());
    }

    /** So steht ein Song in der JSON-Datei (nur einfache Typen). */
    private record SongEntry(String file, String title, String artist, String album, long durationMillis) {

        static SongEntry from(Song song) {
            return new SongEntry(song.file().toString(), song.title(), song.artist(), song.album(),
                    song.duration().toMillis());
        }

        Song toSong() {
            return new Song(Path.of(file), title, artist, album, Duration.ofMillis(durationMillis));
        }
    }
}