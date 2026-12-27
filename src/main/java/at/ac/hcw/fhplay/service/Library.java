package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import java.nio.file.Path;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Library {

    private final ObservableList<Song> songs = FXCollections.observableArrayList();
    private final ObservableList<Song> readOnlySongs = FXCollections.unmodifiableObservableList(songs);

    /** Leseansicht der Songs, die Änderungen mitbekommt. Neue Songs nur über {@link #addSong(Song)}. */
    public ObservableList<Song> songs() {
        return readOnlySongs;
    }

    public void addSong(Song song) {
        songs.add(song);
    }
    
    /** true, wenn dieselbe Datei schon in der Bibliothek ist (verhindert Duplikate). */
    public boolean containsFile(Path file) {
        Path gesucht = file.toAbsolutePath().normalize();
        for (Song song : songs) {
            if (song.file().toAbsolutePath().normalize().equals(gesucht)) {
                return true;
            }
        }
        return false;
    }
}
