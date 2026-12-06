package hn.unah.choluteca.lab.util;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Window;
import javafx.util.Callback;
import javafx.util.Duration;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Utilidades de diseño UI/UX para Wire Core (paleta oficial UNAH, toasts, transiciones,
 * validación sin pérdida de datos, píldoras semánticas, tooltips e íconos vectoriales).
 */
public final class UiUtil {

    public static final String STYLESHEET_PATH = "/css/styles.css";

    public enum ToastType {
        SUCCESS, INFO, WARNING, ERROR
    }

    private static VBox toastContainer;

    private UiUtil() {
    }

    public static String getStylesheetUrl() {
        return Objects.requireNonNull(UiUtil.class.getResource(STYLESHEET_PATH)).toExternalForm();
    }

    public static void applyStylesheet(DialogPane pane) {
        String css = getStylesheetUrl();
        if (!pane.getStylesheets().contains(css)) {
            pane.getStylesheets().add(css);
        }
    }

    public static void attachToastHost(StackPane rootStack) {
        if (rootStack == null) {
            return;
        }
        toastContainer = new VBox(8);
        toastContainer.setAlignment(Pos.BOTTOM_RIGHT);
        toastContainer.setPickOnBounds(false);
        toastContainer.setMouseTransparent(true);
        toastContainer.setMaxWidth(380);
        StackPane.setAlignment(toastContainer, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(toastContainer, new Insets(0, 22, 22, 0));
        rootStack.getChildren().add(toastContainer);
    }

    public static void showToast(String message, ToastType type) {
        if (toastContainer == null || message == null || message.isBlank()) {
            return;
        }

        String styleClass = switch (type) {
            case SUCCESS -> "toast-success";
            case INFO -> "toast-info";
            case WARNING -> "toast-warning";
            case ERROR -> "toast-error";
        };
        String iconPath = switch (type) {
            case SUCCESS -> "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z";
            case INFO -> "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z";
            case WARNING -> "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z";
            case ERROR -> "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5 13.59L15.59 17 12 13.41 8.41 17 7 15.59 10.59 12 7 8.41 8.41 7 12 10.59 15.59 7 17 8.41 13.41 12 17 15.59z";
        };

        SVGPath icon = createSvgIcon(iconPath, 0.78, "toast-icon");
        Label lbl = new Label(message);
        lbl.getStyleClass().add("toast-text");
        lbl.setWrapText(true);
        lbl.setMaxWidth(315);

        HBox toast = new HBox(10, icon, lbl);
        toast.setAlignment(Pos.CENTER_LEFT);
        toast.getStyleClass().addAll("toast-card", styleClass);
        toast.setOpacity(0);
        toast.setTranslateY(14);

        toastContainer.getChildren().add(toast);
        if (toastContainer.getChildren().size() > 4) {
            toastContainer.getChildren().remove(0);
        }

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), toast);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(200), toast);
        slideIn.setFromY(14);
        slideIn.setToY(0);
        ParallelTransition enter = new ParallelTransition(fadeIn, slideIn);

        PauseTransition hold = new PauseTransition(Duration.seconds(3.2));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(260), toast);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        SequentialTransition seq = new SequentialTransition(enter, hold, fadeOut);
        seq.setOnFinished(e -> toastContainer.getChildren().remove(toast));
        seq.play();
    }

    public static void playViewTransition(Node node) {
        if (node == null) {
            return;
        }
        node.setOpacity(0);
        node.setTranslateY(8);

        FadeTransition fade = new FadeTransition(Duration.millis(200), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(200), node);
        slide.setFromY(8);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    public static void installChartTooltip(Node node, String text) {
        if (node == null || text == null || text.isBlank()) {
            return;
        }
        Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(Duration.millis(110));
        Tooltip.install(node, tooltip);
        node.setOnMouseEntered(e -> {
            node.setScaleX(1.03);
            node.setScaleY(1.03);
        });
        node.setOnMouseExited(e -> {
            node.setScaleX(1.0);
            node.setScaleY(1.0);
        });
    }

    public static StackPane createIconBadge(String svgPath, String bgStyleClass, String iconStyleClass) {
        SVGPath icon = createSvgIcon(svgPath, 0.78, iconStyleClass);
        StackPane circle = new StackPane(icon);
        circle.getStyleClass().addAll("kpi-icon-circle", bgStyleClass);
        return circle;
    }

    public static void styleDialog(Dialog<?> dialog, String title, String subtitle, ButtonType primaryButton) {
        DialogPane pane = dialog.getDialogPane();
        applyStylesheet(pane);
        pane.getStyleClass().add("wire-dialog-pane");

        Label lblBrand = new Label("WIRE CORE · UNAH CHOLUTECA");
        lblBrand.getStyleClass().add("dialog-header-brand");

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("dialog-header-title");
        lblTitle.setWrapText(true);

        VBox header = new VBox(3, lblBrand, lblTitle);
        if (subtitle != null && !subtitle.isBlank()) {
            Label lblSub = new Label(subtitle);
            lblSub.getStyleClass().add("dialog-header-subtitle");
            lblSub.setWrapText(true);
            header.getChildren().add(lblSub);
        }
        header.getStyleClass().add("dialog-header-unah");
        pane.setHeader(header);

        for (ButtonType bt : pane.getButtonTypes()) {
            Node btnNode = pane.lookupButton(bt);
            if (btnNode instanceof Button btn) {
                btn.getStyleClass().removeAll("button");
                if (bt == primaryButton) {
                    btn.getStyleClass().add("btn-primary");
                } else {
                    btn.getStyleClass().add("btn-secondary");
                }
            }
        }
    }

    public static Label createInlineErrorLabel() {
        Label lbl = new Label();
        lbl.getStyleClass().add("form-error-banner");
        lbl.setWrapText(true);
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setVisible(false);
        lbl.setManaged(false);
        return lbl;
    }

    public static void showInlineError(Label lbl, String message) {
        if (lbl == null) return;
        lbl.setText(message);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    public static void hideInlineError(Label lbl) {
        if (lbl == null) return;
        lbl.setVisible(false);
        lbl.setManaged(false);
    }

    /**
     * Valida al presionar el botón primario antes de cerrar el diálogo para que el usuario
     * no pierda los datos que ya ingresó si falta algún campo obligatorio.
     */
    public static void attachValidation(Dialog<?> dialog, ButtonType primaryButton,
                                        Supplier<String> validator, Label inlineErrorLabel) {
        Node btnNode = dialog.getDialogPane().lookupButton(primaryButton);
        if (btnNode != null) {
            btnNode.addEventFilter(ActionEvent.ACTION, event -> {
                String errorMsg = validator.get();
                if (errorMsg != null && !errorMsg.isBlank()) {
                    event.consume();
                    showInlineError(inlineErrorLabel, errorMsg);
                    resizeDialogToScene(dialog);
                } else {
                    hideInlineError(inlineErrorLabel);
                }
            });
        }
    }

    public static void resizeDialogToScene(Dialog<?> dialog) {
        if (dialog.getDialogPane().getScene() != null) {
            Window window = dialog.getDialogPane().getScene().getWindow();
            if (window != null) {
                window.sizeToScene();
            }
        }
    }

    public static VBox createField(String labelText, Node control) {
        return createField(labelText, control, null);
    }

    public static VBox createField(String labelText, Node control, String hintText) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("form-label");
        VBox box = new VBox(5, lbl, control);
        if (hintText != null && !hintText.isBlank()) {
            Label hint = new Label(hintText);
            hint.getStyleClass().add("form-hint");
            hint.setWrapText(true);
            box.getChildren().add(hint);
        }
        return box;
    }

    public static VBox createSectionCard(String stepNumber, String title, Node... children) {
        Label badge = new Label(stepNumber);
        badge.getStyleClass().add("step-badge");

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, badge, lblTitle, spacer);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(10);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(14, 16, 14, 16));
        card.getChildren().add(header);
        card.getChildren().addAll(children);
        return card;
    }

    public static void setEmptyPlaceholder(TableView<?> table, String message) {
        Label lbl = new Label(message);
        lbl.getStyleClass().add("empty-placeholder");
        lbl.setWrapText(true);
        table.setPlaceholder(lbl);
    }

    public static SVGPath createSvgIcon(String pathData, double scale, String styleClass) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        svg.setScaleX(scale);
        svg.setScaleY(scale);
        if (styleClass != null && !styleClass.isBlank()) {
            svg.getStyleClass().add(styleClass);
        }
        return svg;
    }

    public static String formatEnum(String raw) {
        if (raw == null || raw.isBlank()) {
            return "—";
        }
        return switch (raw.trim().toUpperCase()) {
            case "DISPONIBLE" -> "Disponible";
            case "PRESTADO" -> "Prestado";
            case "EN_REPARACION" -> "En reparación";
            case "DADO_DE_BAJA" -> "Dado de baja";
            case "OPTIMO" -> "Óptimo";
            case "BUENO" -> "Bueno";
            case "DESGASTE" -> "Con desgaste";
            case "DANADO" -> "Dañado";
            case "ACTIVO" -> "Activo";
            case "INACTIVO" -> "Inactivo";
            case "HABILITADO" -> "Habilitado";
            case "BLOQUEADO" -> "Bloqueado";
            case "VENCIDO" -> "Vencido";
            case "DEVUELTO" -> "Devuelto";
            case "DEVUELTO_CON_INCIDENCIA" -> "Devuelto c/ incidencia";
            case "CANCELADO" -> "Cancelado";
            case "ABIERTA" -> "Abierta";
            case "EN_SEGUIMIENTO" -> "En seguimiento";
            case "RESUELTA" -> "Resuelta";
            case "RETRASO_DEVOLUCION" -> "Retraso devolución";
            case "DANO_FISICO" -> "Daño físico";
            case "FALLA_DESGASTE" -> "Falla / desgaste";
            case "EXTRAVIO_PERDIDA" -> "Extravío / pérdida";
            case "LEVE" -> "Leve";
            case "MODERADA" -> "Moderada";
            case "GRAVE" -> "Grave";
            case "NINGUNA" -> "Ninguna";
            case "ENVIAR_REPARACION" -> "Enviar a reparación";
            case "DAR_DE_BAJA" -> "Dar de baja";
            case "REPOSICION" -> "Reposición";
            case "PAGO" -> "Pago / cobro";
            case "REPARACION_INTERNA" -> "Reparación interna";
            case "ESTUDIANTE" -> "Estudiante";
            case "DOCENTE" -> "Docente";
            case "JEFE_LABORATORIO" -> "Jefe de Laboratorio";
            case "CUSTODIO" -> "Custodio Autorizado";
            case "AUDITOR" -> "Auditor / Comisión";
            default -> raw;
        };
    }

    public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> createBadgeColumnCell() {
        return col -> new TableCell<>() {
            private final Label badge = new Label();

            {
                badge.getStyleClass().add("badge");
                setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isBlank() || "—".equals(item)) {
                    setGraphic(null);
                    setText(empty ? null : "—");
                    return;
                }
                setText(null);
                badge.setText(formatEnum(item));
                badge.getStyleClass().setAll("badge", resolveBadgeStyle(item));
                setGraphic(badge);
            }
        };
    }

    private static String resolveBadgeStyle(String value) {
        String up = value.trim().toUpperCase();
        if (up.startsWith("VENCIDO") || up.contains("DANADO") || up.contains("DADO_DE_BAJA")
                || up.contains("ABIERTA") || up.contains("EXTRAVIO") || up.equals("GRAVE")
                || up.equals("INACTIVO") || up.equals("BLOQUEADO")) {
            return "badge-danger";
        }
        if (up.contains("REPARACION") || up.contains("DESGASTE") || up.contains("INCIDENCIA")
                || up.contains("SEGUIMIENTO") || up.equals("MODERADA") || up.contains("RETRASO")
                || up.contains("DANO_FISICO") || up.contains("PENDIENTE")) {
            return "badge-warning";
        }
        if (up.contains("DISPONIBLE") || up.contains("OPTIMO") || up.contains("DEVUELTO")
                || up.contains("RESUELTA") || up.equals("ACTIVO") || up.equals("HABILITADO")
                || up.equals("SÍ") || up.equals("SI")) {
            return "badge-success";
        }
        if (up.contains("PRESTADO") || up.equals("BUENO") || up.equals("ESTUDIANTE")
                || up.equals("DOCENTE") || up.equals("LEVE")) {
            return "badge-info";
        }
        return "badge-neutral";
    }
}
