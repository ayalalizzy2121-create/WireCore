package hn.unah.choluteca.lab;

import hn.unah.choluteca.lab.util.UiUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Punto de entrada JavaFX del Sistema de Préstamos de Laboratorio - UNAH Choluteca.
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("WireCore — UNAH Choluteca | Control de Préstamos de Laboratorio");
        UiUtil.createWireCoreWindowIcon().ifPresent(icon -> primaryStage.getIcons().setAll(icon));
        showLogin();
        primaryStage.show();
    }

    public static void showLogin() throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(
                MainApp.class.getResource("/fxml/LoginView.fxml")));
        UiUtil.enhanceInteractiveControls(root);
        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(Objects.requireNonNull(
                MainApp.class.getResource("/css/styles.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

    public static void showMainLayout() throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(
                MainApp.class.getResource("/fxml/MainLayoutView.fxml")));
        UiUtil.enhanceInteractiveControls(root);
        Scene scene = new Scene(root, 1320, 800);
        scene.getStylesheets().add(Objects.requireNonNull(
                MainApp.class.getResource("/css/styles.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.centerOnScreen();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
