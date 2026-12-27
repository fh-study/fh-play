package at.ac.hcw.fhplay.service;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.List;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;

public class MusicImportService {
    public boolean istMp3Datei(Path datei) {
    String dateiname = datei.getFileName().toString().toLowerCase();
    return dateiname.endsWith(".mp3");
}

public List<Path> findeMp3Dateien(Path ordner) throws IOException {
    try (var dateien = Files.walk(ordner)) {
        return dateien
                .filter(Files::isRegularFile)
                .filter(this::istMp3Datei)
                .toList();
    }
}
public Path ordnerAuswaehlen(Window fenster) {
    DirectoryChooser auswahl = new DirectoryChooser();
    auswahl.setTitle("Musikordner auswählen");

    java.io.File ordner = auswahl.showDialog(fenster);

    if (ordner == null) {
        return null;
    }

    return ordner.toPath();
}
}
