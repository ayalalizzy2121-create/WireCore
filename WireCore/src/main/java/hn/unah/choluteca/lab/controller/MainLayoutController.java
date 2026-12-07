package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.MainApp;
import hn.unah.choluteca.lab.config.MailConfig;
import hn.unah.choluteca.lab.model.Custodio;
import hn.unah.choluteca.lab.service.NotificacionService;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.SessionManager;
import hn.unah.choluteca.lab.util.UiUtil;
import hn.unah.choluteca.lab.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class MainLayoutController {

    private static MainLayoutController activeInstance;

    @FXML private StackPane rootStack;
    @FXML private StackPane sidebarContainer;
    @FXML private StackPane sidebarLogoHolder;
    @FXML private Label lblCustodioNombre;
    @FXML private Label lblCustodioRol;
    @FXML private Label lblCustodioArea;
    @FXML private Label lblTituloVista;
    @FXML private Label lblSubtituloVista;
    @FXML private Label lblEstadoCorreo;
    @FXML private Label lblScopeCustodio;
    @FXML private StackPane contentHost;
    @FXML private StackPane contentArea;

    @FXML private Button btnNavDashboard;
    @FXML private Button btnNavPrestamos;
    @FXML private Button btnNavInventario;
    @FXML private Button btnNavUsuarios;
    @FXML private Button btnNavIncidencias;
    @FXML private Button btnNavReportes;
    @FXML private Button btnConfigCorreo;

    private final NotificacionService notificacionService = new NotificacionService();
    private List<Button> navButtons;

    @FXML
    public void initialize() {
        activeInstance = this;
        UiUtil.attachToastHost(rootStack);

        navButtons = List.of(
                btnNavDashboard, btnNavPrestamos, btnNavInventario,
                btnNavUsuarios, btnNavIncidencias, btnNavReportes
        );

        configurarIconos();
        UiUtil.installSunWatermark(sidebarContainer, true, Pos.BOTTOM_LEFT, 235, 0.11, 0, -2, 24);
        UiUtil.installSunWatermark(contentHost, false, Pos.BOTTOM_LEFT, 380, 0.055, 0, -2, 20);
        actualizarEstadoCorreo();

        Custodio c = SessionManager.getCurrentCustodio();
        if (c != null) {
            if (SessionManager.isJefe()) {
                lblCustodioNombre.setText("Administrador");
                lblCustodioRol.setVisible(false);
                lblCustodioRol.setManaged(false);
                lblCustodioArea.setVisible(false);
                lblCustodioArea.setManaged(false);
            } else {
                lblCustodioNombre.setText(c.getNombreCompleto());
                lblCustodioRol.setText(UiUtil.formatEnum(c.getRol()));
                lblCustodioArea.setText(c.getAreaAsignada());
                lblCustodioRol.setVisible(true);
                lblCustodioRol.setManaged(true);
                lblCustodioArea.setVisible(true);
                lblCustodioArea.setManaged(true);
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd 'de' MMMM, yyyy", Locale.of("es", "HN"));
        lblScopeCustodio.setText("UNAH Choluteca · " + LocalDate.now().format(fmt));
        lblScopeCustodio.getStyleClass().setAll("topbar-date-pill");

        instalarAdaptacionPantalla();
        showDashboard();
    }

    private void instalarAdaptacionPantalla() {
        Runnable applyViewportSizing = () -> {
            double w = rootStack.getWidth();
            double h = rootStack.getHeight();
            if (w <= 0 || h <= 0) {
                Rectangle2D bounds = UiUtil.resolveVisualBounds(MainApp.getPrimaryStage());
                w = bounds.getWidth();
                h = bounds.getHeight();
            }
            boolean compact = UiUtil.isCompactViewport(w, h);
            sidebarContainer.setPrefWidth(compact ? 216 : 258);
            contentArea.setPadding(compact ? new Insets(10, 14, 10, 14) : new Insets(18, 22, 18, 22));
        };
        rootStack.widthProperty().addListener((obs, ov, nv) -> applyViewportSizing.run());
        rootStack.heightProperty().addListener((obs, ov, nv) -> applyViewportSizing.run());
        applyViewportSizing.run();
    }

    private void configurarIconos() {
        sidebarLogoHolder.getChildren().setAll(UiUtil.createWireCoreLogo(36, true));
        lblCustodioNombre.setGraphic(UiUtil.createSvgIcon(
                "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z",
                0.72, "sidebar-user-icon"));
        btnNavDashboard.setGraphic(UiUtil.createSvgIcon("M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z", 0.72, "nav-icon"));
        btnNavPrestamos.setGraphic(UiUtil.createSvgIcon("M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4z", 0.72, "nav-icon"));
        btnNavInventario.setGraphic(UiUtil.createSvgIcon("M20 6h-4V4c0-1.1-.9-2-2-2h-4c-1.1 0-2 .9-2 2v2H4c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-10-2h4v2h-4V4z", 0.72, "nav-icon"));
        btnNavUsuarios.setGraphic(UiUtil.createSvgIcon("M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5s-3 1.34-3 3 1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z", 0.72, "nav-icon"));
        btnNavIncidencias.setGraphic(UiUtil.createSvgIcon("M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z", 0.72, "nav-icon"));
        btnNavReportes.setGraphic(UiUtil.createSvgIcon("M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z", 0.72, "nav-icon"));
        btnConfigCorreo.setGraphic(UiUtil.createSvgIcon("M19.14 12.94c.04-.31.06-.63.06-.94s-.02-.63-.06-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.49.49 0 0 0-.59-.22l-2.39.96a7.02 7.02 0 0 0-1.62-.94l-.36-2.54a.48.48 0 0 0-.48-.41h-3.84a.48.48 0 0 0-.48.41l-.36 2.54a7.02 7.02 0 0 0-1.62.94l-2.39-.96a.49.49 0 0 0-.59.22L2.74 8.87a.48.48 0 0 0 .12.61l2.03 1.58c-.04.31-.06.63-.06.94s.02.63.06.94l-2.03 1.58a.48.48 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.04.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.48-.41l.36-2.54c.58-.24 1.12-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32a.48.48 0 0 0-.12-.61l-2.03-1.58zM12 15.6A3.6 3.6 0 1 1 12 8.4a3.6 3.6 0 0 1 0 7.2z", 0.68, "nav-icon"));
    }

    public static MainLayoutController getActiveInstance() {
        return activeInstance;
    }

    public void irANuevoPrestamo() {
        PrestamosController ctrl = cargarVista("/fxml/PrestamosView.fxml", btnNavPrestamos,
                "Préstamos y Devoluciones", "Entrega, seguimiento y devolución de equipos");
        if (ctrl != null) {
            ctrl.abrirFormularioNuevoPrestamo();
        }
    }

    public void irAPrestamosVencidos() {
        PrestamosController ctrl = cargarVista("/fxml/PrestamosView.fxml", btnNavPrestamos,
                "Préstamos y Devoluciones", "Entrega, seguimiento y devolución de equipos");
        if (ctrl != null) {
            ctrl.filtrarPorEstado("VENCIDO");
        }
    }

    public void irAPrestamo(String codigoPrestamo) {
        PrestamosController ctrl = cargarVista("/fxml/PrestamosView.fxml", btnNavPrestamos,
                "Préstamos y Devoluciones", "Entrega, seguimiento y devolución de equipos");
        if (ctrl != null) {
            ctrl.buscarPorCodigo(codigoPrestamo);
        }
    }

    public void irANuevoRecurso() {
        InventarioController ctrl = cargarVista("/fxml/InventarioView.fxml", btnNavInventario,
                "Inventario y Kits", "Equipos, herramientas, fotografías y kits");
        if (ctrl != null) {
            ctrl.abrirFormularioNuevoRecurso(false);
        }
    }

    public void irANuevoKit() {
        InventarioController ctrl = cargarVista("/fxml/InventarioView.fxml", btnNavInventario,
                "Inventario y Kits", "Equipos, herramientas, fotografías y kits");
        if (ctrl != null) {
            ctrl.abrirFormularioNuevoRecurso(true);
        }
    }

    public void irANuevoUsuario() {
        UsuariosController ctrl = cargarVista("/fxml/UsuariosView.fxml", btnNavUsuarios,
                "Estudiantes UNAH Choluteca", "Directorio de estudiantes habilitados");
        if (ctrl != null) {
            ctrl.abrirFormularioNuevoUsuario();
        }
    }

    @FXML
    private void showDashboard() {
        cargarVista("/fxml/DashboardView.fxml", btnNavDashboard,
                "Panel Principal", "Resumen general del laboratorio");
    }

    @FXML
    public void showPrestamos() {
        cargarVista("/fxml/PrestamosView.fxml", btnNavPrestamos,
                "Préstamos y Devoluciones", "Entrega, seguimiento y devolución de equipos");
    }

    @FXML
    public void showInventario() {
        cargarVista("/fxml/InventarioView.fxml", btnNavInventario,
                "Inventario y Kits", "Equipos, herramientas, fotografías y kits");
    }

    @FXML
    private void showUsuarios() {
        cargarVista("/fxml/UsuariosView.fxml", btnNavUsuarios,
                "Estudiantes UNAH Choluteca", "Directorio de estudiantes habilitados");
    }

    @FXML
    public void showIncidencias() {
        cargarVista("/fxml/IncidenciasView.fxml", btnNavIncidencias,
                "Incidencias y Daños", "Registro de daños, reparaciones y seguimiento");
    }

    @FXML
    public void showReportes() {
        cargarVista("/fxml/ReportesView.fxml", btnNavReportes,
                "Reportes y Auditorías", "Consultas operativas, actas e impresión");
    }

    private <T> T cargarVista(String fxmlPath, Button activeBtn, String titulo, String subtitulo) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource(fxmlPath)));
            Parent view = loader.load();
            UiUtil.enhanceInteractiveControls(view);
            contentArea.getChildren().setAll(view);
            UiUtil.playViewTransition(view);
            lblTituloVista.setText(titulo);
            lblSubtituloVista.setText(subtitulo);
            marcarBotonActivo(activeBtn);
            return loader.getController();
        } catch (IOException ex) {
            AlertUtil.error("Error al cargar vista", "No se pudo abrir la sección " + titulo + ": " + ex.getMessage());
            return null;
        }
    }

    private void marcarBotonActivo(Button active) {
        for (Button btn : navButtons) {
            boolean isCurrent = btn == active;
            btn.getStyleClass().removeAll("nav-button", "nav-button-active");
            btn.getStyleClass().add(isCurrent ? "nav-button-active" : "nav-button");
            if (btn.getGraphic() instanceof SVGPath svg) {
                svg.getStyleClass().setAll(isCurrent ? "nav-icon-active" : "nav-icon");
            }
        }
    }

    public void actualizarEstadoCorreo() {
        boolean ready = MailConfig.getInstance().isSmtpReady();
        lblEstadoCorreo.setVisible(true);
        lblEstadoCorreo.setManaged(true);
        lblEstadoCorreo.setCursor(Cursor.HAND);
        lblEstadoCorreo.setOnMouseClicked(e -> handleConfigurarCorreo());
        if (ready) {
            lblEstadoCorreo.setText("Correo SMTP: Activo");
            lblEstadoCorreo.getStyleClass().setAll("badge", "badge-success");
            lblEstadoCorreo.setTooltip(new Tooltip("Envío real activado. Clic para editar la configuración de correo."));
        } else {
            lblEstadoCorreo.setText("Correo: Modo Local (HTML)");
            lblEstadoCorreo.getStyleClass().setAll("badge", "badge-warning");
            lblEstadoCorreo.setTooltip(new Tooltip("SMTP desactivado (solo guarda vistas HTML en correos_generados/). Clic para configurar correo real."));
        }
    }

    @FXML
    private void handleConfigurarCorreo() {
        MailConfig cfg = MailConfig.getInstance();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Configuración de Correo SMTP");
        ButtonType btnGuardar = new ButtonType("Guardar Configuración", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        CheckBox chkEnabled = new CheckBox("Habilitar envío real de correos vía SMTP (si se desactiva, guarda vista previa HTML local)");
        chkEnabled.setSelected(cfg.isEnabled());

        TextField txtHost = new TextField(cfg.getHost());
        UiUtil.applyNoWhitespaceFilter(txtHost, 120);
        TextField txtPort = new TextField(cfg.getPort());
        UiUtil.applyDigitsLimit(txtPort, 5);
        CheckBox chkStarttls = new CheckBox("Usar STARTTLS (puerto 587)");
        chkStarttls.setSelected(cfg.isStarttls());
        TextField txtUser = new TextField(cfg.getUsername());
        txtUser.setPromptText("tucorreo@gmail.com");
        UiUtil.applyNoWhitespaceFilter(txtUser, 120);
        PasswordField txtPass = new PasswordField();
        txtPass.setText(cfg.getPassword());
        txtPass.setPromptText("Contraseña de aplicación (16 caracteres en Gmail)");
        TextField txtFromName = new TextField(cfg.getFromName());
        UiUtil.applyMaxLength(txtFromName, 120);

        Button chipGmail = new Button("Preset Gmail (587)");
        chipGmail.getStyleClass().add("chip-button");
        chipGmail.setOnAction(e -> {
            txtHost.setText("smtp.gmail.com");
            txtPort.setText("587");
            chkStarttls.setSelected(true);
        });

        Button chipOutlook = new Button("Preset Outlook / UNAH (587)");
        chipOutlook.getStyleClass().add("chip-button");
        chipOutlook.setOnAction(e -> {
            txtHost.setText("smtp.office365.com");
            txtPort.setText("587");
            chkStarttls.setSelected(true);
        });

        HBox presets = new HBox(8, new Label("Configuración rápida:"), chipGmail, chipOutlook);
        presets.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(60);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(40);
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        grid.add(UiUtil.createField("Servidor SMTP *", txtHost), 0, 0);
        grid.add(UiUtil.createField("Puerto *", txtPort), 1, 0);
        grid.add(chkStarttls, 0, 1, 2, 1);
        grid.add(UiUtil.createField("Correo remitente *", txtUser), 0, 2);
        grid.add(UiUtil.createField("Contraseña de aplicación *", txtPass), 1, 2);
        grid.add(UiUtil.createField("Nombre visible del remitente", txtFromName), 0, 3, 2, 1);

        TextField txtPruebaDestino = new TextField(cfg.getUsername());
        txtPruebaDestino.setPromptText("destino@correo.com");
        UiUtil.applyNoWhitespaceFilter(txtPruebaDestino, 120);
        HBox.setHgrow(txtPruebaDestino, Priority.ALWAYS);
        Button btnProbarEnvio = new Button("Enviar Correo de Prueba");
        btnProbarEnvio.getStyleClass().add("btn-gold");
        Label lblPruebaResultado = new Label();
        lblPruebaResultado.setWrapText(true);

        UiUtil.installAutoClearError(txtHost, txtPort, txtUser, txtPass, txtPruebaDestino);
        java.util.function.Supplier<String> validarSmtp = () -> {
            UiUtil.clearFieldErrors(txtHost, txtPort, txtUser, txtPass);
            if (!chkEnabled.isSelected()) {
                return null;
            }
            java.util.List<String> errs = new java.util.ArrayList<>();
            if (ValidationUtil.isBlank(txtHost.getText()) || !ValidationUtil.isValidHost(txtHost.getText())) {
                UiUtil.markFieldError(txtHost, true);
                errs.add("Ingrese un servidor SMTP válido sin espacios (ej. smtp.gmail.com).");
            }
            if (!ValidationUtil.isValidPuerto(txtPort.getText())) {
                UiUtil.markFieldError(txtPort, true);
                errs.add("El puerto SMTP debe ser un número válido entre 1 y 65535 (ej. 587 o 465).");
            }
            String errUser = ValidationUtil.validarEmail(txtUser.getText(), true);
            if (errUser != null) {
                UiUtil.markFieldError(txtUser, true);
                errs.add("Correo remitente: " + errUser);
            }
            if (ValidationUtil.isBlank(txtPass.getText())) {
                UiUtil.markFieldError(txtPass, true);
                errs.add("Ingrese la contraseña de aplicación SMTP.");
            }
            return UiUtil.formatValidationErrors(errs);
        };

        btnProbarEnvio.setOnAction(e -> {
            UiUtil.clearFieldErrors(txtPruebaDestino);
            String errSmtp = validarSmtp.get();
            if (errSmtp != null) {
                lblPruebaResultado.setText(errSmtp);
                lblPruebaResultado.getStyleClass().setAll("status-error");
                UiUtil.resizeDialogToScene(dialog);
                return;
            }
            String dest = ValidationUtil.safeTrim(txtPruebaDestino.getText());
            String destinoFinal = dest.isEmpty() ? ValidationUtil.safeTrim(txtUser.getText()) : dest;
            if (!destinoFinal.isEmpty() && !ValidationUtil.isValidEmail(destinoFinal)) {
                UiUtil.markFieldError(txtPruebaDestino, true);
                lblPruebaResultado.setText("Ingrese un correo destinatario de prueba válido (ej. destino@correo.com).");
                lblPruebaResultado.getStyleClass().setAll("status-error");
                UiUtil.resizeDialogToScene(dialog);
                return;
            }
            if (chkEnabled.isSelected() && destinoFinal.isEmpty()) {
                UiUtil.markFieldError(txtPruebaDestino, true);
                lblPruebaResultado.setText("Indique un correo destinatario para enviar la prueba.");
                lblPruebaResultado.getStyleClass().setAll("status-error");
                UiUtil.resizeDialogToScene(dialog);
                return;
            }
            String passNorm = normalizeMailPassword(txtHost.getText(), txtPass.getText());
            try {
                cfg.save(chkEnabled.isSelected(), txtHost.getText(), txtPort.getText(), true,
                        chkStarttls.isSelected(), txtUser.getText(), passNorm, txtFromName.getText());
                actualizarEstadoCorreo();
                lblPruebaResultado.setText("Enviando prueba...");
                lblPruebaResultado.getStyleClass().setAll("status-warn");
                notificacionService.enviarCorreoPrueba(destinoFinal, res -> {
                    if (res.esExitoso()) {
                        lblPruebaResultado.setText(res.mensaje());
                        lblPruebaResultado.getStyleClass().setAll("status-ok");
                        if (!res.enviadoPorSmtp() && res.archivoVistaPrevia() != null) {
                            try {
                                notificacionService.getHtmlService().abrirEnNavegador(res.archivoVistaPrevia());
                            } catch (IOException ignored) {
                            }
                        }
                    } else {
                        lblPruebaResultado.setText(res.error());
                        lblPruebaResultado.getStyleClass().setAll("status-error");
                    }
                    UiUtil.resizeDialogToScene(dialog);
                });
            } catch (IOException ex) {
                lblPruebaResultado.setText("No se pudo guardar mail.properties: " + ex.getMessage());
                lblPruebaResultado.getStyleClass().setAll("status-error");
            }
        });

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("1", "Servidor SMTP (Gmail / Outlook / Institucional)",
                        chkEnabled, presets, grid),
                UiUtil.createSectionCard("2", "Probar envío HTML ahora",
                        new HBox(8, txtPruebaDestino, btnProbarEnvio), lblPruebaResultado),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(620);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog, "Configuración de Correo SMTP",
                "Configure Gmail o Outlook para envío real de comprobantes y alertas",
                btnGuardar);

        UiUtil.attachValidation(dialog, btnGuardar, validarSmtp, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnGuardar) {
            try {
                String passNorm = normalizeMailPassword(txtHost.getText(), txtPass.getText());
                cfg.save(chkEnabled.isSelected(), txtHost.getText(), txtPort.getText(), true,
                        chkStarttls.isSelected(), txtUser.getText(), passNorm, txtFromName.getText());
                actualizarEstadoCorreo();
                AlertUtil.success("Configuración Guardada",
                        "¡Configuración de correo guardada exitosamente!",
                        cfg.isSmtpReady()
                                ? "SMTP activado: los comprobantes y alertas se enviarán en vivo."
                                : "Modo vista previa HTML activado (sin envío SMTP externo).");
            } catch (IOException ex) {
                AlertUtil.error("Error al guardar", "No se pudo escribir mail.properties: " + ex.getMessage());
            }
        }
    }

    private static String normalizeMailPassword(String host, String rawPassword) {
        if (rawPassword == null) {
            return "";
        }
        if (host != null && host.toLowerCase().contains("gmail")) {
            return rawPassword.replaceAll("\\s+", "");
        }
        return rawPassword;
    }

    @FXML
    private void handleLogout() {
        activeInstance = null;
        SessionManager.clear();
        try {
            MainApp.showLogin();
        } catch (IOException ex) {
            AlertUtil.error("Error", "No se pudo volver al login: " + ex.getMessage());
        }
    }
}
