package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.MainApp;
import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.config.DatabaseConfig;
import hn.unah.choluteca.lab.dao.AuthDAO;
import hn.unah.choluteca.lab.model.Custodio;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.SessionManager;
import hn.unah.choluteca.lab.util.UiUtil;
import hn.unah.choluteca.lab.util.ValidationUtil;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class LoginController {

    /** Cambie a true solo si desea mostrar credenciales de demostración en el Login. */
    public static final boolean MOSTRAR_CREDENCIALES_PRUEBA = false;

    @FXML private HBox rootLogin;
    @FXML private StackPane loginHeroContainer;
    @FXML private StackPane emblemHolder;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Label lblEstadoBD;
    @FXML private Button btnLogin;
    @FXML private Button btnConfigurarBD;
    @FXML private VBox boxCredencialesPrueba;

    private final AuthDAO authDAO = new AuthDAO();

    @FXML
    public void initialize() {
        UiUtil.installSunWatermark(loginHeroContainer, true, Pos.BOTTOM_LEFT, 390, 0.22, 0, -2, 16);
        emblemHolder.getChildren().setAll(UiUtil.createWireCoreLogo(54, true));
        btnLogin.setGraphic(UiUtil.createButtonIcon(
                "M11 7L9.6 8.4l2.6 2.6H2v2h10.2l-2.6 2.6L11 17l5-5-5-5zm9 12h-8v2h8c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2h-8v2h8v14z",
                0.60, "btn-icon"));
        btnLogin.setGraphicTextGap(7);
        btnConfigurarBD.setGraphic(UiUtil.createButtonIcon(
                "M12 2C6.48 2 2 4.02 2 6.5v11C2 19.98 6.48 22 12 22s10-2.02 10-4.5v-11C22 4.02 17.52 2 12 2zm0 2c4.42 0 8 1.34 8 2.5S16.42 9 12 9 4 7.66 4 6.5 7.58 4 12 4zm0 16c-4.42 0-8-1.34-8-2.5v-2.23c1.61.99 4.53 1.73 8 1.73s6.39-.74 8-1.73v2.23c0 1.16-3.58 2.5-8 2.5zm0-5.5c-4.42 0-8-1.34-8-2.5V9.77c1.61.99 4.53 1.73 8 1.73s6.39-.74 8-1.73V12c0 1.16-3.58 2.5-8 2.5z",
                0.56, "btn-icon"));
        btnConfigurarBD.setGraphicTextGap(6);
        UiUtil.applyNoWhitespaceFilter(txtUsuario, 60);
        UiUtil.installAutoClearError(txtUsuario, txtPassword);
        boxCredencialesPrueba.setVisible(MOSTRAR_CREDENCIALES_PRUEBA);
        boxCredencialesPrueba.setManaged(MOSTRAR_CREDENCIALES_PRUEBA);
        actualizarEstadoBD();

        EventHandler<KeyEvent> dbShortcutHandler = ev -> {
            if (ev.isControlDown() && ev.isShiftDown() && ev.getCode() == KeyCode.D) {
                ev.consume();
                handleConfigurarBD();
            }
        };
        if (rootLogin.getScene() != null) {
            rootLogin.getScene().addEventFilter(KeyEvent.KEY_PRESSED, dbShortcutHandler);
        }
        rootLogin.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, dbShortcutHandler);
            }
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, dbShortcutHandler);
            }
        });
    }

    private void actualizarEstadoBD() {
        Optional<String> err = ConexionBD.getConnectionError();
        if (err.isEmpty()) {
            lblEstadoBD.setText("UNAH Campus Choluteca · Sistema listo");
            lblEstadoBD.getStyleClass().setAll("page-subtitle");
            btnConfigurarBD.setVisible(false);
            btnConfigurarBD.setManaged(false);
        } else {
            lblEstadoBD.setText("Sin conexión: " + resumirErrorBD(err.get()));
            lblEstadoBD.getStyleClass().setAll("badge", "badge-danger");
            btnConfigurarBD.setVisible(true);
            btnConfigurarBD.setManaged(true);
        }
    }

    private String resumirErrorBD(String msg) {
        if (msg == null || msg.isBlank()) {
            return "error desconocido";
        }
        String lower = msg.toLowerCase();
        if (lower.contains("unknown database")) {
            return "falta crear BD '" + DatabaseConfig.getInstance().getDatabase() + "'";
        }
        if (lower.contains("access denied")) {
            return "usuario o contraseña incorrectos";
        }
        if (lower.contains("communications link failure") || lower.contains("connection refused")) {
            return "servidor MySQL no accesible";
        }
        return msg.length() > 50 ? msg.substring(0, 50) + "..." : msg;
    }

    @FXML
    private void handleDemoWilson() {
        txtUsuario.setText("wilson");
        txtPassword.setText("Lab123!");
        handleLogin();
    }

    @FXML
    private void handleLogin() {
        ocultarError();
        UiUtil.clearFieldErrors(txtUsuario, txtPassword);
        String usuario = txtUsuario.getText() == null ? "" : txtUsuario.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        if (usuario.isEmpty() || password.isEmpty()) {
            UiUtil.markFieldError(txtUsuario, usuario.isEmpty());
            UiUtil.markFieldError(txtPassword, password.isEmpty());
            mostrarError(usuario.isEmpty() && password.isEmpty()
                    ? "Ingrese su usuario institucional y contraseña."
                    : (usuario.isEmpty() ? "Ingrese su usuario institucional." : "Ingrese su contraseña."));
            return;
        }

        try {
            Optional<Custodio> opt = authDAO.autenticar(usuario, password);
            if (opt.isEmpty()) {
                mostrarError("Credenciales inválidas o usuario inactivo.");
                return;
            }
            SessionManager.setCurrentCustodio(opt.get());
            MainApp.showMainLayout();
        } catch (SQLException ex) {
            mostrarError("Error de conexión con MySQL: " + ex.getMessage());
        } catch (IOException ex) {
            AlertUtil.error("Error de interfaz", "No se pudo cargar la ventana principal: " + ex.getMessage());
        }
    }

    @FXML
    private void handleConfigurarBD() {
        DatabaseConfig cfg = DatabaseConfig.getInstance();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Configurar Conexión MySQL");
        ButtonType btnGuardar = new ButtonType("Guardar y Probar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        TextField txtHost = new TextField(cfg.getHost());
        UiUtil.applyNoWhitespaceFilter(txtHost, 120);
        TextField txtPort = new TextField(cfg.getPort());
        UiUtil.applyDigitsLimit(txtPort, 5);
        TextField txtDb = new TextField(cfg.getDatabase());
        UiUtil.applyNoWhitespaceFilter(txtDb, 64);
        TextField txtUser = new TextField(cfg.getUser());
        UiUtil.applyNoWhitespaceFilter(txtUser, 64);
        PasswordField txtPass = new PasswordField();
        txtPass.setText(cfg.getPassword());

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(65);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(35);
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        grid.add(UiUtil.createField("Servidor / Host *", txtHost), 0, 0);
        grid.add(UiUtil.createField("Puerto *", txtPort), 1, 0);
        grid.add(UiUtil.createField("Base de datos *", txtDb), 0, 1, 2, 1);
        grid.add(UiUtil.createField("Usuario MySQL *", txtUser), 0, 2);
        grid.add(UiUtil.createField("Contraseña", txtPass), 1, 2);

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("BD", "Parámetros del servidor MySQL 8.0", grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(460);

        dialog.getDialogPane().setContent(box);
        UiUtil.styleDialog(dialog, "Configurar Conexión MySQL",
                "Ajuste los datos de acceso a la base de datos de WireCore", btnGuardar);

        UiUtil.installAutoClearError(txtHost, txtPort, txtDb, txtUser);
        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            UiUtil.clearFieldErrors(txtHost, txtPort, txtDb, txtUser);
            java.util.List<String> errs = new java.util.ArrayList<>();
            if (ValidationUtil.isBlank(txtHost.getText()) || !ValidationUtil.isValidHost(txtHost.getText())) {
                UiUtil.markFieldError(txtHost, true);
                errs.add("Ingrese un servidor / host válido sin espacios (ej. localhost o 127.0.0.1).");
            }
            if (!ValidationUtil.isValidPuerto(txtPort.getText())) {
                UiUtil.markFieldError(txtPort, true);
                errs.add("El puerto MySQL debe ser un número válido entre 1 y 65535 (por defecto 3306).");
            }
            if (ValidationUtil.isBlank(txtDb.getText()) || !ValidationUtil.isValidDbName(txtDb.getText())) {
                UiUtil.markFieldError(txtDb, true);
                errs.add("El nombre de la base de datos solo debe contener letras, números y guiones bajos.");
            }
            if (ValidationUtil.isBlank(txtUser.getText()) || !ValidationUtil.isValidUsername(txtUser.getText())) {
                UiUtil.markFieldError(txtUser, true);
                errs.add("Ingrese un usuario MySQL válido sin espacios.");
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnGuardar) {
            try {
                cfg.save(txtHost.getText(), txtPort.getText(), txtDb.getText(), txtUser.getText(), txtPass.getText());
                actualizarEstadoBD();
                Optional<String> err = ConexionBD.getConnectionError();
                if (err.isEmpty()) {
                    AlertUtil.success("Conexión Exitosa",
                            "¡Conexión verificada exitosamente!",
                            "Conexión con MySQL verificada correctamente y guardada en db.properties.");
                } else {
                    AlertUtil.warning("Conexión fallida",
                            "Configuración guardada, pero no se pudo conectar con MySQL.\nDetalle: " + err.get()
                                    + "\n\nVerifique el servicio y que ejecutó sql/00_instalar_todo.sql.");
                }
            } catch (IOException ex) {
                AlertUtil.error("Error al guardar", "No se pudo escribir db.properties: " + ex.getMessage());
            }
        }
    }

    private void mostrarError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void ocultarError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
