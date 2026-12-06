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
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuariosController {

    @FXML private HBox boxSearchBar;
    @FXML private StackPane iconBuscarSlot;
    @FXML private TextField txtBuscar;
    @FXML private Button btnLimpiarBusqueda;
    @FXML private ComboBox<Carrera> cmbCarreraFiltro;
    @FXML private ToggleButton tglTodos;
    @FXML private ToggleButton tglHabilitados;
    @FXML private ToggleButton tglBloqueados;
    @FXML private ToggleButton tglInactivos;
    @FXML private Button btnLimpiar;
    @FXML private Button btnNuevoUsuario;
    @FXML private Button btnEditarUsuario;
    @FXML private Button btnToggleActivo;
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
    private final List<UsuarioSolicitante> todosEstudiantes = new ArrayList<>();
    private final ToggleGroup tgFiltroEstado = new ToggleGroup();

    @FXML
    public void initialize() {
        boolean puedeEscribir = SessionManager.canOperateLoansAndInventory();
        btnNuevoUsuario.setDisable(!puedeEscribir);
        btnEditarUsuario.setDisable(!puedeEscribir);
        btnToggleActivo.setDisable(true);

        configurarBuscadorYFiltros();
        configurarTabla();

        tblUsuarios.getSelectionModel().selectedItemProperty().addListener((o, ov, sel) -> actualizarBotonEstado(sel, puedeEscribir));
        handleBuscar();
    }

    private void configurarBuscadorYFiltros() {
        iconBuscarSlot.getChildren().setAll(UiUtil.createSearchIcon());
        UiUtil.bindSearchBarFocus(boxSearchBar, txtBuscar);

        btnLimpiarBusqueda.setTooltip(new Tooltip("Limpiar búsqueda"));
        btnLimpiarBusqueda.setFocusTraversable(false);
        btnLimpiarBusqueda.managedProperty().bind(btnLimpiarBusqueda.visibleProperty());
        btnLimpiarBusqueda.setVisible(false);

        btnLimpiar.managedProperty().bind(btnLimpiar.visibleProperty());
        btnLimpiar.setVisible(false);

        tglTodos.setToggleGroup(tgFiltroEstado);
        tglHabilitados.setToggleGroup(tgFiltroEstado);
        tglBloqueados.setToggleGroup(tgFiltroEstado);
        tglInactivos.setToggleGroup(tgFiltroEstado);
        tglTodos.setSelected(true);

        tgFiltroEstado.selectedToggleProperty().addListener((o, ov, nv) -> {
            if (nv == null && ov != null) {
                ov.setSelected(true);
                return;
            }
            aplicarFiltros();
        });

        cmbCarreraFiltro.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Carrera item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : (item == null ? "Todas las carreras" : item.getNombre()));
            }
        });
        cmbCarreraFiltro.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Carrera item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Todas las carreras" : item.getNombre());
            }
        });
        try {
            List<Carrera> items = new ArrayList<>();
            items.add(null);
            items.addAll(catalogoDAO.listarCarreras());
            cmbCarreraFiltro.setItems(FXCollections.observableArrayList(items));
            cmbCarreraFiltro.setValue(null);
        } catch (SQLException ignored) {
            cmbCarreraFiltro.setItems(FXCollections.observableArrayList((Carrera) null));
        }
        cmbCarreraFiltro.valueProperty().addListener((o, ov, nv) -> aplicarFiltros());

        txtBuscar.textProperty().addListener((o, ov, nv) -> aplicarFiltros());
        txtBuscar.addEventFilter(KeyEvent.KEY_PRESSED, ev -> {
            if (ev.getCode() == KeyCode.ESCAPE && !txtBuscar.getText().isEmpty()) {
                ev.consume();
                handleLimpiarBusqueda();
            }
        });
    }

    private void actualizarBotonEstado(UsuarioSolicitante sel, boolean puedeEscribir) {
        if (sel == null || !puedeEscribir) {
            btnToggleActivo.setDisable(true);
            btnToggleActivo.setText("Desactivar");
            btnToggleActivo.getStyleClass().removeAll("btn-danger", "btn-secondary");
            btnToggleActivo.getStyleClass().add("btn-danger");
            return;
        }
        btnToggleActivo.setDisable(false);
        btnToggleActivo.getStyleClass().removeAll("btn-danger", "btn-secondary");
        if (sel.isActivo()) {
            btnToggleActivo.setText("Desactivar");
            btnToggleActivo.getStyleClass().add("btn-danger");
        } else {
            btnToggleActivo.setText("Reactivar");
            btnToggleActivo.getStyleClass().add("btn-secondary");
        }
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
    private void handleLimpiarBusqueda() {
        txtBuscar.clear();
        txtBuscar.requestFocus();
    }

    @FXML
    private void handleLimpiar() {
        txtBuscar.clear();
        cmbCarreraFiltro.setValue(null);
        tglTodos.setSelected(true);
        aplicarFiltros();
    }

    @FXML
    private void handleBuscar() {
        try {
            List<UsuarioSolicitante> lista = usuarioDAO.listar("", "ESTUDIANTE", false);
            todosEstudiantes.clear();
            todosEstudiantes.addAll(lista);
            actualizarContadoresChips();
            aplicarFiltros();
        } catch (SQLException ex) {
            AlertUtil.error("Error de consulta", "No se pudieron cargar los estudiantes: " + ex.getMessage());
        }
    }

    private void actualizarContadoresChips() {
        int total = todosEstudiantes.size();
        int habilitados = 0;
        int bloqueados = 0;
        int inactivos = 0;
        for (UsuarioSolicitante u : todosEstudiantes) {
            if (!u.isActivo()) {
                inactivos++;
            } else if (u.getPrestamosVencidos() > 0 || u.getIncidenciasPendientes() > 0) {
                bloqueados++;
            } else {
                habilitados++;
            }
        }
        tglTodos.setText("Todos (" + total + ")");
        tglHabilitados.setText("Habilitados (" + habilitados + ")");
        tglBloqueados.setText("Con pendientes (" + bloqueados + ")");
        tglInactivos.setText("Inactivos (" + inactivos + ")");
    }

    private void aplicarFiltros() {
        String query = ValidationUtil.safeTrim(txtBuscar.getText());
        Carrera carreraSel = cmbCarreraFiltro.getValue();
        boolean hayBusqueda = !query.isEmpty();
        boolean hayFiltro = hayBusqueda || carreraSel != null || !tglTodos.isSelected();

        btnLimpiarBusqueda.setVisible(hayBusqueda);
        btnLimpiar.setVisible(hayFiltro);

        List<UsuarioSolicitante> filtrados = todosEstudiantes.stream()
                .filter(u -> {
                    if (tglHabilitados.isSelected()) {
                        return u.isActivo() && u.getPrestamosVencidos() == 0 && u.getIncidenciasPendientes() == 0;
                    }
                    if (tglBloqueados.isSelected()) {
                        return u.isActivo() && (u.getPrestamosVencidos() > 0 || u.getIncidenciasPendientes() > 0);
                    }
                    if (tglInactivos.isSelected()) {
                        return !u.isActivo();
                    }
                    return true;
                })
                .filter(u -> carreraSel == null
                        || (u.getIdCarrera() != null && u.getIdCarrera() == carreraSel.getIdCarrera()))
                .filter(u -> UiUtil.matchesSearchTokens(query,
                        u.getIdentificadorInstitucional(),
                        u.getNombreCompleto(),
                        u.getCarreraNombre(),
                        u.getCorreo(),
                        u.getTelefono()))
                .toList();

        tblUsuarios.setItems(FXCollections.observableArrayList(filtrados));
        lblResumenUsuarios.setText(hayFiltro
                ? "Mostrando " + filtrados.size() + " de " + todosEstudiantes.size() + " estudiantes"
                : todosEstudiantes.size() + (todosEstudiantes.size() == 1 ? " estudiante" : " estudiantes"));
        actualizarBotonEstado(tblUsuarios.getSelectionModel().getSelectedItem(), SessionManager.canOperateLoansAndInventory());
    }

    @FXML
    private void handleToggleActivo() {
        UsuarioSolicitante sel = tblUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un estudiante de la tabla.");
            return;
        }
        boolean desactivar = sel.isActivo();
        if (desactivar && (sel.getPrestamosActivos() > 0 || sel.getPrestamosVencidos() > 0)) {
            AlertUtil.warning("Acción bloqueada",
                    "No puede desactivar al estudiante mientras tenga préstamos activos o vencidos.");
            return;
        }
        String titulo = desactivar ? "Desactivar Estudiante (Borrado Lógico)" : "Reactivar Estudiante";
        String mensaje = desactivar
                ? "¿Confirma desactivar a " + sel.getNombreCompleto() + " (No. Cuenta " + sel.getIdentificadorInstitucional() + ")?"
                        + "\nSu historial de préstamos e incidencias se conservará intacto."
                : "¿Confirma reactivar a " + sel.getNombreCompleto() + " para habilitar nuevos préstamos?";
        if (!AlertUtil.confirm(titulo, mensaje)) {
            return;
        }
        sel.setActivo(!desactivar);
        try {
            usuarioDAO.actualizar(sel);
            handleBuscar();
            AlertUtil.success(
                    desactivar ? "Estudiante Desactivado" : "Estudiante Reactivado",
                    desactivar ? "¡Estudiante desactivado lógicamente!" : "¡Estudiante reactivado exitosamente!",
                    sel.getNombreCompleto() + " (" + sel.getIdentificadorInstitucional() + ")"
                            + (desactivar ? "\nQuedó inactivo conservando todo su historial." : "\nYa puede solicitar préstamos."));
        } catch (SQLException ex) {
            AlertUtil.error("Error al actualizar estado", ex.getMessage());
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
        UiUtil.applyPersonNameFilter(txtNombre, 120);

        ComboBox<Carrera> cmbCarrera = new ComboBox<>(FXCollections.observableArrayList(carreras));
        cmbCarrera.setMaxWidth(Double.MAX_VALUE);

        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("estudiante@unah.hn");
        UiUtil.applyNoWhitespaceFilter(txtCorreo, 120);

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
        box.setPrefWidth(620);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog,
                esEdicion ? "Editar Estudiante UNAH" : "Registrar Estudiante UNAH",
                "Número de Cuenta de 11 dígitos y teléfono estándar de Honduras (8 dígitos)",
                btnGuardar);

        UiUtil.installAutoClearError(txtIdentificador, txtNombre, cmbCarrera, txtCorreo, txtTelefono);
        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            UiUtil.clearFieldErrors(txtIdentificador, txtNombre, cmbCarrera, txtCorreo, txtTelefono);
            List<String> errs = new ArrayList<>();

            String errCuenta = ValidationUtil.validarCuentaUnah(txtIdentificador.getText());
            if (errCuenta != null) {
                UiUtil.markFieldError(txtIdentificador, true);
                errs.add(errCuenta);
            }
            String errNombre = ValidationUtil.validarNombrePersona(txtNombre.getText(), "El nombre completo");
            if (errNombre != null) {
                UiUtil.markFieldError(txtNombre, true);
                errs.add(errNombre);
            }
            if (cmbCarrera.getValue() == null) {
                UiUtil.markFieldError(cmbCarrera, true);
                errs.add("Seleccione la carrera universitaria del estudiante.");
            }
            String errCorreo = ValidationUtil.validarEmail(txtCorreo.getText(), false);
            if (errCorreo != null) {
                UiUtil.markFieldError(txtCorreo, true);
                errs.add(errCorreo);
            }
            String errTel = ValidationUtil.validarTelefonoHonduras(txtTelefono.getText());
            if (errTel != null) {
                UiUtil.markFieldError(txtTelefono, true);
                errs.add(errTel);
            }
            return UiUtil.formatValidationErrors(errs);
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
