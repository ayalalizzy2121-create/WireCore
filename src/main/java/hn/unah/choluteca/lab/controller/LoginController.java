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
import javafx.fxml.FXML;
import javafx.geometry.Insets;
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
    @FXML private StackPane emblemHolder;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Label lblEstadoBD;
    @FXML private Button btnConfigurarBD;
    @FXML private VBox boxCredencialesPrueba;

    private final AuthDAO authDAO = new AuthDAO();

    @FXML
    public void initialize() {
        emblemHolder.getChildren().setAll(UiUtil.createWireCoreLogo(54, true));
        boxCredencialesPrueba.setVisible(MOSTRAR_CREDENCIALES_PRUEBA);
        boxCredencialesPrueba.setManaged(MOSTRAR_CREDENCIALES_PRUEBA);
        actualizarEstadoBD();

        rootLogin.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, ev -> {
                    if (ev.isControlDown() && ev.isShiftDown() && ev.getCode() == KeyCode.D) {
                        ev.consume();
                        handleConfigurarBD();
                    }
                });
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
        String usuario = txtUsuario.getText() == null ? "" : txtUsuario.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        if (usuario.isEmpty() || password.isEmpty()) {
            mostrarError("Ingrese su usuario institucional y contraseña.");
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
        TextField txtPort = new TextField(cfg.getPort());
        UiUtil.applyDigitsLimit(txtPort, 5);
        TextField txtDb = new TextField(cfg.getDatabase());
        TextField txtUser = new TextField(cfg.getUser());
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

        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            if (ValidationUtil.isBlank(txtHost.getText()) || ValidationUtil.isBlank(txtPort.getText())
                    || ValidationUtil.isBlank(txtDb.getText()) || ValidationUtil.isBlank(txtUser.getText())) {
                return "Complete servidor, puerto, base de datos y usuario MySQL.";
            }
            if (!ValidationUtil.isValidPuerto(txtPort.getText())) {
                return "El puerto MySQL debe ser un número válido entre 1 y 65535 (por defecto 3306).";
            }
            return null;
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
