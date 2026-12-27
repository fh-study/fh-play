package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Library {

    private final ObservableList<Song> songs = FXCollections.observableArrayList();

    public ObservableList<Song> songs() {
        return songs;
    }

    public void addSong(Song song) {
        songs.add(song);
    }
}
