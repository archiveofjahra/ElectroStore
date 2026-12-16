package com.mycompany.electrostore;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ElectroStore extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardView.fxml"));
            Parent root = loader.load();
            DashboardController controller = loader.getController();

            Scene scene = new Scene(root, 920, 620);
            primaryStage.setTitle("ElectroStore — Aplikasi Manajemen Inventaris & Sewa (Modul 14)");
            primaryStage.setScene(scene);

            primaryStage.setOnCloseRequest(event -> {
                boolean keluar = DialogHelper.tampilkanKonfirmasi(
                        "Konfirmasi Keluar",
                        "Simpan & Tutup Aplikasi",
                        "Apakah Anda ingin menyimpan data ke file biner sebelum keluar?"
                );
                if (keluar) {
                    controller.handleSimpanBiner();
                } else {
                    event.consume();
                }
            });

            primaryStage.show();
        } catch (IOException e) {
            DialogHelper.tampilkanError("Gagal Memuat FXML",
                    "Pastikan DashboardView.fxml berada di resources/com/mycompany/electrostore/\nDetail: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
