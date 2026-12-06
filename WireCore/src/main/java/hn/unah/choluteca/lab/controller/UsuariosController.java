package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.dao.CatalogoDAO;
import hn.unah.choluteca.lab.dao.UsuarioDAO;
import hn.unah.choluteca.lab.model.Carrera;
import hn.unah.choluteca.lab.model.UsuarioSolicitante;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.SessionManager;
import hn.unah.choluteca.lab.util.UiUtil;
import hn.unah.choluteca.lab.util.ValidationUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsuariosController {

    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevoUsuario;
    @FXML private Button btnEditarUsuario;
    @FXML private Label lblResumenUsuarios;

    @FXML private TableView<UsuarioSolicitante> tblUsuarios;
    @FXML private TableColumn<UsuarioSolicitante, String> colIdentificador;
    @FXML private TableColumn<UsuarioSolicitante, String> colNombre;
    @FXML private TableColumn<UsuarioSolicitante, String> colCarrera;
    @FXML private TableColumn<UsuarioSolicitante, String> colCorreo;
    @FXML private TableColumn<UsuarioSolicitante, String> colTelefono;
    @FXML private TableColumn<UsuarioSolicitante, Integer> colActivos;
    @FXML private TableColumn<UsuarioSolicitante, Integer> colVencidos;
    @FXML private TableColumn<UsuarioSolicitante, Integer> colIncidencias;
    @FXML private TableColumn<UsuarioSolicitante, String> colElegibilidad;
    @FXML private TableColumn<UsuarioSolicitante, String> colEstado;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    @FXML
    public void initialize() {
        boolean puedeEscribir = SessionManager.canOperateLoansAndInventory();
        btnNuevoUsuario.setDisable(!puedeEscribir);
        btnEditarUsuario.setDisable(!puedeEscribir);

        configurarTabla();

        txtBuscar.textProperty().addListener((o, ov, nv) -> handleBuscar());
        handleBuscar();
    }

    private void configurarTabla() {
        UiUtil.setEmptyPlaceholder(tblUsuarios, "No hay estudiantes que coincidan con la búsqueda.");

        colIdentificador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdentificadorInstitucional()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colCarrera.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCarreraNombre()));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo() == null ? "—" : d.getValue().getCorreo()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono() == null ? "—" : d.getValue().getTelefono()));
        colActivos.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getPrestamosActivos()));
        colVencidos.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getPrestamosVencidos()));
        colIncidencias.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getIncidenciasPendientes()));
        colElegibilidad.setCellValueFactory(d -> {
            UsuarioSolicitante u = d.getValue();
            boolean bloqueado = !u.isActivo() || u.getPrestamosVencidos() > 0 || u.getIncidenciasPendientes() > 0;
            return new SimpleStringProperty(bloqueado ? "BLOQUEADO" : "HABILITADO");
        });
        colElegibilidad.setCellFactory(UiUtil.createBadgeColumnCell());
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isActivo() ? "ACTIVO" : "INACTIVO"));
        colEstado.setCellFactory(UiUtil.createBadgeColumnCell());

        tblUsuarios.setRowFactory(tv -> {
            TableRow<UsuarioSolicitante> row = new TableRow<>();
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && !row.isEmpty() && SessionManager.canOperateLoansAndInventory()) {
                    handleEditar();
                }
            });
            return row;
        });
    }

    public void abrirFormularioNuevoUsuario() {
        if (SessionManager.canOperateLoansAndInventory()) {
            handleNuevo();
        }
    }

    @FXML
    private void handleLimpiar() {
        txtBuscar.clear();
        handleBuscar();
    }

    @FXML
    private void handleBuscar() {
        try {
            List<UsuarioSolicitante> lista = usuarioDAO.listar(
                    ValidationUtil.safeTrim(txtBuscar.getText()),
                    "ESTUDIANTE",
                    false
            );
            tblUsuarios.setItems(FXCollections.observableArrayList(lista));
            lblResumenUsuarios.setText(lista.size() + " estudiante(s)");
        } catch (SQLException ex) {
            AlertUtil.error("Error de consulta", "No se pudieron cargar los estudiantes: " + ex.getMessage());
        }
    }

    @FXML
    private void handleNuevo() {
        mostrarDialogoUsuario(null);
    }

    @FXML
    private void handleEditar() {
        UsuarioSolicitante seleccionado = tblUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un estudiante de la tabla para editar.");
            return;
        }
        mostrarDialogoUsuario(seleccionado);
    }

    private void mostrarDialogoUsuario(UsuarioSolicitante existente) {
        List<Carrera> carreras;
        try {
            carreras = catalogoDAO.listarCarreras();
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudo cargar el catálogo de carreras: " + ex.getMessage());
            return;
        }

        boolean esEdicion = existente != null;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(esEdicion ? "Editar Estudiante UNAH" : "Registrar Estudiante UNAH");
        ButtonType btnGuardar = new ButtonType(esEdicion ? "Guardar Cambios" : "Registrar Estudiante", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        TextField txtIdentificador = new TextField();
        txtIdentificador.setPromptText("Ej. 20232000145 (11 dígitos)");
        UiUtil.applyDigitsLimit(txtIdentificador, 11);

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo del estudiante");
        UiUtil.applyMaxLength(txtNombre, 120);

        ComboBox<Carrera> cmbCarrera = new ComboBox<>(FXCollections.observableArrayList(carreras));
        cmbCarrera.setMaxWidth(Double.MAX_VALUE);

        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("estudiante@unah.hn");
        UiUtil.applyMaxLength(txtCorreo, 120);

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("9845-1122 (8 dígitos HN)");
        UiUtil.applyHondurasPhoneMask(txtTelefono);

        CheckBox chkActivo = new CheckBox("Estudiante activo para solicitar préstamos");
        chkActivo.setSelected(true);

        if (esEdicion) {
            txtIdentificador.setText(existente.getIdentificadorInstitucional());
            txtNombre.setText(existente.getNombreCompleto());
            if (existente.getIdCarrera() != null) {
                carreras.stream()
                        .filter(c -> c.getIdCarrera() == existente.getIdCarrera())
                        .findFirst()
                        .ifPresent(cmbCarrera::setValue);
            }
            txtCorreo.setText(existente.getCorreo() == null ? "" : existente.getCorreo());
            txtTelefono.setText(existente.getTelefono() == null ? "" : existente.getTelefono());
            chkActivo.setSelected(existente.isActivo());
        } else if (!carreras.isEmpty()) {
            cmbCarrera.setValue(carreras.get(0));
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        grid.add(UiUtil.createField("Número de Cuenta UNAH (11 dígitos) *", txtIdentificador), 0, 0);
        grid.add(UiUtil.createField("Nombre completo *", txtNombre), 1, 0);
        grid.add(UiUtil.createField("Carrera universitaria (UNAH Choluteca) *", cmbCarrera), 0, 1, 2, 1);
        grid.add(UiUtil.createField("Correo institucional", txtCorreo), 0, 2);
        grid.add(UiUtil.createField("Teléfono Honduras (8 dígitos)", txtTelefono), 1, 2);
        if (esEdicion) {
            grid.add(chkActivo, 0, 3, 2, 1);
        }

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("1", "Ficha de Estudiante — UNAH Choluteca", grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(580);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog,
                esEdicion ? "Editar Estudiante UNAH" : "Registrar Estudiante UNAH",
                "Número de Cuenta de 11 dígitos y teléfono estándar de Honduras (8 dígitos)",
                btnGuardar);

        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            if (ValidationUtil.isBlank(txtIdentificador.getText()) || ValidationUtil.isBlank(txtNombre.getText())) {
                return "El Número de Cuenta UNAH y el nombre completo son obligatorios.";
            }
            if (!ValidationUtil.isValidCuentaUnah(txtIdentificador.getText())) {
                return "El Número de Cuenta UNAH debe tener exactamente 11 dígitos (ej. 20232000145).";
            }
            if (cmbCarrera.getValue() == null) {
                return "Debe seleccionar la carrera universitaria del estudiante.";
            }
            if (!ValidationUtil.isValidTelefonoHonduras(txtTelefono.getText())) {
                return "El teléfono de Honduras debe tener 8 dígitos e iniciar con 2, 3, 7, 8 o 9 (ej. 9845-1122).";
            }
            if (!ValidationUtil.isValidEmail(txtCorreo.getText())) {
                return "Ingrese un correo electrónico válido (ej. nombre@unah.hn).";
            }
            return null;
        }, lblErr);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnGuardar) {
            UsuarioSolicitante u = esEdicion ? existente : new UsuarioSolicitante();
            u.setTipoUsuario("ESTUDIANTE");
            u.setIdentificadorInstitucional(txtIdentificador.getText().trim());
            u.setNombreCompleto(txtNombre.getText().trim());
            u.setIdCarrera(cmbCarrera.getValue().getIdCarrera());
            u.setCorreo(ValidationUtil.safeTrim(txtCorreo.getText()));
            u.setTelefono(ValidationUtil.formatTelefonoHonduras(txtTelefono.getText()));
            u.setActivo(chkActivo.isSelected());

            try {
                if (esEdicion) {
                    usuarioDAO.actualizar(u);
                } else {
                    usuarioDAO.crear(u);
                }
                handleBuscar();
                if (esEdicion) {
                    AlertUtil.success("Estudiante Actualizado",
                            "¡Registro actualizado exitosamente!",
                            "Los datos de " + u.getNombreCompleto() + " (No. Cuenta " + u.getIdentificadorInstitucional() + ") se actualizaron correctamente.");
                } else {
                    AlertUtil.success("Estudiante Registrado",
                            "¡Estudiante registrado exitosamente!",
                            u.getNombreCompleto() + " (No. Cuenta " + u.getIdentificadorInstitucional() + ") quedó habilitado para solicitar préstamos.");
                }
            } catch (SQLException ex) {
                AlertUtil.error("Error al guardar estudiante", ex.getMessage());
            }
        }
    }
}
