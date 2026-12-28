package at.ac.hcw.fhplay.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Objects;

/**
 * Eine benannte Playlist mit ihren Songs.
 */
public class Playlist {

    private final String name;
    private final ObservableList<Song> songs = FXCollections.observableArrayList();

    public Playlist(String name) {
        this.name = Objects.requireNonNull(name).trim();
        if (this.name.isEmpty()) {
            throw new IllegalArgumentException("Der Playlistname darf nicht leer sein");
        }
    }

    public String name() {
        return name;
    }

    public ObservableList<Song> songs() {
        return songs;
    }

    public void addSong(Song song) {
        Objects.requireNonNull(song);
        if (!songs.contains(song)) {
            songs.add(song);
        }
    }

    public void removeSong(Song song) {
        songs.remove(song);
    }

    @Override
    public String toString() {
        return name;
    }
}
