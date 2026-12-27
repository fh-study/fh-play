package at.ac.hcw.fhplay.controller;

import at.ac.hcw.fhplay.model.Song;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import at.ac.hcw.fhplay.service.MusicImportService;
import java.nio.file.Path;
import java.util.List;
import java.io.IOException;

/**
 * Controller für das Hauptfenster (main-view.fxml).
 * Bibliothek, Wiedergabe usw. kommen in eigenen Tickets dazu.
 */
public class MainController {

        private final MusicImportService musicImportService = new MusicImportService();
        private int aktuellerTitel = -1; 

    @FXML private TableView<Song> songTable;
    @FXML private TableColumn<Song, String> titleColumn;
    @FXML private TableColumn<Song, String> artistColumn;
    @FXML private TableColumn<Song, String> albumColumn;
    @FXML private TableColumn<Song, String> durationColumn;
    @FXML private Label nowPlayingLabel;

    @FXML
    private void initialize() {
        titleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().title()));
        artistColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().artist()));
        albumColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().album()));
        durationColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().formattedDuration()));
        nowPlayingLabel.setText("Nichts wird abgespielt");
    }

@FXML
private void musikImportieren() {
    Path ordner = musicImportService.ordnerAuswaehlen(
        songTable.getScene().getWindow()
    );

    if (ordner != null) {
        try {
            List<Path> dateien = musicImportService.findeMp3Dateien(ordner);

            for (Path datei : dateien) {
                System.out.println(datei);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}  

@FXML
private void naechsterTitel() {
    aktuellerTitel = songTable.getSelectionModel().getSelectedIndex(); 

    if (aktuellerTitel < songTable.getItems().size() - 1) {
        aktuellerTitel++;
        songTable.getSelectionModel().select(aktuellerTitel);
    }
}  

@FXML
private void vorherigerTitel() {
    aktuellerTitel = songTable.getSelectionModel().getSelectedIndex();

    if (aktuellerTitel > 0) {
        aktuellerTitel--;
        songTable.getSelectionModel().select(aktuellerTitel); 
    }
}
}