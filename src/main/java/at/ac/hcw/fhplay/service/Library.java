package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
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
}
