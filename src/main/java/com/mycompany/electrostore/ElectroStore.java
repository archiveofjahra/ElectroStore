package com.mycompany.electrostore;

import com.mycompany.electrostore.controller.DashboardController;
import com.mycompany.electrostore.controller.LoginController;
import com.mycompany.electrostore.model.ElectroStoreModel;
import com.mycompany.electrostore.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class ElectroStore extends Application {

    private static final String PATH_LOGIN_FXML = "/com/mycompany/electrostore/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/com/mycompany/electrostore/DashboardView.fxml";

    private ElectroStoreModel model;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.model = new ElectroStoreModel("ElectroStore Way Kanan");
        try {
            model.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanPeringatan("Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage());
        }

        primaryStage.setOnCloseRequest(event -> {
            boolean keluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Simpan & Tutup Aplikasi",
                    "Apakah Anda ingin menyimpan data ke file biner sebelum keluar?"
            );
            if (keluar) {
                try {
                    model.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.tampilkanError("Gagal Menyimpan", e.getMessage());
                }
            } else {
                event.consume();
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 300);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("ElectroStore — Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanError("Kesalahan Memuat View", "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.initData(model, namaPetugas, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 920, 620);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanBiner
            );

            primaryStage.setTitle("ElectroStore — Aplikasi Manajemen Inventaris & Sewa (Modul 15 MVC)");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(820);
            primaryStage.setMinHeight(540);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanError("Kesalahan Memuat View", "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
