package hn.unah.choluteca.lab;

import hn.unah.choluteca.lab.util.UiUtil;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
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
        Platform.runLater(() -> primaryStage.setMaximized(true));
    }

    public static void showLogin() throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(
                MainApp.class.getResource("/fxml/LoginView.fxml")));
        UiUtil.enhanceInteractiveControls(root);
        applySceneMaximized(root, 900, 600);
    }

    public static void showMainLayout() throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(
                MainApp.class.getResource("/fxml/MainLayoutView.fxml")));
        UiUtil.enhanceInteractiveControls(root);
        applySceneMaximized(root, 1060, 680);
    }

    private static void applySceneMaximized(Parent root, double minW, double minH) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        boolean preserveCurrentSize = primaryStage.isShowing() && primaryStage.getScene() != null;
        double initW = preserveCurrentSize
                ? primaryStage.getScene().getWidth()
                : Math.min(1280, bounds.getWidth() * 0.90);
        double initH = preserveCurrentSize
                ? primaryStage.getScene().getHeight()
                : Math.min(780, bounds.getHeight() * 0.88);

        Scene scene = new Scene(root, initW, initH);
        scene.getStylesheets().add(Objects.requireNonNull(
                MainApp.class.getResource("/css/styles.css")).toExternalForm());

        primaryStage.setResizable(true);
        primaryStage.setMinWidth(Math.min(minW, bounds.getWidth() * 0.85));
        primaryStage.setMinHeight(Math.min(minH, bounds.getHeight() * 0.80));
        primaryStage.setScene(scene);
        if (!primaryStage.isShowing()) {
            primaryStage.centerOnScreen();
        }
        primaryStage.setMaximized(true);
        Platform.runLater(() -> primaryStage.setMaximized(true));
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
