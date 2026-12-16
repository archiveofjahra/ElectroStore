package com.mycompany.electrostore.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public class DialogHelper {

    public static void tampilkanInfo(String judul, String pesan) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void tampilkanPeringatan(String judul, String pesan) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle(judul);
        alert.setHeaderText("Perhatian");
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void tampilkanError(String judul, String pesan) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(judul);
        alert.setHeaderText("Terjadi Kesalahan");
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> tampilkanInputTeks(String judul, String header, String konten, String defaultVal) {
        TextInputDialog dialog = new TextInputDialog(defaultVal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(konten);
        return dialog.showAndWait();
    }

    public static Optional<String> tampilkanPilihan(String judul, String header, String konten, List<String> opsi) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(opsi.get(0), opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(konten);
        return dialog.showAndWait();
    }
}
