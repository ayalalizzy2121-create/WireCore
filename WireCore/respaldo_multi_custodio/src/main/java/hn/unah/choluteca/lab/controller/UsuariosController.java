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
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsuariosController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbTipoFiltro;
    @FXML private Button btnNuevoUsuario;
    @FXML private Button btnEditarUsuario;
    @FXML private Label lblResumenUsuarios;

    @FXML private TableView<UsuarioSolicitante> tblUsuarios;
    @FXML private TableColumn<UsuarioSolicitante, String> colTipo;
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
        cmbTipoFiltro.setItems(FXCollections.observableArrayList("TODOS", "ESTUDIANTE", "DOCENTE"));
        cmbTipoFiltro.setValue("TODOS");

        boolean puedeEscribir = SessionManager.canOperateLoansAndInventory();
        btnNuevoUsuario.setDisable(!puedeEscribir);
        btnEditarUsuario.setDisable(!puedeEscribir);

        configurarTabla();

        txtBuscar.textProperty().addListener((o, ov, nv) -> handleBuscar());
        cmbTipoFiltro.valueProperty().addListener((o, ov, nv) -> handleBuscar());

        handleBuscar();
    }

    private void configurarTabla() {
        UiUtil.setEmptyPlaceholder(tblUsuarios, "No hay usuarios internos que coincidan con la búsqueda.");

        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoUsuario()));
        colTipo.setCellFactory(UiUtil.createBadgeColumnCell());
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
        cmbTipoFiltro.setValue("TODOS");
        handleBuscar();
    }

    @FXML
    private void handleBuscar() {
        try {
            List<UsuarioSolicitante> lista = usuarioDAO.listar(
                    ValidationUtil.safeTrim(txtBuscar.getText()),
                    cmbTipoFiltro.getValue(),
                    false
            );
            tblUsuarios.setItems(FXCollections.observableArrayList(lista));
            lblResumenUsuarios.setText(lista.size() + " usuario(s)");
        } catch (SQLException ex) {
            AlertUtil.error("Error de consulta", "No se pudieron cargar los usuarios: " + ex.getMessage());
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
            AlertUtil.warning("Selección requerida", "Seleccione un usuario de la tabla para editar.");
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
        dialog.setTitle(esEdicion ? "Editar Usuario Interno" : "Registrar Usuario Interno");
        ButtonType btnGuardar = new ButtonType(esEdicion ? "Guardar Cambios" : "Registrar Usuario", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        ToggleGroup tgTipo = new ToggleGroup();
        ToggleButton tglEst = new ToggleButton("Estudiante (No. Cuenta UNAH)");
        ToggleButton tglDoc = new ToggleButton("Docente (Código Empleado)");
        tglEst.setToggleGroup(tgTipo);
        tglDoc.setToggleGroup(tgTipo);
        tglEst.getStyleClass().add("toggle-pill");
        tglDoc.getStyleClass().add("toggle-pill");
        tgTipo.selectedToggleProperty().addListener((o, ov, nv) -> {
            if (nv == null && ov != null) ov.setSelected(true);
        });

        TextField txtIdentificador = new TextField();
        txtIdentificador.setPromptText("Ej. 20242000123 o DOC-0412");
        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo");
        ComboBox<Carrera> cmbCarrera = new ComboBox<>(FXCollections.observableArrayList(carreras));
        cmbCarrera.setMaxWidth(Double.MAX_VALUE);
        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("usuario@unah.hn");
        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("9999-9999");
        CheckBox chkActivo = new CheckBox("Usuario activo para solicitar préstamos");
        chkActivo.setSelected(true);

        tglDoc.selectedProperty().addListener((obs, oldV, esDocente) -> {
            cmbCarrera.setDisable(esDocente);
            if (esDocente) {
                cmbCarrera.setValue(null);
            } else if (cmbCarrera.getValue() == null && !carreras.isEmpty()) {
                cmbCarrera.setValue(carreras.get(0));
            }
        });

        if (esEdicion) {
            if ("DOCENTE".equals(existente.getTipoUsuario())) tglDoc.setSelected(true);
            else tglEst.setSelected(true);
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
        } else {
            tglEst.setSelected(true);
            if (!carreras.isEmpty()) {
                cmbCarrera.setValue(carreras.get(0));
            }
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

        grid.add(UiUtil.createField("No. Cuenta / Código Empleado *", txtIdentificador), 0, 0);
        grid.add(UiUtil.createField("Nombre completo *", txtNombre), 1, 0);
        grid.add(UiUtil.createField("Carrera universitaria (estudiantes)", cmbCarrera), 0, 1, 2, 1);
        grid.add(UiUtil.createField("Correo institucional", txtCorreo), 0, 2);
        grid.add(UiUtil.createField("Teléfono de contacto", txtTelefono), 1, 2);
        if (esEdicion) {
            grid.add(chkActivo, 0, 3, 2, 1);
        }

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("1", "Identificación Universitaria", new HBox(10, tglEst, tglDoc), grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(580);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog,
                esEdicion ? "Editar Usuario Interno" : "Registrar Usuario Interno",
                "Solo estudiantes y docentes de la universidad (sin personas externas)",
                btnGuardar);

        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            if (ValidationUtil.isBlank(txtIdentificador.getText()) || ValidationUtil.isBlank(txtNombre.getText())) {
                return "El número de cuenta/código y el nombre completo son obligatorios.";
            }
            if (tglEst.isSelected() && cmbCarrera.getValue() == null) {
                return "Debe seleccionar una carrera universitaria para el estudiante.";
            }
            return null;
        }, lblErr);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnGuardar) {
            String tipo = tglDoc.isSelected() ? "DOCENTE" : "ESTUDIANTE";
            UsuarioSolicitante u = esEdicion ? existente : new UsuarioSolicitante();
            u.setTipoUsuario(tipo);
            u.setIdentificadorInstitucional(txtIdentificador.getText().trim());
            u.setNombreCompleto(txtNombre.getText().trim());
            u.setIdCarrera("ESTUDIANTE".equals(tipo) && cmbCarrera.getValue() != null
                    ? cmbCarrera.getValue().getIdCarrera() : null);
            u.setCorreo(ValidationUtil.safeTrim(txtCorreo.getText()));
            u.setTelefono(ValidationUtil.safeTrim(txtTelefono.getText()));
            u.setActivo(chkActivo.isSelected());

            try {
                if (esEdicion) {
                    usuarioDAO.actualizar(u);
                    UiUtil.showToast("Usuario actualizado: " + u.getNombreCompleto(), UiUtil.ToastType.SUCCESS);
                } else {
                    usuarioDAO.crear(u);
                    UiUtil.showToast("Usuario registrado: " + u.getNombreCompleto(), UiUtil.ToastType.SUCCESS);
                }
                handleBuscar();
            } catch (SQLException ex) {
                AlertUtil.error("Error al guardar usuario", ex.getMessage());
            }
        }
    }
}
