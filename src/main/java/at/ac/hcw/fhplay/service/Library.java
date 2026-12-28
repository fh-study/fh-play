package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Playlist;
import at.ac.hcw.fhplay.model.Song;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Library {

    private final ObservableList<Song> songs = FXCollections.observableArrayList();
    private final ObservableList<Playlist> playlists = FXCollections.observableArrayList();
    private final ObservableList<Song> readOnlySongs = FXCollections.unmodifiableObservableList(songs);
    private final ObservableList<Song> favoriteSongs = FXCollections.observableArrayList();

    /** Leseansicht der Songs, die Änderungen mitbekommt. Neue Songs nur über {@link #addSong(Song)}. */
    public ObservableList<Song> songs() {
        return readOnlySongs;
    }

    public ObservableList<Song> favoriteSongs() {
        return FXCollections.unmodifiableObservableList(favoriteSongs);
    }

    public void addFavorite(Song song) {
        if (song != null && !favoriteSongs.contains(song)) {
            favoriteSongs.add(song);
        }
    }

    public void removeFavorite(Song song) {
        favoriteSongs.remove(song);
    }

    public boolean isFavorite(Song song) {
        return favoriteSongs.contains(song);
    }

    public void toggleFavorite(Song song) {
        if (isFavorite(song)) {
            removeFavorite(song);
        } else {
            addFavorite(song);
        }
    }

    public void addSong(Song song) {
        songs.add(song);
    }

    public ObservableList<Playlist> playlists() {
        return playlists;
    }

    public Playlist addPlaylist(String name) {
        Playlist playlist = new Playlist(name);
        playlists.add(playlist);
        return playlist;
    }

    public void addPlaylist(Playlist playlist) {
        playlists.add(playlist);
    }

    public void removePlaylist(Playlist playlist) {
        playlists.remove(playlist);
    }
}
