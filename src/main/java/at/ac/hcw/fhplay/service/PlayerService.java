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

import java.util.ArrayList;
import java.util.Collections;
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

    /** Ein MediaPlayer gehört fest zu einer Datei, daher gibt es pro Song einen neuen. */
    private MediaPlayer mediaPlayer;
    private final List<Song> playlistQueue = new ArrayList<>();
    private final List<Song> originalQueue = new ArrayList<>();
    private int playlistPosition = -1;

    private boolean shuffleEnabled = false; 

    public enum RepeatMode {
        OFF, ALL, ONE
    }

    private RepeatMode repeatMode = RepeatMode.OFF;

    public void setShuffle(boolean enabled) {
        shuffleEnabled = enabled;

        if (playlistPosition >= 0) {
            if (shuffleEnabled) {
                Collections.shuffle(
                playlistQueue.subList(playlistPosition + 1, playlistQueue.size())
            );
    
            } else {
                Song current = currentSong.get();

                playlistQueue.clear();
                playlistQueue.addAll(originalQueue);

                playlistPosition = playlistQueue.indexOf(current);
            }
        }
    }
    public boolean isShuffleEnabled() {
        return shuffleEnabled;
    }

    public void setRepeatMode(RepeatMode mode) {
        repeatMode = mode;
    }

    public RepeatMode getRepeatMode() {
        return repeatMode; 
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

    /** Startet alle Songs einer Playlist nacheinander. */
    public void playPlaylist(List<Song> songs) {
        if (songs == null || songs.isEmpty()) {
            unload();
            return;
        }

        disposeCurrentPlayer();
        playlistQueue.clear();
        playlistQueue.addAll(songs);
        originalQueue.clear();
        originalQueue.addAll(songs);
        
        if (shuffleEnabled) {
            Collections.shuffle(playlistQueue);
        }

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
        mediaPlayer.play();
    }

    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return currentSong.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty playingProperty() {
        return playing.getReadOnlyProperty();
    }

    private boolean isOtherSong(Song song) {
        return song != null && !song.equals(currentSong.get());
    }

    private MediaPlayer createMediaPlayer(Song song) {
        MediaPlayer player = new MediaPlayer(new Media(song.file().toUri().toString()));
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
        if (repeatMode == RepeatMode.ONE) {
            player.seek(Duration.ZERO);
            player.play();
            return;
        }
        if (playlistPosition >= 0 && playlistPosition + 1 < playlistQueue.size()) {
            playlistPosition++;
            disposeCurrentPlayer();
            startSong(playlistQueue.get(playlistPosition));
        } else if (repeatMode == RepeatMode.ALL && !playlistQueue.isEmpty()) {
            
            if (shuffleEnabled) {
                Collections.shuffle(playlistQueue);

                if (playlistQueue.size() > 1 && playlistQueue.get(0).equals(currentSong.get())) {
                    Collections.swap(playlistQueue, 0, 1);
                }
            }

            playlistPosition = 0; 
            disposeCurrentPlayer();
            startSong(playlistQueue.get(playlistPosition));
        } else {
            rewind(player);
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
        originalQueue.clear();
        playlistPosition = -1;
    }

    private void disposeCurrentPlayer() {
        if (mediaPlayer == null) {
            return;
        }
        playing.unbind();
        playing.set(false);
        currentSong.set(null);
        mediaPlayer.dispose();
        mediaPlayer = null;
    }

    private void logPlaybackError(Song song, MediaException error) {
        LOG.log(Level.WARNING, "Song kann nicht abgespielt werden: " + song.file(), error);
    }
}
