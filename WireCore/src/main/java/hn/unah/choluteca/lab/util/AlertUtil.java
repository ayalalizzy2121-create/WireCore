package hn.unah.choluteca.lab.util;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.Optional;

/**
 * Diálogos modales estandarizados y estilizados para confirmaciones de éxito, información,
 * advertencias, errores y preguntas de confirmación.
 */
public final class AlertUtil {

    private enum MessageTone {
        SUCCESS("feedback-bar-success", "feedback-icon-success", "feedback-svg-success",
                "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"),
        INFO("feedback-bar-info", "feedback-icon-info", "feedback-svg-info",
                "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"),
        WARNING("feedback-bar-warning", "feedback-icon-warning", "feedback-svg-warning",
                "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z"),
        ERROR("feedback-bar-error", "feedback-icon-error", "feedback-svg-error",
                "M12 2C6.47 2 2 6.47 2 12s4.47 10 10 10 10-4.47 10-10S17.53 2 12 2zm5 13.59L15.59 17 12 13.41 8.41 17 7 15.59 10.59 12 7 8.41 8.41 7 12 10.59 15.59 7 17 8.41 13.41 12 17 15.59z");

        final String barClass;
        final String circleClass;
        final String svgClass;
        final String svgPath;

        MessageTone(String barClass, String circleClass, String svgClass, String svgPath) {
            this.barClass = barClass;
            this.circleClass = circleClass;
            this.svgClass = svgClass;
            this.svgPath = svgPath;
        }
    }

    private AlertUtil() {
    }

    public static void success(String title, String detail) {
        success(title, title, detail);
    }

    public static void success(String title, String headline, String detail) {
        showStyledMessage(MessageTone.SUCCESS, title, headline, detail);
    }

    public static void info(String title, String message) {
        showStyledMessage(MessageTone.INFO, title, title, message);
    }

    public static void warning(String title, String message) {
        showStyledMessage(MessageTone.WARNING, title, title, message);
    }

    public static void error(String title, String message) {
        showStyledMessage(MessageTone.ERROR, title, title, message);
    }

    public static boolean confirm(String title, String message) {
        ButtonType btnConfirmar = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Dialog<ButtonType> dialog = buildFeedbackDialog(
                MessageTone.WARNING, title, title, message, btnConfirmar, btnCancelar);

        Optional<ButtonType> result = dialog.showAndWait();
        return result.isPresent() && result.get() == btnConfirmar;
    }

    private static void showStyledMessage(MessageTone tone, String windowTitle, String headline, String detail) {
        ButtonType btnAceptar = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> dialog = buildFeedbackDialog(tone, windowTitle, headline, detail, btnAceptar);
        dialog.showAndWait();
    }

    private static Dialog<ButtonType> buildFeedbackDialog(
            MessageTone tone,
            String windowTitle,
            String headline,
            String detail,
            ButtonType primaryButton,
            ButtonType... extraButtons) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(windowTitle);
        Window owner = UiUtil.resolveActiveOwnerWindow();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setResizable(false);
        UiUtil.applyWindowIcon(dialog);

        DialogPane pane = dialog.getDialogPane();
        UiUtil.applyStylesheet(pane);
        pane.getStyleClass().add("wire-dialog-pane");
        pane.setHeader(null);
        pane.setGraphic(null);

        pane.getButtonTypes().add(primaryButton);
        if (extraButtons != null && extraButtons.length > 0) {
            pane.getButtonTypes().addAll(extraButtons);
        }

        Region topBar = new Region();
        topBar.getStyleClass().add(tone.barClass);

        StackPane iconCircle = new StackPane(UiUtil.createSvgIcon(tone.svgPath, 1.05, tone.svgClass));
        iconCircle.getStyleClass().addAll("feedback-icon-circle", tone.circleClass);

        Label lblHeadline = new Label(headline == null ? "" : headline);
        lblHeadline.getStyleClass().add("feedback-title");
        lblHeadline.setWrapText(true);
        lblHeadline.setMaxWidth(365);
        lblHeadline.setMinHeight(Region.USE_PREF_SIZE);

        Label lblDetail = new Label(detail == null ? "" : detail);
        lblDetail.getStyleClass().add("feedback-message");
        lblDetail.setWrapText(true);
        lblDetail.setMaxWidth(348);
        lblDetail.setMinHeight(Region.USE_PREF_SIZE);

        Rectangle2D bounds = UiUtil.resolveVisualBounds(owner);

        ScrollPane detailScroll = new ScrollPane(lblDetail);
        detailScroll.setFitToWidth(true);
        detailScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        detailScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        detailScroll.setMaxHeight(Math.min(260, Math.max(120, bounds.getHeight() * 0.40)));
        detailScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");

        VBox textBox = new VBox(6, lblHeadline, detailScroll);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        HBox contentRow = new HBox(16, iconCircle, textBox);
        contentRow.setAlignment(Pos.CENTER_LEFT);
        contentRow.getStyleClass().add("feedback-dialog-body");

        VBox root = new VBox(topBar, contentRow);
        pane.setContent(root);
        pane.setPrefWidth(Math.min(465, bounds.getWidth() * 0.90));
        pane.setMaxHeight(Math.max(260, bounds.getHeight() * 0.88));
        pane.setMinHeight(Region.USE_PREF_SIZE);

        for (ButtonType bt : pane.getButtonTypes()) {
            Node btnNode = pane.lookupButton(bt);
            if (btnNode instanceof Button btn) {
                btn.getStyleClass().removeAll("button");
                btn.setMinWidth(Region.USE_PREF_SIZE);
                btn.getStyleClass().add(bt == primaryButton ? "btn-primary" : "btn-secondary");
            }
        }
        UiUtil.enhanceInteractiveControls(pane);

        dialog.setOnShown(e -> {
            UiUtil.resizeDialogToScene(dialog);
            Window win = pane.getScene() != null ? pane.getScene().getWindow() : null;
            if (win instanceof Stage stage) {
                stage.toFront();
                stage.requestFocus();
            }
            contentRow.setOpacity(0);
            FadeTransition fade = new FadeTransition(Duration.millis(130), contentRow);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
        });

        return dialog;
    }
}
