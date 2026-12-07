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
        UiUtil.applyWindowIcon(primaryStage);
        showLogin();
        primaryStage.show();
        Platform.runLater(() -> {
            if (!primaryStage.isMaximized()) {
                primaryStage.setMaximized(true);
            }
        });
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
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(Math.min(minW, bounds.getWidth() * 0.80));
        primaryStage.setMinHeight(Math.min(minH, bounds.getHeight() * 0.78));

        if (primaryStage.getScene() == null) {
            double restoreW = Math.min(1200, bounds.getWidth() * 0.92);
            double restoreH = Math.min(740, bounds.getHeight() * 0.90);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(
                    MainApp.class.getResource("/css/styles.css")).toExternalForm());
            primaryStage.setWidth(restoreW);
            primaryStage.setHeight(restoreH);
            primaryStage.setX(bounds.getMinX() + (bounds.getWidth() - restoreW) / 2.0);
            primaryStage.setY(bounds.getMinY() + (bounds.getHeight() - restoreH) / 2.0);
            primaryStage.setScene(scene);
            UiUtil.bindResponsiveCompactMode(scene);
            primaryStage.setMaximized(true);
        } else {
            primaryStage.getScene().setRoot(root);
            UiUtil.bindResponsiveCompactMode(primaryStage.getScene());
            if (!primaryStage.isMaximized()) {
                primaryStage.setMaximized(true);
            }
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
