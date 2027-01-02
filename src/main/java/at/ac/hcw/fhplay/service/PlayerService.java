package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList; 

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Spielt Songs ab und merkt sich, welcher Song geladen ist und ob er gerade läuft.
 * Die Oberfläche beobachtet dafür die beiden Properties.
 */
public class PlayerService {

    private static final Logger LOG = Logger.getLogger(PlayerService.class.getName());

    private final ReadOnlyObjectWrapper<Song> currentSong = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyBooleanWrapper playing = new ReadOnlyBooleanWrapper(false);
        private final ReadOnlyObjectWrapper<Duration> currentTime = new ReadOnlyObjectWrapper<>(Duration.ZERO);
    private final ReadOnlyObjectWrapper<Duration> totalDuration = new ReadOnlyObjectWrapper<>(Duration.ZERO);

    /** Ein MediaPlayer gehört fest zu einer Datei, daher gibt es pro Song einen neuen. */
    private MediaPlayer mediaPlayer;
    private double lautstaerke = 0.5;
    private boolean stumm = false;

    public void setVolume(double volume) {
        lautstaerke = volume;

        if (mediaPlayer != null) {
            mediaPlayer.setVolume(lautstaerke);
        }
    }

    public void setMute(boolean mute) {
        stumm = mute;

        if (mediaPlayer != null) {
            mediaPlayer.setMute(stumm);
        }
    }
    private final List<Song> playlistQueue = new ArrayList<>();
    private int playlistPosition = -1;
    private final ObservableList<Song> waitingQueue = FXCollections.observableArrayList();
    public ObservableList<Song> getWaitingQueue() {
        return FXCollections.unmodifiableObservableList(waitingQueue);
    }

    public void playNext(Song song) {
        if (song != null) {
            waitingQueue.add(0, song);
        }
    }
    
    public void addToQueue(Song song) {
        if (song != null) {
            waitingQueue.add(song);
        }
    }

    public void removeFromQueue(int index) {
        if (index >= 0 && index < waitingQueue.size()) {
            waitingQueue.remove(index);
        }
    }

    /**
     * Pausiert, wenn gerade etwas läuft. Sonst wird der ausgewählte Song gestartet
     * bzw. an derselben Stelle fortgesetzt, falls er schon geladen ist.
     *
     * @param selectedSong ausgewählter Song, {@code null} wenn nichts ausgewählt ist
     */
    public void togglePlayPause(Song selectedSong) {
        if (playing.get()) {
            mediaPlayer.pause();
        } else if (isOtherSong(selectedSong)) {
            play(selectedSong);
        } else if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    /** Startet den Song von Beginn an und ersetzt den bisherigen. */
    public void play(Song song) {
        unload();
        startSong(song);
    }

    public void playFromList(List<Song> songs, int position) {
        if (songs == null || position < 0 || position >= songs.size()) {
            return;
        }

        disposeCurrentPlayer();
        playlistQueue.clear();
        playlistQueue.addAll(songs);
        playlistPosition = position;
        startSong(playlistQueue.get(playlistPosition));
    }

    /** Startet alle Songs einer Playlist nacheinander. */
    public void playPlaylist(List<Song> songs) {
        if (songs == null || songs.isEmpty()) {
            unload();
            return;
        }

        disposeCurrentPlayer();
        playlistQueue.clear();
        playlistQueue.addAll(songs);
        playlistPosition = 0;
        startSong(playlistQueue.get(playlistPosition));
    }

    private void startSong(Song song) {
        try {
            mediaPlayer = createMediaPlayer(song);
        } catch (MediaException e) {
            logPlaybackError(song, e);
            return;
        }
        currentSong.set(song);
        playing.bind(mediaPlayer.statusProperty().isEqualTo(MediaPlayer.Status.PLAYING));
                currentTime.bind(mediaPlayer.currentTimeProperty());
        totalDuration.bind(mediaPlayer.totalDurationProperty());
        mediaPlayer.play();
    }

    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return currentSong.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty playingProperty() {
        return playing.getReadOnlyProperty();
    }

       public ReadOnlyObjectProperty<Duration> currentTimeProperty() {
        return currentTime.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<Duration> totalDurationProperty() {
        return totalDuration.getReadOnlyProperty();
    }

    /** Springt an eine Stelle im aktuellen Song (Spulen). Ohne geladenen Song passiert nichts. */
    public void seek(Duration position) {
        if (mediaPlayer != null && position != null) {
            mediaPlayer.seek(position);
        }
    }

    /** Zeit im Format m:ss, z. B. 1:23. Unbekannte Zeiten werden als 0:00 angezeigt. */
    public static String formatZeit(Duration zeit) {
        if (zeit == null || zeit.isUnknown() || zeit.isIndefinite() || zeit.lessThan(Duration.ZERO)) {
            return "0:00";
        }
        long sekunden = (long) zeit.toSeconds();
        return String.format("%d:%02d", sekunden / 60, sekunden % 60);
    }
     private boolean isOtherSong(Song song) {
        return song != null && !song.equals(currentSong.get());
    }

    private MediaPlayer createMediaPlayer(Song song) {
        MediaPlayer player = new MediaPlayer(new Media(song.file().toUri().toString()));
        player.setVolume(lautstaerke);
        player.setMute(stumm);
        player.setOnEndOfMedia(() -> onSongEnded(player));
        player.setOnError(() -> {
            logPlaybackError(song, player.getError());
            unload();
        });
        return player;
    }

    private void onSongEnded(MediaPlayer player) {
        if (player != mediaPlayer) {
            return;
        }

        if (!waitingQueue.isEmpty()) {
            Song nextSong = waitingQueue.remove(0);
            disposeCurrentPlayer();
            startSong(nextSong);
            return;
        }
        
        if (playlistPosition >= 0 && playlistPosition + 1 < playlistQueue.size()) {
            playlistPosition++;
            disposeCurrentPlayer();
            startSong(playlistQueue.get(playlistPosition));
        } else {
            rewind(player);
        }
    }

    public void nextSong() {
        if (playlistPosition >= 0 && playlistPosition + 1 < playlistQueue.size()) {
            playlistPosition++;
            disposeCurrentPlayer();
            startSong(playlistQueue.get(playlistPosition));
        }
    }

    public void previousSong() {
        if (playlistPosition > 0) {
            playlistPosition--;
            disposeCurrentPlayer();
            startSong(playlistQueue.get(playlistPosition));
        }
    }

    /**
     * Nötig am Songende, weil JavaFX dort im Status PLAYING bleibt. Ohne seek() meldet
     * der Player beim nächsten Abspielen weiter die Endposition.
     */
    private void rewind(MediaPlayer player) {
        player.seek(Duration.ZERO);
        player.stop();
    }

    /** Gibt den aktuellen MediaPlayer frei, danach ist kein Song geladen. */
    private void unload() {
        disposeCurrentPlayer();
        playlistQueue.clear();
        playlistPosition = -1;
    }

    private void disposeCurrentPlayer() {
        if (mediaPlayer == null) {
            return;
        }
        playing.unbind();
        playing.set(false);
                currentTime.unbind();
        currentTime.set(Duration.ZERO);
        totalDuration.unbind();
        totalDuration.set(Duration.ZERO);
        currentSong.set(null);
        mediaPlayer.dispose();
        mediaPlayer = null;
    }

    private void logPlaybackError(Song song, MediaException error) {
        LOG.log(Level.WARNING, "Song kann nicht abgespielt werden: " + song.file(), error);
    }
}
