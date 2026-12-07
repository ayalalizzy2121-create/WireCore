package hn.unah.choluteca.lab.util;

import hn.unah.choluteca.lab.MainApp;
import hn.unah.choluteca.lab.model.UsuarioSolicitante;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogEvent;
import javafx.scene.control.DialogPane;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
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
    private static Image sunNavyCache;
    private static Image sunGoldCache;
    private static List<Image> windowIconsCache;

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

    /**
     * Genera el logotipo vectorial oficial de WireCore (escudo hexagonal azul/oro UNAH con trazo W de red).
     */
    public static StackPane createWireCoreLogo(double size, boolean onDarkBackground) {
        double s = size / 48.0;
        Polygon hex = new Polygon(
                24 * s, 2 * s,
                43 * s, 13 * s,
                43 * s, 35 * s,
                24 * s, 46 * s,
                5 * s, 35 * s,
                5 * s, 13 * s
        );
        hex.setFill(onDarkBackground ? Color.web("#001B3D", 0.94) : Color.web("#002855"));
        hex.setStroke(Color.web("#FFC72C"));
        hex.setStrokeWidth(Math.max(1.5, 2.6 * s));

        Polyline wireW = new Polyline(
                13 * s, 17 * s,
                19 * s, 32 * s,
                24 * s, 21 * s,
                29 * s, 32 * s,
                35 * s, 17 * s
        );
        wireW.setFill(Color.TRANSPARENT);
        wireW.setStroke(Color.web("#FFFFFF"));
        wireW.setStrokeWidth(Math.max(1.6, 2.8 * s));
        wireW.setStrokeLineCap(StrokeLineCap.ROUND);
        wireW.setStrokeLineJoin(StrokeLineJoin.ROUND);

        Circle nodeLeft = new Circle(13 * s, 17 * s, Math.max(1.5, 2.3 * s), Color.web("#FFC72C"));
        Circle nodeCenter = new Circle(24 * s, 21 * s, Math.max(2.0, 3.1 * s), Color.web("#FFC72C"));
        Circle nodeRight = new Circle(35 * s, 17 * s, Math.max(1.5, 2.3 * s), Color.web("#FFC72C"));

        Pane canvas = new Pane(hex, wireW, nodeLeft, nodeCenter, nodeRight);
        canvas.setMinSize(size, size);
        canvas.setPrefSize(size, size);
        canvas.setMaxSize(size, size);

        StackPane holder = new StackPane(canvas);
        holder.setMinSize(size, size);
        holder.setPrefSize(size, size);
        holder.setMaxSize(size, size);
        return holder;
    }

    public static Optional<Image> createWireCoreWindowIcon() {
        List<Image> icons = getWireCoreWindowIcons();
        if (icons.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(icons.size() >= 3 ? icons.get(2) : icons.get(icons.size() - 1));
    }

    private static List<Image> getWireCoreWindowIcons() {
        if (windowIconsCache != null && !windowIconsCache.isEmpty()) {
            return windowIconsCache;
        }
        String[] paths = {
                "/images/wirecore_icon_16.png",
                "/images/wirecore_icon_32.png",
                "/images/wirecore_icon_64.png",
                "/images/wirecore_icon_128.png"
        };
        List<Image> loaded = new java.util.ArrayList<>();
        for (String path : paths) {
            try (InputStream is = UiUtil.class.getResourceAsStream(path)) {
                if (is != null) {
                    Image img = new Image(is);
                    if (!img.isError() && img.getWidth() > 0) {
                        loaded.add(img);
                    }
                }
            } catch (Exception ignored) {
                // Continúa cargando los demás tamaños disponibles
            }
        }
        if (!loaded.isEmpty()) {
            windowIconsCache = List.copyOf(loaded);
            return windowIconsCache;
        }
        return List.of();
    }

    public static void applyWindowIcon(Stage stage) {
        if (stage == null) {
            return;
        }
        List<Image> icons = getWireCoreWindowIcons();
        if (!icons.isEmpty()) {
            stage.getIcons().setAll(icons);
        }
    }

    public static void applyWindowIcon(Dialog<?> dialog) {
        if (dialog == null || dialog.getDialogPane() == null) {
            return;
        }
        if (dialog.getOwner() instanceof Stage ownerStage) {
            if (ownerStage.getIcons().isEmpty()) {
                applyWindowIcon(ownerStage);
            }
            return;
        }
        DialogPane pane = dialog.getDialogPane();
        if (pane.getScene() != null && pane.getScene().getWindow() instanceof Stage st) {
            applyWindowIcon(st);
            return;
        }
        pane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            if (newScene.getWindow() instanceof Stage st) {
                applyWindowIcon(st);
            } else {
                newScene.windowProperty().addListener((wObs, oldWin, newWin) -> {
                    if (newWin instanceof Stage st) {
                        applyWindowIcon(st);
                    }
                });
            }
        });
    }

    public static Window resolveActiveOwnerWindow() {
        return Window.getWindows().stream()
                .filter(Window::isShowing)
                .filter(Window::isFocused)
                .findFirst()
                .orElseGet(() -> {
                    Stage primary = MainApp.getPrimaryStage();
                    return (primary != null && primary.isShowing()) ? primary : null;
                });
    }

    private static final String RESPONSIVE_SCENE_KEY = "wirecore.responsive.bound";
    private static final double COMPACT_MIN_WIDTH = 1320.0;
    private static final double COMPACT_MIN_HEIGHT = 730.0;

    public static Rectangle2D resolveVisualBounds(Window window) {
        if (window != null && !Double.isNaN(window.getX()) && !Double.isNaN(window.getY())) {
            double w = (!Double.isNaN(window.getWidth()) && window.getWidth() > 0) ? window.getWidth() : 1.0;
            double h = (!Double.isNaN(window.getHeight()) && window.getHeight() > 0) ? window.getHeight() : 1.0;
            List<Screen> screens = Screen.getScreensForRectangle(window.getX(), window.getY(), w, h);
            if (!screens.isEmpty()) {
                return screens.get(0).getVisualBounds();
            }
        }
        return Screen.getPrimary().getVisualBounds();
    }

    public static boolean isCompactViewport(double width, double height) {
        return width < COMPACT_MIN_WIDTH || height < COMPACT_MIN_HEIGHT;
    }

    public static void bindResponsiveCompactMode(Scene scene) {
        if (scene == null) {
            return;
        }
        Runnable apply = () -> {
            Parent root = scene.getRoot();
            if (root == null) {
                return;
            }
            double w = scene.getWidth();
            double h = scene.getHeight();
            if (w <= 0 || h <= 0) {
                Rectangle2D bounds = resolveVisualBounds(scene.getWindow());
                w = bounds.getWidth();
                h = bounds.getHeight();
            }
            applyCompactStyleClass(root, isCompactViewport(w, h));
        };
        if (!Boolean.TRUE.equals(scene.getProperties().get(RESPONSIVE_SCENE_KEY))) {
            scene.getProperties().put(RESPONSIVE_SCENE_KEY, Boolean.TRUE);
            scene.widthProperty().addListener((obs, ov, nv) -> apply.run());
            scene.heightProperty().addListener((obs, ov, nv) -> apply.run());
            scene.rootProperty().addListener((obs, ov, nv) -> apply.run());
        }
        apply.run();
    }

    private static void applyCompactStyleClass(Parent root, boolean compact) {
        if (root == null) {
            return;
        }
        if (compact) {
            if (!root.getStyleClass().contains("compact-ui")) {
                root.getStyleClass().add("compact-ui");
            }
        } else {
            root.getStyleClass().remove("compact-ui");
        }
    }

    public static void styleDialog(Dialog<?> dialog, String title, String subtitle, ButtonType primaryButton) {
        if (dialog.getOwner() == null) {
            Window owner = resolveActiveOwnerWindow();
            if (owner != null) {
                dialog.initOwner(owner);
            }
            dialog.initModality(Modality.APPLICATION_MODAL);
        }
        applyWindowIcon(dialog);
        DialogPane pane = dialog.getDialogPane();
        applyStylesheet(pane);
        pane.getStyleClass().add("wire-dialog-pane");

        Rectangle2D bounds = resolveVisualBounds(dialog.getOwner());
        boolean compact = isCompactViewport(bounds.getWidth(), bounds.getHeight());
        double maxDialogW = Math.max(440, bounds.getWidth() * (compact ? 0.92 : 0.94));
        double maxDialogH = Math.max(400, bounds.getHeight() * (compact ? 0.90 : 0.94));
        double maxContentW = Math.max(380, maxDialogW - 36);
        double maxContentH = Math.max(200, maxDialogH - 165);

        Node content = pane.getContent();
        if (content instanceof ScrollPane sp) {
            sp.setFitToWidth(true);
            if (sp.getPrefViewportWidth() > maxContentW) {
                sp.setPrefViewportWidth(maxContentW);
            }
            if (sp.getPrefViewportHeight() > maxContentH) {
                sp.setPrefViewportHeight(maxContentH);
            }
            sp.setMaxWidth(maxContentW);
            sp.setMaxHeight(maxContentH);
        } else if (content != null) {
            ScrollPane sp = new ScrollPane(content);
            sp.setFitToWidth(true);
            sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            sp.getStyleClass().add("dialog-auto-scroll");
            sp.setMaxWidth(maxContentW);
            sp.setMaxHeight(maxContentH);
            if (content instanceof Region r && r.getPrefWidth() > 0) {
                double targetW = Math.min(r.getPrefWidth(), maxContentW);
                r.setPrefWidth(targetW);
                sp.setPrefViewportWidth(targetW);
            }
            pane.setContent(sp);
        }

        pane.setMaxWidth(maxDialogW);
        pane.setMaxHeight(maxDialogH);
        dialog.setResizable(true);
        applyCompactStyleClass(pane, compact);

        Label lblBrand = new Label("WireCore · UNAH Choluteca");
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
                ButtonBar.setButtonUniformSize(btn, false);
                btn.setMinWidth(Region.USE_PREF_SIZE);
                btn.setPrefWidth(Region.USE_COMPUTED_SIZE);
                if (bt == primaryButton) {
                    btn.getStyleClass().add("btn-primary");
                } else {
                    btn.getStyleClass().add("btn-secondary");
                }
            }
        }
        enhanceInteractiveControls(pane);
        dialog.addEventHandler(DialogEvent.DIALOG_SHOWN, ev -> Platform.runLater(() -> clampDialogToScreen(dialog)));
    }

    public static void styleDangerButton(Dialog<?> dialog, ButtonType dangerType) {
        if (dialog == null || dangerType == null) {
            return;
        }
        Node node = dialog.getDialogPane().lookupButton(dangerType);
        if (node instanceof Button btn) {
            btn.getStyleClass().removeAll("button", "btn-primary", "btn-secondary", "btn-ghost", "btn-gold", "btn-danger", "btn-danger-solid");
            btn.getStyleClass().add("btn-danger-solid");
        }
    }

    public static void styleInlineButton(ButtonBase btn, String styleClass) {
        if (btn == null || styleClass == null || styleClass.isBlank()) {
            return;
        }
        btn.getStyleClass().removeAll("button", "btn-primary", "btn-secondary", "btn-ghost", "btn-gold", "btn-danger", "btn-danger-solid");
        btn.getStyleClass().add(styleClass);
    }

    public static void applyEnumDisplay(ComboBox<String> combo) {
        if (combo == null) {
            return;
        }
        Callback<ListView<String>, ListCell<String>> factory = lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else if ("TODOS".equalsIgnoreCase(item)) {
                    setText("Todos");
                } else {
                    setText(formatEnum(item));
                }
            }
        };
        combo.setCellFactory(factory);
        combo.setButtonCell(factory.call(null));
    }

    private static final String INTERACTIVE_KEY = "wirecore.interactive";
    private static final String TABLE_STABILIZED_KEY = "wirecore.table.stabilized";
    private static final String VF_STABILIZED_KEY = "wirecore.vf.stabilized";
    private static final double DEFAULT_TABLE_ROW_HEIGHT = 34.0;

    /**
     * Instala micro-animaciones táctiles de forma idempotente en botones y tarjetas KPI,
     * y estabiliza el renderizado/desplazamiento de tablas y listas en cualquier equipo.
     */
    public static void enhanceInteractiveControls(Parent root) {
        if (root == null) {
            return;
        }
        installInteractiveTree(root);
    }

    private static void installInteractiveTree(Node node) {
        if (node == null) {
            return;
        }
        if (node instanceof ButtonBase btn) {
            installInteractiveButton(btn);
        } else if (node.getStyleClass().contains("kpi-card")) {
            installInteractiveCard(node);
        } else if (node instanceof TableView<?> table) {
            stabilizeTableView(table);
        } else if (node instanceof ListView<?> list) {
            stabilizeListView(list);
        }

        if (node instanceof ScrollPane scroll && scroll.getContent() != null) {
            installInteractiveTree(scroll.getContent());
        }
        if (node instanceof SplitPane split) {
            for (Node item : split.getItems()) {
                installInteractiveTree(item);
            }
        }
        if (node instanceof TabPane tabs) {
            for (Tab tab : tabs.getTabs()) {
                if (tab.getContent() != null) {
                    installInteractiveTree(tab.getContent());
                }
            }
        }
        if (node instanceof TitledPane titled && titled.getContent() != null) {
            installInteractiveTree(titled.getContent());
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                installInteractiveTree(child);
            }
        }
    }

    private static void installInteractiveButton(ButtonBase btn) {
        if (btn.getProperties().putIfAbsent(INTERACTIVE_KEY, Boolean.TRUE) != null) {
            return;
        }
        double hoverScale = (btn.getStyleClass().contains("nav-button")
                || btn.getStyleClass().contains("nav-button-active")) ? 1.01 : 1.025;

        btn.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            if (!btn.isDisabled()) {
                animateScale(btn, hoverScale, 90);
            }
        });
        btn.addEventHandler(MouseEvent.MOUSE_EXITED, e -> animateScale(btn, 1.0, 90));
        btn.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (!btn.isDisabled()) {
                animateScale(btn, 0.97, 65);
            }
        });
        btn.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            double target = (btn.isHover() && !btn.isDisabled()) ? hoverScale : 1.0;
            animateScale(btn, target, 80);
        });
    }

    private static void installInteractiveCard(Node card) {
        if (card.getProperties().putIfAbsent(INTERACTIVE_KEY, Boolean.TRUE) != null) {
            return;
        }
        card.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> animateTranslateY(card, -2.5, 110));
        card.addEventHandler(MouseEvent.MOUSE_EXITED, e -> animateTranslateY(card, 0.0, 110));
    }

    private static void animateScale(Node node, double target, double millis) {
        ScaleTransition st = new ScaleTransition(Duration.millis(millis), node);
        st.setToX(target);
        st.setToY(target);
        st.playFromStart();
    }

    private static void animateTranslateY(Node node, double targetY, double millis) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(millis), node);
        tt.setToY(targetY);
        tt.playFromStart();
    }

    public static Label createInlineErrorLabel() {
        Label lbl = new Label();
        lbl.getStyleClass().add("form-error-banner");
        lbl.setWrapText(true);
        lbl.setMinHeight(Region.USE_PREF_SIZE);
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setVisible(false);
        lbl.setManaged(false);
        return lbl;
    }

    public static void markFieldError(Node node, boolean hasError) {
        if (node == null) return;
        if (hasError) {
            if (!node.getStyleClass().contains("field-error")) {
                node.getStyleClass().add("field-error");
            }
        } else {
            node.getStyleClass().remove("field-error");
        }
    }

    public static void clearFieldErrors(Node... nodes) {
        if (nodes == null) return;
        for (Node n : nodes) {
            markFieldError(n, false);
        }
    }

    public static void installAutoClearError(Node... nodes) {
        if (nodes == null) return;
        for (Node n : nodes) {
            if (n instanceof TextInputControl tic) {
                tic.textProperty().addListener((o, ov, nv) -> markFieldError(n, false));
            } else if (n instanceof ComboBoxBase<?> cb) {
                cb.valueProperty().addListener((o, ov, nv) -> markFieldError(n, false));
            } else if (n instanceof Spinner<?> sp) {
                sp.valueProperty().addListener((o, ov, nv) -> markFieldError(n, false));
                if (sp.getEditor() != null) {
                    sp.getEditor().textProperty().addListener((o, ov, nv) -> markFieldError(n, false));
                }
            }
        }
    }

    public static String formatValidationErrors(List<String> errors) {
        if (errors == null || errors.isEmpty()) {
            return null;
        }
        if (errors.size() == 1) {
            return errors.get(0);
        }
        return "Revise los campos marcados:\n• " + String.join("\n• ", errors);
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
        clampDialogToScreen(dialog);
    }

    public static void clampDialogToScreen(Dialog<?> dialog) {
        if (dialog == null || dialog.getDialogPane() == null || dialog.getDialogPane().getScene() == null) {
            return;
        }
        Window window = dialog.getDialogPane().getScene().getWindow();
        if (window == null) {
            return;
        }
        window.sizeToScene();
        Rectangle2D bounds = resolveVisualBounds(window);
        double maxW = Math.max(360, bounds.getWidth() - 16);
        double maxH = Math.max(300, bounds.getHeight() - 16);
        if (window.getWidth() > maxW) {
            window.setWidth(maxW);
        }
        if (window.getHeight() > maxH) {
            window.setHeight(maxH);
        }
        double w = window.getWidth();
        double h = window.getHeight();
        if (!Double.isNaN(window.getX()) && w > 0) {
            if (window.getX() + w > bounds.getMaxX() - 8) {
                window.setX(Math.max(bounds.getMinX() + 8, bounds.getMaxX() - 8 - w));
            }
            if (window.getX() < bounds.getMinX() + 8) {
                window.setX(bounds.getMinX() + 8);
            }
        }
        if (!Double.isNaN(window.getY()) && h > 0) {
            if (window.getY() + h > bounds.getMaxY() - 8) {
                window.setY(Math.max(bounds.getMinY() + 8, bounds.getMaxY() - 8 - h));
            }
            if (window.getY() < bounds.getMinY() + 8) {
                window.setY(bounds.getMinY() + 8);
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
        stabilizeTableView(table);
    }

    public static void stabilizeTableView(TableView<?> table) {
        if (table == null || table.getProperties().putIfAbsent(TABLE_STABILIZED_KEY, Boolean.TRUE) != null) {
            return;
        }
        if (table.getFixedCellSize() <= 0) {
            table.setFixedCellSize(DEFAULT_TABLE_ROW_HEIGHT);
        }
        attachVirtualFlowStabilizer(table, table.getFixedCellSize());
    }

    public static void stabilizeListView(ListView<?> list) {
        if (list == null || list.getProperties().putIfAbsent(TABLE_STABILIZED_KEY, Boolean.TRUE) != null) {
            return;
        }
        double rowHeight = list.getFixedCellSize() > 0 ? list.getFixedCellSize() : DEFAULT_TABLE_ROW_HEIGHT;
        attachVirtualFlowStabilizer(list, rowHeight);
    }

    private static void attachVirtualFlowStabilizer(Control control, double rowHeight) {
        Runnable applyFlowGuard = () -> Platform.runLater(() -> {
            Node vfNode = control.lookup(".virtual-flow");
            if (!(vfNode instanceof VirtualFlow<?> flow)) {
                return;
            }
            if (flow.getProperties().putIfAbsent(VF_STABILIZED_KEY, Boolean.TRUE) != null) {
                return;
            }
            flow.setPannable(false);

            final boolean[] adjusting = {false};
            Runnable clampFlow = () -> {
                if (adjusting[0] || flow.getScene() == null || flow.getHeight() <= 0 || flow.getCellCount() <= 0) {
                    return;
                }
                adjusting[0] = true;
                try {
                    double totalContent = flow.getCellCount() * rowHeight;
                    if (totalContent <= flow.getHeight() - 18.0) {
                        if (flow.getPosition() > 0.0) {
                            flow.setPosition(0.0);
                        }
                        return;
                    }
                    IndexedCell<?> first = flow.getFirstVisibleCell();
                    IndexedCell<?> last = flow.getLastVisibleCell();
                    if (first != null && last != null
                            && first.getIndex() > 0
                            && last.getIndex() == flow.getCellCount() - 1
                            && (last.getLayoutY() + rowHeight) < (flow.getHeight() - rowHeight * 1.5)) {
                        if (totalContent <= flow.getHeight()) {
                            flow.setPosition(0.0);
                        } else {
                            flow.scrollTo(Math.max(0, flow.getCellCount() - 1));
                        }
                    }
                } finally {
                    adjusting[0] = false;
                }
            };

            Runnable scheduleClamp = () -> {
                if (!adjusting[0]) {
                    Platform.runLater(clampFlow);
                }
            };
            flow.positionProperty().addListener((obs, ov, nv) -> scheduleClamp.run());
            flow.heightProperty().addListener((obs, ov, nv) -> scheduleClamp.run());
            flow.cellCountProperty().addListener((obs, ov, nv) -> scheduleClamp.run());
            scheduleClamp.run();
        });

        if (control.getSkin() != null) {
            applyFlowGuard.run();
        }
        control.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                applyFlowGuard.run();
            }
        });
        control.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                applyFlowGuard.run();
            }
        });
    }

    public static void applyDigitsLimit(TextField tf, int maxDigits) {
        if (tf == null) return;
        tf.setTextFormatter(new TextFormatter<String>(change -> {
            String next = change.getControlNewText();
            if (next.length() > maxDigits || !next.matches("\\d*")) {
                return null;
            }
            return change;
        }));
    }

    /**
     * Aplica máscara de 8 dígitos para teléfonos de Honduras con guion automático (XXXX-XXXX).
     */
    public static void applyHondurasPhoneMask(TextField tf) {
        if (tf == null) return;
        tf.setTextFormatter(new TextFormatter<String>(change -> {
            String next = change.getControlNewText();
            if (!next.matches("[0-9\\-]*") || next.contains("--") || next.startsWith("-")
                    || next.indexOf('-') != next.lastIndexOf('-')) {
                return null;
            }
            String digits = next.replaceAll("\\D", "");
            if (digits.length() > 8) {
                return null;
            }
            if (change.isAdded() && digits.length() > 4) {
                String formatted = digits.substring(0, 4) + "-" + digits.substring(4);
                change.setText(formatted);
                change.setRange(0, change.getControlText().length());
                change.setCaretPosition(formatted.length());
                change.setAnchor(formatted.length());
            }
            return change;
        }));
    }

    public static void applyTimeMask(TextField tf) {
        if (tf == null) return;
        tf.setTextFormatter(new TextFormatter<String>(change -> {
            String next = change.getControlNewText();
            if (next.isEmpty()) {
                return change;
            }
            if (next.length() > 5 || !next.matches("[0-9:]*")) {
                return null;
            }
            int colonCount = (int) next.chars().filter(ch -> ch == ':').count();
            if (colonCount > 1) {
                return null;
            }
            if (change.isDeleted()) {
                return next.matches("\\d{0,2}:?\\d{0,2}") ? change : null;
            }
            if (change.isAdded() && next.matches("\\d{3}")) {
                int hour = Integer.parseInt(next.substring(0, 2));
                if (hour > 23 || next.charAt(2) > '5') {
                    return null;
                }
                String formatted = next.substring(0, 2) + ":" + next.substring(2);
                change.setText(formatted);
                change.setRange(0, change.getControlText().length());
                change.setCaretPosition(formatted.length());
                change.setAnchor(formatted.length());
                return change;
            }
            if (next.matches("[0-2]")
                    || next.matches("([01][0-9]|2[0-3])")
                    || next.matches("([01][0-9]|2[0-3]):")
                    || next.matches("([01][0-9]|2[0-3]):[0-5]")
                    || next.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
                return change;
            }
            return null;
        }));
    }

    public static void applyDecimalLimit(TextField tf, int maxIntDigits, int maxDecDigits) {
        if (tf == null) return;
        String regex = "\\d{1," + maxIntDigits + "}(\\.\\d{0," + maxDecDigits + "})?";
        tf.setTextFormatter(new TextFormatter<String>(change -> {
            String raw = change.getControlNewText().replace(',', '.');
            if (!raw.isEmpty() && !raw.matches(regex)) {
                return null;
            }
            if (change.getText().contains(",")) {
                change.setText(change.getText().replace(',', '.'));
            }
            return change;
        }));
    }

    public static void applyMaxLength(TextInputControl ctrl, int maxLength) {
        if (ctrl == null) return;
        ctrl.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= maxLength ? change : null));
    }

    public static void applyPersonNameFilter(TextField tf, int maxLength) {
        if (tf == null) return;
        tf.setTextFormatter(new TextFormatter<String>(change -> {
            String next = change.getControlNewText();
            if (next.length() > maxLength || !next.matches("[\\p{L}\\s.'-]*")) {
                return null;
            }
            return change;
        }));
    }

    public static void applyNoWhitespaceFilter(TextField tf, int maxLength) {
        if (tf == null) return;
        tf.setTextFormatter(new TextFormatter<String>(change -> {
            String next = change.getControlNewText();
            if (next.length() > maxLength || next.matches(".*\\s.*")) {
                return null;
            }
            return change;
        }));
    }

    public static void configurePositiveIntSpinner(Spinner<Integer> spinner, int min, int max, int initial, boolean editable) {
        if (spinner == null) return;
        int safeInitial = Math.max(min, Math.min(max, initial));
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, safeInitial));
        spinner.setEditable(editable);
        if (editable) {
            applyDigitsLimit(spinner.getEditor(), String.valueOf(max).length());
            spinner.focusedProperty().addListener((o, ov, focused) -> {
                if (!focused) {
                    String txt = spinner.getEditor().getText();
                    if (txt != null && !txt.isBlank()) {
                        try {
                            int val = Integer.parseInt(txt.trim());
                            if (val >= min && val <= max) {
                                spinner.getValueFactory().setValue(val);
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            });
        }
    }

    public static String validateSpinnerRange(Spinner<Integer> spinner, String fieldLabel, int min, int max) {
        if (spinner == null || spinner.getValueFactory() == null) {
            return fieldLabel + " no es válido.";
        }
        if (!spinner.isEditable()) {
            Integer val = spinner.getValue();
            if (val == null || val < min || val > max) {
                return fieldLabel + " debe estar entre " + min + " y " + max + ".";
            }
            return null;
        }
        String raw = spinner.getEditor().getText();
        if (raw == null || raw.isBlank()) {
            return fieldLabel + " es obligatoria y debe ser un número entero entre " + min + " y " + max + ".";
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < min || val > max) {
                return fieldLabel + " debe ser un número entero entre " + min + " y " + max + ".";
            }
            spinner.getValueFactory().setValue(val);
            return null;
        } catch (NumberFormatException ex) {
            return fieldLabel + " debe ser un número entero válido entre " + min + " y " + max + ".";
        }
    }

    public static void configureDatePicker(DatePicker dp) {
        if (dp == null) return;
        dp.setEditable(false);
        dp.setTooltip(new Tooltip("Seleccione una fecha desde el calendario"));
        dp.getEditor().setOnMouseClicked(e -> {
            if (!dp.isDisable()) {
                dp.show();
            }
        });
    }

    private static final String ICON_SEARCH_PATH =
            "M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z";

    public static SVGPath createSearchIcon() {
        return createSvgIcon(ICON_SEARCH_PATH, 0.72, "search-bar-icon");
    }

    public static void bindSearchBarFocus(HBox searchBar, TextField input) {
        if (searchBar == null || input == null) {
            return;
        }
        input.focusedProperty().addListener((o, ov, focused) -> {
            if (focused) {
                if (!searchBar.getStyleClass().contains("student-search-bar-focused")) {
                    searchBar.getStyleClass().add("student-search-bar-focused");
                }
            } else {
                searchBar.getStyleClass().remove("student-search-bar-focused");
            }
        });
    }

    public static String normalizeSearch(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    public static boolean matchesSearchTokens(String query, String... fields) {
        String normQuery = normalizeSearch(query);
        if (normQuery.isEmpty()) {
            return true;
        }
        String[] tokens = normQuery.split("\\s+");
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            String tokenDigits = token.replaceAll("[^0-9]", "");
            boolean matched = false;
            if (fields != null) {
                for (String field : fields) {
                    if (field == null || field.isBlank()) continue;
                    if (normalizeSearch(field).contains(token)) {
                        matched = true;
                        break;
                    }
                    if (!tokenDigits.isEmpty() && tokenDigits.equals(token.replace("-", ""))
                            && field.replaceAll("[^0-9]", "").contains(tokenDigits)) {
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    private static String extractInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "ES";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        String first = parts[0].substring(0, 1);
        String last = parts[parts.length - 1].substring(0, 1);
        return (first + last).toUpperCase(Locale.ROOT);
    }

    private static int studentMatchRank(UsuarioSolicitante u, String normQuery, String queryDigits) {
        String idNorm = normalizeSearch(u.getIdentificadorInstitucional());
        String idDigits = u.getIdentificadorInstitucional() == null
                ? "" : u.getIdentificadorInstitucional().replaceAll("[^0-9]", "");
        String nomNorm = normalizeSearch(u.getNombreCompleto());
        if (!queryDigits.isEmpty() && idDigits.equals(queryDigits)) return 0;
        if (!queryDigits.isEmpty() && idDigits.startsWith(queryDigits)) return 1;
        if (!normQuery.isEmpty() && idNorm.startsWith(normQuery)) return 2;
        if (!normQuery.isEmpty() && nomNorm.startsWith(normQuery)) return 3;
        if (!normQuery.isEmpty() && nomNorm.contains(normQuery)) return 4;
        return 5;
    }

    private static String resolveStudentBadgeText(UsuarioSolicitante u) {
        if (!u.isActivo()) return "Inactivo";
        if (u.getPrestamosVencidos() > 0 || u.getIncidenciasPendientes() > 0) return "Con pendientes";
        return "Habilitado";
    }

    private static String resolveStudentBadgeStyle(UsuarioSolicitante u) {
        if (!u.isActivo()) return "badge-neutral";
        if (u.getPrestamosVencidos() > 0 || u.getIncidenciasPendientes() > 0) return "badge-danger";
        return "badge-success";
    }

    public record StudentSearchSelector(
            VBox container,
            TextField searchField,
            ComboBox<UsuarioSolicitante> comboBox,
            Label hintLabel
    ) {}

    public static StudentSearchSelector createStudentSearchSelector(
            List<UsuarioSolicitante> estudiantes, String searchPrompt) {
        String defaultPrompt = (searchPrompt != null && !searchPrompt.isBlank())
                ? searchPrompt : "Buscar por No. Cuenta UNAH, nombre o carrera...";
        String defaultHint = "Escriba No. de Cuenta, nombre o carrera — o haga clic en «Ver lista».";

        ObservableList<UsuarioSolicitante> filtrados = FXCollections.observableArrayList();
        ComboBox<UsuarioSolicitante> cmb = new ComboBox<>(filtrados);

        SVGPath searchIcon = createSearchIcon();
        StackPane iconHolder = new StackPane(searchIcon);
        iconHolder.setMinSize(18, 18);
        iconHolder.setPrefSize(18, 18);

        TextField txtBuscar = new TextField();
        txtBuscar.getStyleClass().setAll("text-field", "student-search-input");
        txtBuscar.setPromptText(defaultPrompt);
        applyMaxLength(txtBuscar, 80);
        HBox.setHgrow(txtBuscar, Priority.ALWAYS);

        Label lblCountPill = new Label();
        lblCountPill.getStyleClass().add("search-count-pill");
        lblCountPill.managedProperty().bind(lblCountPill.visibleProperty());
        lblCountPill.setVisible(false);

        Button btnClear = new Button("×");
        btnClear.getStyleClass().add("search-clear-btn");
        btnClear.setTooltip(new Tooltip("Limpiar búsqueda"));
        btnClear.setFocusTraversable(false);
        btnClear.managedProperty().bind(btnClear.visibleProperty());
        btnClear.setVisible(false);

        Button btnVerLista = new Button("Ver lista");
        btnVerLista.getStyleClass().add("search-browse-btn");
        btnVerLista.setTooltip(new Tooltip("Mostrar u ocultar lista de estudiantes"));
        btnVerLista.setFocusTraversable(false);

        HBox searchBar = new HBox(8, iconHolder, txtBuscar, lblCountPill, btnClear, btnVerLista);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.getStyleClass().add("student-search-bar");
        searchBar.disableProperty().bind(txtBuscar.disableProperty().or(cmb.disableProperty()));
        bindSearchBarFocus(searchBar, txtBuscar);

        ListView<UsuarioSolicitante> listResults = new ListView<>(filtrados);
        listResults.getStyleClass().add("student-results-list");
        listResults.setFixedCellSize(56);
        listResults.managedProperty().bind(listResults.visibleProperty());
        listResults.setVisible(false);

        Label lblEmpty = new Label();
        lblEmpty.getStyleClass().add("form-hint");
        lblEmpty.setWrapText(true);
        HBox emptyBox = new HBox(8, lblEmpty);
        emptyBox.setAlignment(Pos.CENTER_LEFT);
        emptyBox.getStyleClass().add("student-empty-box");
        emptyBox.managedProperty().bind(emptyBox.visibleProperty());
        emptyBox.setVisible(false);

        // Tarjeta del estudiante seleccionado
        Label lblSelAvatar = new Label();
        lblSelAvatar.getStyleClass().add("student-avatar-text-selected");
        StackPane selAvatar = new StackPane(lblSelAvatar);
        selAvatar.getStyleClass().add("student-avatar-selected");

        Label lblSelNombre = new Label();
        lblSelNombre.getStyleClass().add("student-selected-name");
        Label lblSelCuenta = new Label();
        lblSelCuenta.getStyleClass().add("student-account-chip");
        Label lblSelBadge = new Label();
        lblSelBadge.getStyleClass().add("badge");
        HBox selTopRow = new HBox(8, lblSelNombre, lblSelCuenta, lblSelBadge);
        selTopRow.setAlignment(Pos.CENTER_LEFT);

        Label lblSelMeta = new Label();
        lblSelMeta.getStyleClass().add("student-result-meta");
        lblSelMeta.setWrapText(true);

        VBox selInfo = new VBox(3, selTopRow, lblSelMeta);
        HBox.setHgrow(selInfo, Priority.ALWAYS);

        Button btnCambiar = new Button("Cambiar");
        btnCambiar.getStyleClass().add("btn-ghost");
        btnCambiar.setFocusTraversable(false);

        HBox selectedCard = new HBox(12, selAvatar, selInfo, btnCambiar);
        selectedCard.setAlignment(Pos.CENTER_LEFT);
        selectedCard.getStyleClass().add("student-selected-card");
        selectedCard.managedProperty().bind(selectedCard.visibleProperty());
        selectedCard.setVisible(false);

        Label lblHint = new Label(defaultHint);
        lblHint.getStyleClass().add("form-hint");
        lblHint.setWrapText(true);

        final boolean[] syncing = {false};

        Consumer<UsuarioSolicitante> seleccionar = item -> {
            if (item == null) return;
            syncing[0] = true;
            try {
                cmb.setValue(item);
                listResults.setVisible(false);
                emptyBox.setVisible(false);
                lblCountPill.setVisible(false);
                btnVerLista.setText("Ver lista");
                txtBuscar.clear();
                txtBuscar.setPromptText("Buscar otro estudiante por No. Cuenta o nombre...");
                btnClear.setVisible(false);
            } finally {
                syncing[0] = false;
            }
        };

        Runnable abrirListaCompleta = () -> {
            List<UsuarioSolicitante> todos = estudiantes.stream()
                    .sorted(Comparator.comparing(
                            u -> normalizeSearch(u.getNombreCompleto())))
                    .limit(30)
                    .toList();
            filtrados.setAll(todos);
            emptyBox.setVisible(todos.isEmpty());
            if (todos.isEmpty()) {
                lblEmpty.setText("No hay estudiantes activos registrados.");
                listResults.setVisible(false);
                lblCountPill.setVisible(false);
                btnVerLista.setText("Ver lista");
            } else {
                listResults.setPrefHeight(Math.min(todos.size(), 4) * 56.0 + 8.0);
                listResults.setVisible(true);
                listResults.getSelectionModel().clearSelection();
                lblCountPill.setText(todos.size() + (todos.size() == 1 ? " estudiante" : " estudiantes"));
                lblCountPill.setVisible(true);
                btnVerLista.setText("Ocultar");
            }
        };

        listResults.setCellFactory(lv -> new ListCell<>() {
            private final Label lblInit = new Label();
            private final StackPane avatar = new StackPane(lblInit);
            private final Label lblNom = new Label();
            private final Label lblCuenta = new Label();
            private final Label lblMeta = new Label();
            private final Label lblStatus = new Label();
            private final HBox topRow = new HBox(8, lblNom, lblCuenta);
            private final VBox info = new VBox(2, topRow, lblMeta);
            private final HBox root = new HBox(10, avatar, info, lblStatus);

            {
                topRow.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(info, Priority.ALWAYS);
                root.setAlignment(Pos.CENTER_LEFT);
                lblNom.getStyleClass().add("student-result-name");
                lblCuenta.getStyleClass().add("student-account-chip");
                lblMeta.getStyleClass().add("student-result-meta");
                setOnMouseClicked(ev -> {
                    UsuarioSolicitante item = getItem();
                    if (!isEmpty() && item != null) {
                        seleccionar.accept(item);
                    }
                });
            }

            @Override
            protected void updateItem(UsuarioSolicitante item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                boolean conAlerta = !item.isActivo()
                        || item.getPrestamosVencidos() > 0
                        || item.getIncidenciasPendientes() > 0;

                lblInit.setText(extractInitials(item.getNombreCompleto()));
                avatar.getStyleClass().setAll(conAlerta ? "student-avatar-warn" : "student-avatar");
                lblInit.getStyleClass().setAll(conAlerta ? "student-avatar-text-warn" : "student-avatar-text");

                lblNom.setText(item.getNombreCompleto());
                lblCuenta.setText(item.getIdentificadorInstitucional());

                String carrera = (item.getCarreraNombre() == null || item.getCarreraNombre().isBlank())
                        ? "UNAH Choluteca" : item.getCarreraNombre();
                String correo = (item.getCorreo() == null || item.getCorreo().isBlank())
                        ? "" : " · " + item.getCorreo();
                lblMeta.setText(carrera + correo);

                lblStatus.setText(resolveStudentBadgeText(item));
                lblStatus.getStyleClass().setAll("badge", resolveStudentBadgeStyle(item));

                setText(null);
                setGraphic(root);
            }
        });

        cmb.valueProperty().addListener((obs, oldV, sel) -> {
            if (sel == null) {
                selectedCard.setVisible(false);
                if (!syncing[0]) {
                    txtBuscar.setPromptText(defaultPrompt);
                }
                lblHint.setText(defaultHint);
            } else {
                lblSelAvatar.setText(extractInitials(sel.getNombreCompleto()));
                lblSelNombre.setText(sel.getNombreCompleto());
                lblSelCuenta.setText(sel.getIdentificadorInstitucional());
                lblSelBadge.setText(resolveStudentBadgeText(sel));
                lblSelBadge.getStyleClass().setAll("badge", resolveStudentBadgeStyle(sel));

                String carrera = (sel.getCarreraNombre() == null || sel.getCarreraNombre().isBlank())
                        ? "UNAH Choluteca" : sel.getCarreraNombre();
                StringBuilder meta = new StringBuilder(carrera);
                if (sel.getCorreo() != null && !sel.getCorreo().isBlank()) {
                    meta.append(" · ").append(sel.getCorreo());
                }
                if (sel.getTelefono() != null && !sel.getTelefono().isBlank()) {
                    meta.append(" · ").append(sel.getTelefono());
                }
                lblSelMeta.setText(meta.toString());

                selectedCard.setOpacity(0);
                selectedCard.setVisible(true);
                FadeTransition fade = new FadeTransition(Duration.millis(120), selectedCard);
                fade.setFromValue(0);
                fade.setToValue(1);
                fade.play();

                lblHint.setText("Estudiante seleccionado. Use «Cambiar» o escriba arriba para buscar otro.");
            }
        });

        txtBuscar.textProperty().addListener((obs, oldV, q) -> {
            if (syncing[0]) {
                return;
            }
            String term = q == null ? "" : q.trim();
            btnClear.setVisible(!term.isEmpty());

            if (cmb.getValue() != null && !term.isEmpty()) {
                syncing[0] = true;
                try {
                    cmb.setValue(null);
                } finally {
                    syncing[0] = false;
                }
            }

            if (term.isEmpty()) {
                filtrados.clear();
                listResults.setVisible(false);
                emptyBox.setVisible(false);
                lblCountPill.setVisible(false);
                btnVerLista.setText("Ver lista");
                if (cmb.getValue() == null) {
                    txtBuscar.setPromptText(defaultPrompt);
                    lblHint.setText(defaultHint);
                }
                return;
            }

            String normQuery = normalizeSearch(term);
            String termDigits = term.replaceAll("[^0-9]", "");
            List<UsuarioSolicitante> matches = estudiantes.stream()
                    .filter(u -> matchesSearchTokens(term,
                            u.getIdentificadorInstitucional(),
                            u.getNombreCompleto(),
                            u.getCarreraNombre(),
                            u.getCorreo()))
                    .sorted(Comparator
                            .<UsuarioSolicitante>comparingInt(u -> studentMatchRank(u, normQuery, termDigits))
                            .thenComparing(u -> normalizeSearch(u.getNombreCompleto())))
                    .limit(20)
                    .toList();

            if (termDigits.length() == 11) {
                Optional<UsuarioSolicitante> exacta = matches.stream()
                        .filter(u -> u.getIdentificadorInstitucional() != null
                                && u.getIdentificadorInstitucional().replaceAll("[^0-9]", "").equals(termDigits))
                        .findFirst();
                if (exacta.isPresent()) {
                    seleccionar.accept(exacta.get());
                    return;
                }
            }

            filtrados.setAll(matches);
            btnVerLista.setText("Ver lista");
            if (matches.isEmpty()) {
                listResults.setVisible(false);
                lblEmpty.setText("No se encontró ningún estudiante activo que coincida con \"" + term + "\".");
                emptyBox.setVisible(true);
                lblCountPill.setText("0 resultados");
                lblCountPill.setVisible(true);
                lblHint.setText("Pruebe con otro número de cuenta, nombre o carrera.");
            } else {
                emptyBox.setVisible(false);
                listResults.setPrefHeight(Math.min(matches.size(), 4) * 56.0 + 8.0);
                listResults.setVisible(true);
                listResults.getSelectionModel().select(0);
                lblCountPill.setText(matches.size() + (matches.size() == 1 ? " resultado" : " resultados"));
                lblCountPill.setVisible(true);
                lblHint.setText("Haga clic en un estudiante o use ↑ / ↓ y Enter para seleccionar.");
            }
        });

        btnClear.setOnAction(e -> {
            syncing[0] = true;
            try {
                txtBuscar.clear();
                btnClear.setVisible(false);
                filtrados.clear();
                listResults.setVisible(false);
                emptyBox.setVisible(false);
                lblCountPill.setVisible(false);
                btnVerLista.setText("Ver lista");
                cmb.setValue(null);
                txtBuscar.setPromptText(defaultPrompt);
                lblHint.setText(defaultHint);
            } finally {
                syncing[0] = false;
            }
            txtBuscar.requestFocus();
        });

        btnVerLista.setOnAction(e -> {
            if (listResults.isVisible()) {
                listResults.setVisible(false);
                emptyBox.setVisible(false);
                lblCountPill.setVisible(false);
                btnVerLista.setText("Ver lista");
            } else {
                abrirListaCompleta.run();
                txtBuscar.requestFocus();
            }
        });

        btnCambiar.setOnAction(e -> {
            syncing[0] = true;
            try {
                cmb.setValue(null);
                txtBuscar.clear();
                btnClear.setVisible(false);
                txtBuscar.setPromptText(defaultPrompt);
            } finally {
                syncing[0] = false;
            }
            abrirListaCompleta.run();
            txtBuscar.requestFocus();
        });

        txtBuscar.addEventFilter(KeyEvent.KEY_PRESSED, ev -> {
            if (ev.getCode() == KeyCode.DOWN) {
                ev.consume();
                if (!listResults.isVisible()) {
                    abrirListaCompleta.run();
                }
                if (!filtrados.isEmpty()) {
                    int idx = listResults.getSelectionModel().getSelectedIndex();
                    int next = (idx < 0) ? 0 : Math.min(filtrados.size() - 1, idx + 1);
                    listResults.getSelectionModel().select(next);
                    listResults.scrollTo(next);
                }
            } else if (ev.getCode() == KeyCode.UP && listResults.isVisible() && !filtrados.isEmpty()) {
                ev.consume();
                int idx = listResults.getSelectionModel().getSelectedIndex();
                int prev = (idx <= 0) ? 0 : idx - 1;
                listResults.getSelectionModel().select(prev);
                listResults.scrollTo(prev);
            } else if (ev.getCode() == KeyCode.ENTER && listResults.isVisible() && !filtrados.isEmpty()) {
                ev.consume();
                UsuarioSolicitante highlighted = listResults.getSelectionModel().getSelectedItem();
                seleccionar.accept(highlighted != null ? highlighted : filtrados.get(0));
            } else if (ev.getCode() == KeyCode.ESCAPE) {
                ev.consume();
                if (listResults.isVisible() || emptyBox.isVisible()) {
                    listResults.setVisible(false);
                    emptyBox.setVisible(false);
                    lblCountPill.setVisible(false);
                    btnVerLista.setText("Ver lista");
                } else if (!txtBuscar.getText().isEmpty()) {
                    btnClear.fire();
                }
            }
        });

        listResults.addEventFilter(KeyEvent.KEY_PRESSED, ev -> {
            if (ev.getCode() == KeyCode.ENTER) {
                UsuarioSolicitante highlighted = listResults.getSelectionModel().getSelectedItem();
                if (highlighted != null) {
                    ev.consume();
                    seleccionar.accept(highlighted);
                }
            }
        });

        Runnable handleDisabled = () -> {
            boolean dis = txtBuscar.isDisable() || cmb.isDisable();
            if (dis) {
                listResults.setVisible(false);
                emptyBox.setVisible(false);
                lblCountPill.setVisible(false);
                btnVerLista.setText("Ver lista");
            }
        };
        txtBuscar.disableProperty().addListener((o, ov, nv) -> handleDisabled.run());
        cmb.disableProperty().addListener((o, ov, nv) -> handleDisabled.run());

        VBox container = new VBox(6, searchBar, listResults, emptyBox, selectedCard, lblHint);
        return new StudentSearchSelector(container, txtBuscar, cmb, lblHint);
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

    public static StackPane createButtonIcon(String pathData, double scale, String styleClass) {
        SVGPath svg = createSvgIcon(pathData, scale, styleClass);
        StackPane box = new StackPane(new javafx.scene.Group(svg));
        box.setMinSize(14, 14);
        box.setPrefSize(14, 14);
        box.setMaxSize(14, 14);
        box.setMouseTransparent(true);
        return box;
    }

    private static Image loadSunImage(boolean goldVariant) {
        if (goldVariant) {
            if (sunGoldCache == null) {
                try (InputStream is = UiUtil.class.getResourceAsStream("/images/sol_unah_dorado.png")) {
                    if (is != null) {
                        sunGoldCache = new Image(is, 600, 0, true, true);
                    }
                } catch (Exception ignored) {
                    return null;
                }
            }
            return sunGoldCache;
        }
        if (sunNavyCache == null) {
            try (InputStream is = UiUtil.class.getResourceAsStream("/images/sol_unah.png")) {
                if (is != null) {
                    sunNavyCache = new Image(is, 600, 0, true, true);
                }
            } catch (Exception ignored) {
                return null;
            }
        }
        return sunNavyCache;
    }

    public static void installSunWatermark(StackPane container, boolean goldVariant, Pos alignment,
                                           double fitWidth, double opacity, double arcRadius,
                                           double offsetX, double offsetY) {
        Image img = loadSunImage(goldVariant);
        if (container == null || img == null || img.getWidth() <= 0) {
            return;
        }

        ImageView iv = new ImageView(img);
        iv.setFitWidth(fitWidth);
        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        iv.setOpacity(opacity);
        iv.setMouseTransparent(true);
        iv.setManaged(false);

        Pane bgLayer = new Pane(iv);
        bgLayer.setMinSize(0, 0);
        bgLayer.setPrefSize(0, 0);
        bgLayer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        bgLayer.setMouseTransparent(true);
        bgLayer.setPickOnBounds(false);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(bgLayer.widthProperty());
        clip.heightProperty().bind(bgLayer.heightProperty());
        if (arcRadius > 0) {
            clip.setArcWidth(arcRadius * 2.0);
            clip.setArcHeight(arcRadius * 2.0);
        }
        bgLayer.setClip(clip);

        Runnable reposition = () -> {
            double imgH = iv.getBoundsInLocal().getHeight() > 0
                    ? iv.getBoundsInLocal().getHeight()
                    : fitWidth * (img.getHeight() / img.getWidth());
            iv.setLayoutX(offsetX);
            double y;
            if (alignment == Pos.BOTTOM_LEFT) {
                y = bgLayer.getHeight() - imgH + offsetY;
            } else if (alignment == Pos.TOP_LEFT) {
                y = offsetY;
            } else {
                y = (bgLayer.getHeight() - imgH) / 2.0 + offsetY;
            }
            iv.setLayoutY(y);
        };

        bgLayer.widthProperty().addListener((o, ov, nv) -> reposition.run());
        bgLayer.heightProperty().addListener((o, ov, nv) -> reposition.run());
        reposition.run();

        container.getChildren().add(0, bgLayer);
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
            case "CRITICA" -> "Crítica";
            case "PREVENTIVA" -> "Preventiva";
            case "EN_ORDEN" -> "En orden";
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
                || up.equals("INACTIVO") || up.equals("BLOQUEADO") || up.equals("CRITICA")) {
            return "badge-danger";
        }
        if (up.contains("REPARACION") || up.contains("DESGASTE") || up.contains("INCIDENCIA")
                || up.contains("SEGUIMIENTO") || up.equals("MODERADA") || up.contains("RETRASO")
                || up.contains("DANO_FISICO") || up.contains("PENDIENTE") || up.equals("PREVENTIVA")) {
            return "badge-warning";
        }
        if (up.contains("DISPONIBLE") || up.contains("OPTIMO") || up.contains("DEVUELTO")
                || up.contains("RESUELTA") || up.equals("ACTIVO") || up.equals("HABILITADO")
                || up.equals("SÍ") || up.equals("SI") || up.equals("EN_ORDEN")) {
            return "badge-success";
        }
        if (up.contains("PRESTADO") || up.equals("BUENO") || up.equals("ESTUDIANTE")
                || up.equals("DOCENTE") || up.equals("LEVE")) {
            return "badge-info";
        }
        return "badge-neutral";
    }
}
