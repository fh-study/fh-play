package at.ac.hcw.fhplay.controller;

import at.ac.hcw.fhplay.model.Playlist;
import at.ac.hcw.fhplay.model.Song;
import at.ac.hcw.fhplay.service.AlbumService;
import at.ac.hcw.fhplay.service.GenreFilter;
import at.ac.hcw.fhplay.service.Library;
import at.ac.hcw.fhplay.service.LibraryStorage;

import at.ac.hcw.fhplay.service.MusicImportService;
import at.ac.hcw.fhplay.service.PlayerService;
import at.ac.hcw.fhplay.service.SongSearch;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseButton;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Controller für das Hauptfenster (main-view.fxml).
 */
public class MainController {

    private static final String PLAY_SYMBOL = "▶";
    private static final String PAUSE_SYMBOL = "⏸";
    private static final int HUNDRED = 100;

    private final MusicImportService musicImportService = new MusicImportService();
    private final Library library = new Library();
        private final LibraryStorage libraryStorage = new LibraryStorage();
    private final PlayerService playerService = new PlayerService();
    private int aktuellerTitel = -1;

    @FXML private TableView<Song> songTable;
    @FXML private TextField searchField;
    @FXML private MenuButton genreFilterButton;
    /** Im Genre-Filter angehakte Genres; leer = alle Genres. */
    private final Set<String> ausgewaehlteGenres = new HashSet<>();
    @FXML private TableColumn<Song, String> titleColumn;
    @FXML private TableColumn<Song, String> artistColumn;
    @FXML private TableColumn<Song, String> albumColumn;
    @FXML private TableColumn<Song, Duration> durationColumn;
    @FXML private Label nowPlayingLabel;
    @FXML private Slider volumeSlider;
    @FXML private ToggleButton muteButton;

    @FXML private ListView<Playlist> playlistList;
    @FXML private Button playPauseButton;
        @FXML private Slider progressSlider;
    @FXML private Label timeLabel;
    @FXML private Button playlistPlayButton;
    @FXML private Button playlistRemoveSongButton;
    @FXML private ListView<String> albumList;
    @FXML private Button albumPlayButton;
    private final ObservableList<String> albumNamen = FXCollections.observableArrayList();
    private Consumer<Song> onPlayRequested;

    /** Aktuell angezeigte Songs (Bibliothek oder Playlist), gefiltert durch das Suchfeld. */
    private FilteredList<Song> angezeigteSongs;
    private final Label leerHinweis = new Label();
    private String leerText = "";

    @FXML
    private void initialize() {
                // gespeicherte Bibliothek laden und ab jetzt bei jeder Änderung speichern
        libraryStorage.load().forEach(library::addSong);
        library.songs().addListener((ListChangeListener<Song>) change -> libraryStorage.save(library.songs()));

        titleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().title()));
        artistColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().artist()));
        albumColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().album()));
        durationColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().duration()));
        durationColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Duration duration, boolean empty) {
                super.updateItem(duration, empty);
                setText(empty || duration == null ? null : Song.formatDuration(duration));
            }
        });

        songTable.setPlaceholder(leerHinweis);
        searchField.textProperty().addListener((obs, alt, neu) -> sucheAnwenden());
        zeigeSongs(library.songs(), "Noch keine Musik importiert");
        songTable.setRowFactory(table -> {
                        TableRow<Song> row = new TableRow<>() {
                @Override
                protected void updateItem(Song song, boolean empty) {
                    super.updateItem(song, empty);
                    // gelöschte/verschobene Datei -> Zeile ausgegraut markieren
                    boolean fehlt = !empty && song != null && LibraryStorage.dateiFehlt(song);
                    setStyle(fehlt ? "-fx-opacity: 0.5;" : "");
                    setTooltip(fehlt ? new Tooltip("Datei nicht gefunden") : null);
                }
            };
            ContextMenu contextMenu = new ContextMenu();
            Menu playlistMenu = new Menu("Zu Playlist hinzufügen");
            contextMenu.getItems().add(playlistMenu);
            row.setOnContextMenuRequested(event -> {
                playlistMenu.getItems().clear();
                for (Playlist playlist : library.playlists()) {
                    MenuItem item = new MenuItem(playlist.name());
                    item.setOnAction(action -> {
                        if (!row.isEmpty()) {
                            playlist.addSong(row.getItem());
                        }
                    });
                    playlistMenu.getItems().add(item);
                }
                if (library.playlists().isEmpty()) {
                    MenuItem item = new MenuItem("Keine Playlists vorhanden");
                    item.setDisable(true);
                    playlistMenu.getItems().add(item);
                }
            });
            row.setContextMenu(contextMenu);
            row.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY
                        && event.getClickCount() == 2
                        && !row.isEmpty()) {
                    if (onPlayRequested != null) {
                        onPlayRequested.accept(row.getItem());
                    } else {
                        playerService.playFromList(songTable.getItems(), row.getIndex());
                    }
                }
            });
            return row;
        });
        volumeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            playerService.setVolume(newValue.doubleValue() / HUNDRED);
        });
        muteButton.selectedProperty().addListener((observable, oldValue, newValue) -> {
            playerService.setMute(newValue);
            muteButton.setText(newValue ? "🔇" : "🔊");
    });
        bindPlayerControls();
        bindProgress();
        playlistList.setItems(library.playlists());
        playlistList.getSelectionModel().selectedItemProperty().addListener(
                (observable, altePlaylist, neuePlaylist) -> {
                    if (neuePlaylist == null) {
                        zeigeSongs(library.songs(), "Noch keine Musik importiert");
                    } else {
                        albumList.getSelectionModel().clearSelection();
                        zeigeSongs(neuePlaylist.songs(), "Noch keine Songs in dieser Playlist");
                    }
                });
        playlistPlayButton.disableProperty().bind(
                playlistList.getSelectionModel().selectedItemProperty().isNull());
        playlistRemoveSongButton.disableProperty().bind(
                playlistList.getSelectionModel().selectedItemProperty().isNull()
                        .or(songTable.getSelectionModel().selectedItemProperty().isNull()));
        bindAlben();
        bindGenreFilter();
    }

    /** Genre-Filter: Menü mit allen Genres zum Anhaken (mehrere gleichzeitig möglich). */
    private void bindGenreFilter() {
        genresAktualisieren();
        library.songs().addListener((ListChangeListener<Song>) change -> genresAktualisieren());
    }

    /** Baut das Genre-Menü neu auf, z. B. nach einem Import; angehakte Genres bleiben angehakt. */
    private void genresAktualisieren() {
        List<String> genres = GenreFilter.genres(library.songs());
        ausgewaehlteGenres.retainAll(genres);

        MenuItem alle = new MenuItem("Alle Genres");
        alle.setOnAction(event -> {
            ausgewaehlteGenres.clear();
            genresAktualisieren();
            sucheAnwenden();
        });
        genreFilterButton.getItems().setAll(alle, new SeparatorMenuItem());

        for (String genre : genres) {
            CheckMenuItem item = new CheckMenuItem(genre);
            item.setSelected(ausgewaehlteGenres.contains(genre));
            item.setOnAction(event -> {
                if (item.isSelected()) {
                    ausgewaehlteGenres.add(genre);
                } else {
                    ausgewaehlteGenres.remove(genre);
                }
                genreButtonTextAktualisieren();
                sucheAnwenden();
            });
            genreFilterButton.getItems().add(item);
        }
        genreButtonTextAktualisieren();
    }

    private void genreButtonTextAktualisieren() {
        genreFilterButton.setText(ausgewaehlteGenres.isEmpty()
                ? "Genre"
                : "Genre (" + ausgewaehlteGenres.size() + ")");
    }

    /** Album-Ansicht: Liste aller Alben; Klick zeigt die Songs des Albums in Track-Reihenfolge. */
    private void bindAlben() {
        albumList.setItems(albumNamen);
        albenAktualisieren();
        library.songs().addListener((ListChangeListener<Song>) change -> albenAktualisieren());
        albumList.getSelectionModel().selectedItemProperty().addListener((obs, altesAlbum, album) -> {
            if (album != null) {
                playlistList.getSelectionModel().clearSelection();
                songTable.getSortOrder().clear(); // Track-Reihenfolge statt Spaltensortierung
                zeigeSongs(FXCollections.observableArrayList(AlbumService.songsVonAlbum(library.songs(), album)),
                        "Keine Songs in diesem Album");
            }
        });
        albumPlayButton.disableProperty().bind(albumList.getSelectionModel().selectedItemProperty().isNull());
    }

    /** Baut die Albumliste neu auf, z. B. nach einem Import; die Auswahl bleibt erhalten. */
    private void albenAktualisieren() {
        String ausgewaehlt = albumList.getSelectionModel().getSelectedItem();
        albumNamen.setAll(AlbumService.alben(library.songs()));
        if (ausgewaehlt != null && albumNamen.contains(ausgewaehlt)) {
            albumList.getSelectionModel().select(ausgewaehlt);
        }
    }

    /** Spielt das ausgewählte Album komplett in Track-Reihenfolge ab. */
    @FXML
    private void albumAbspielen() {
        String album = albumList.getSelectionModel().getSelectedItem();
        if (album != null) {
            List<Song> songs = AlbumService.songsVonAlbum(library.songs(), album);
            if (!songs.isEmpty()) {
                playerService.playPlaylist(songs);
            }
        }
    }

    /** Zeigt die Songs in der Tabelle an: gefiltert durch die Suche, sortierbar per Spaltenklick. */
    private void zeigeSongs(ObservableList<Song> songs, String textWennLeer) {
        angezeigteSongs = new FilteredList<>(songs);
        SortedList<Song> sortiert = new SortedList<>(angezeigteSongs);
        sortiert.comparatorProperty().bind(songTable.comparatorProperty());
        songTable.setItems(sortiert);
        leerText = textWennLeer;
        sucheAnwenden();
    }

    /** Filtert die Tabelle während der Eingabe; zeigt einen Hinweis, wenn nichts gefunden wird. */
    private void sucheAnwenden() {
        String suchtext = searchField.getText();
        Set<String> genres = Set.copyOf(ausgewaehlteGenres);
        angezeigteSongs.setPredicate(song -> SongSearch.passt(song, suchtext) && GenreFilter.passt(song, genres));
        if (!SongSearch.istLeer(suchtext)) {
            leerHinweis.setText("Keine Songs gefunden für „" + suchtext.trim() + "“");
        } else if (!genres.isEmpty()) {
            leerHinweis.setText("Keine Songs im ausgewählten Genre");
        } else {
            leerHinweis.setText(leerText);
        }
    }

    /** Fortschrittsleiste und Zeitanzeige folgen dem PlayerService; Klicken oder Ziehen spult. */
    private void bindProgress() {
        progressSlider.setMin(0);
        progressSlider.setMax(1);
        progressSlider.setValue(0);

        playerService.totalDurationProperty().addListener((obs, alt, neu) -> {
            double sekunden = (neu == null || neu.isUnknown() || neu.isIndefinite()) ? 0 : neu.toSeconds();
            progressSlider.setMax(Math.max(sekunden, 1));
            zeitAnzeigeAktualisieren();
        });
        playerService.currentTimeProperty().addListener((obs, alt, neu) -> {
            if (!progressSlider.isValueChanging()) {
                progressSlider.setValue(neu == null ? 0 : neu.toSeconds());
            }
            zeitAnzeigeAktualisieren();
        });

        // Ziehen: beim Loslassen an die neue Stelle springen
        progressSlider.valueChangingProperty().addListener((obs, alt, ziehtGerade) -> {
            if (!ziehtGerade) {
                playerService.seek(javafx.util.Duration.seconds(progressSlider.getValue()));
            }
        });
        // Klicken: sofort an die Stelle springen
        progressSlider.setOnMouseReleased(event ->
                playerService.seek(javafx.util.Duration.seconds(progressSlider.getValue())));

        progressSlider.disableProperty().bind(playerService.currentSongProperty().isNull());
    }

    private void zeitAnzeigeAktualisieren() {
        timeLabel.setText(PlayerService.formatZeit(playerService.currentTimeProperty().get())
                + " / " + PlayerService.formatZeit(playerService.totalDurationProperty().get()));
    }

    @FXML
    private void togglePlayPause() {
        Song selectedSong = songTable.getSelectionModel().getSelectedItem();

        if (!playerService.playingProperty().get() && selectedSong != null && !selectedSong.equals(playerService.currentSongProperty().get())) {
            playerService.playFromList(songTable.getItems(), songTable.getSelectionModel().getSelectedIndex());
        } else {
            playerService.togglePlayPause(selectedSong);
        }
    }

    @FXML
    private void naechsterTitel() {
        playerService.nextSong();
    }

    @FXML
    private void vorherigerTitel() {
        playerService.previousSong();
    }

    /** Leiste folgt dem PlayerService, statt den Zustand selbst mitzuführen. */
    private void bindPlayerControls() {
        playPauseButton.textProperty().bind(
                playerService.playingProperty().map(playing -> playing ? PAUSE_SYMBOL : PLAY_SYMBOL));
        playPauseButton.disableProperty().bind(
                songTable.getSelectionModel().selectedItemProperty().isNull()
                        .and(playerService.currentSongProperty().isNull()));
        nowPlayingLabel.textProperty().bind(
                playerService.currentSongProperty().map(Song::title).orElse("Nichts wird abgespielt"));
    }

    public void setOnPlayRequested(Consumer<Song> onPlayRequested) {
        this.onPlayRequested = Objects.requireNonNull(onPlayRequested);
    }

    @FXML
    private void musikImportieren() {
        Window window = songTable.getScene().getWindow();
        List<Path> dateien = musicImportService.mp3DateienAuswaehlen(window);
        importSongs(dateien);
    }

    @FXML
    private void ordnerImportieren() {
        Window window = songTable.getScene().getWindow();
        Path ordner = musicImportService.ordnerAuswaehlen(window);
        if (ordner == null) {
            return;
        }

        try {
            List<Path> dateien = musicImportService.findeMp3Dateien(ordner);
            if (dateien.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Keine MP3-Dateien gefunden");
                alert.setHeaderText(null);
                alert.setContentText("Im ausgewählten Ordner wurden keine MP3-Dateien gefunden.");
                alert.showAndWait();
                return;
            }
            importSongs(dateien);
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Import fehlgeschlagen");
            alert.setHeaderText("Ordner konnte nicht gelesen werden");
            alert.setContentText(ordner + System.lineSeparator() + exception.getMessage());
            alert.showAndWait();
        }
    }

    private void importSongs(List<Path> dateien) {
        for (Path datei : dateien) {
            musicImportService.ladeSong(datei, library::addSong, exception -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Import fehlgeschlagen");
                alert.setHeaderText("MP3-Datei konnte nicht geladen werden");
                alert.setContentText(datei + System.lineSeparator() + exception.getMessage());
                alert.showAndWait();
            });
        }
    }

    @FXML
    private void playlistErstellen() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Neue Playlist");
        dialog.setHeaderText("Playlist erstellen");
        dialog.setContentText("Name:");

        dialog.showAndWait().ifPresent(name -> {
            String bereinigterName = name.trim();
            if (bereinigterName.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Ungültiger Name");
                alert.setHeaderText(null);
                alert.setContentText("Bitte einen Namen für die Playlist eingeben.");
                alert.showAndWait();
                return;
            }
            library.addPlaylist(bereinigterName);
        });
    }

    @FXML
    private void playlistLoeschen() {
        Playlist ausgewaehlt = playlistList.getSelectionModel().getSelectedItem();
        if (ausgewaehlt != null) {
            library.removePlaylist(ausgewaehlt);
        }
    }

    @FXML
    private void bibliothekAnzeigen() {
        albumList.getSelectionModel().clearSelection();
        playlistList.getSelectionModel().clearSelection();
        zeigeSongs(library.songs(), "Noch keine Musik importiert");
    }

    @FXML
    private void playlistSongEntfernen() {
        Playlist ausgewaehlt = playlistList.getSelectionModel().getSelectedItem();
        Song song = songTable.getSelectionModel().getSelectedItem();
        if (ausgewaehlt != null && song != null) {
            ausgewaehlt.removeSong(song);
        }
    }

    @FXML
    private void playlistAbspielen() {
        Playlist ausgewaehlt = playlistList.getSelectionModel().getSelectedItem();
        if (ausgewaehlt != null && !ausgewaehlt.songs().isEmpty()) {
            playerService.playPlaylist(ausgewaehlt.songs());
        }
    }
}
