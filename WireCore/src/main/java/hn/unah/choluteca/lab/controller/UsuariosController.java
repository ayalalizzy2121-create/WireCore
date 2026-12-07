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
import java.util.Locale;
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
    @FXML private Button btnRefrescar;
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
    private boolean suprimiendoFiltros = false;

    @FXML
    public void initialize() {
        boolean puedeEscribir = SessionManager.canOperateLoansAndInventory();
        btnNuevoUsuario.setDisable(!puedeEscribir);
        btnEditarUsuario.setDisable(true);
        btnToggleActivo.setDisable(true);
        configurarIconosAcciones();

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

        tglTodos.setGraphic(UiUtil.createButtonIcon(
                "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5s-3 1.34-3 3 1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z",
                0.56, "chip-icon"));
        tglHabilitados.setGraphic(UiUtil.createButtonIcon(
                "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z",
                0.56, "chip-icon"));
        tglBloqueados.setGraphic(UiUtil.createButtonIcon(
                "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
                0.56, "chip-icon"));
        tglInactivos.setGraphic(UiUtil.createButtonIcon(
                "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zM4 12c0-4.42 3.58-8 8-8 1.85 0 3.55.63 4.9 1.69L5.69 16.9C4.63 15.55 4 13.85 4 12zm8 8c-1.85 0-3.55-.63-4.9-1.69L18.31 7.1C19.37 8.45 20 10.15 20 12c0 4.42-3.58 8-8 8z",
                0.56, "chip-icon"));

        tgFiltroEstado.selectedToggleProperty().addListener((o, ov, nv) -> {
            if (nv == null && ov != null) {
                ov.setSelected(true);
                return;
            }
            if (!suprimiendoFiltros) {
                aplicarFiltros();
            }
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
        } catch (SQLException ex) {
            cmbCarreraFiltro.setItems(FXCollections.observableArrayList((Carrera) null));
            cmbCarreraFiltro.setValue(null);
            UiUtil.showToast("No se pudieron cargar las carreras: " + ex.getMessage(), UiUtil.ToastType.WARNING);
        }
        cmbCarreraFiltro.valueProperty().addListener((o, ov, nv) -> {
            if (!suprimiendoFiltros) {
                aplicarFiltros();
            }
        });

        txtBuscar.textProperty().addListener((o, ov, nv) -> {
            if (!suprimiendoFiltros) {
                aplicarFiltros();
            }
        });
        txtBuscar.addEventFilter(KeyEvent.KEY_PRESSED, ev -> {
            if (ev.getCode() == KeyCode.ESCAPE && txtBuscar.getText() != null && !txtBuscar.getText().isEmpty()) {
                ev.consume();
                handleLimpiarBusqueda();
            }
        });
    }

    private void configurarIconosAcciones() {
        btnLimpiar.setGraphic(UiUtil.createButtonIcon(
                "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z",
                0.56, "btn-icon"));
        btnLimpiar.setGraphicTextGap(6);

        btnRefrescar.setGraphic(UiUtil.createButtonIcon(
                "M17.65 6.35A7.958 7.958 0 0 0 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z",
                0.56, "btn-icon"));
        btnRefrescar.setGraphicTextGap(6);

        btnNuevoUsuario.setGraphic(UiUtil.createButtonIcon(
                "M15 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm-9-2V7H4v3H1v2h3v3h2v-3h3v-2H6zm9 4c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z",
                0.56, "btn-icon"));
        btnNuevoUsuario.setGraphicTextGap(7);

        btnEditarUsuario.setGraphic(UiUtil.createButtonIcon(
                "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
                0.56, "btn-icon"));
        btnEditarUsuario.setGraphicTextGap(6);

        btnToggleActivo.setGraphicTextGap(6);
    }

    private void actualizarBotonEstado(UsuarioSolicitante sel, boolean puedeEscribir) {
        btnEditarUsuario.setDisable(sel == null || !puedeEscribir);
        String iconBlock = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zM4 12c0-4.42 3.58-8 8-8 1.85 0 3.55.63 4.9 1.69L5.69 16.9C4.63 15.55 4 13.85 4 12zm8 8c-1.85 0-3.55-.63-4.9-1.69L18.31 7.1C19.37 8.45 20 10.15 20 12c0 4.42-3.58 8-8 8z";
        String iconCheck = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z";
        if (sel == null || !puedeEscribir) {
            btnToggleActivo.setDisable(true);
            btnToggleActivo.setText("Desactivar");
            btnToggleActivo.setGraphic(UiUtil.createButtonIcon(iconBlock, 0.56, "btn-icon"));
            UiUtil.styleInlineButton(btnToggleActivo, "btn-danger");
            return;
        }
        btnToggleActivo.setDisable(false);
        if (sel.isActivo()) {
            btnToggleActivo.setText("Desactivar");
            btnToggleActivo.setGraphic(UiUtil.createButtonIcon(iconBlock, 0.56, "btn-icon"));
            UiUtil.styleInlineButton(btnToggleActivo, "btn-danger");
        } else {
            btnToggleActivo.setText("Reactivar");
            btnToggleActivo.setGraphic(UiUtil.createButtonIcon(iconCheck, 0.56, "btn-icon"));
            UiUtil.styleInlineButton(btnToggleActivo, "btn-secondary");
        }
    }

    private void configurarTabla() {
        UiUtil.setEmptyPlaceholder(tblUsuarios, "No hay estudiantes que coincidan con la búsqueda.");

        colIdentificador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdentificadorInstitucional()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colCarrera.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCarreraNombre()));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(
                ValidationUtil.isBlank(d.getValue().getCorreo()) ? "—" : d.getValue().getCorreo()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(
                ValidationUtil.isBlank(d.getValue().getTelefono()) ? "—" : d.getValue().getTelefono()));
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
        suprimiendoFiltros = true;
        try {
            txtBuscar.clear();
            cmbCarreraFiltro.setValue(null);
            tglTodos.setSelected(true);
        } finally {
            suprimiendoFiltros = false;
        }
        aplicarFiltros();
    }

    @FXML
    private void handleRefrescar() {
        handleBuscar();
        UiUtil.showToast("Listado de estudiantes actualizado.", UiUtil.ToastType.INFO);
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

        UsuarioSolicitante prevSel = tblUsuarios.getSelectionModel().getSelectedItem();
        Integer prevId = prevSel != null ? prevSel.getIdUsuario() : null;

        tblUsuarios.setItems(FXCollections.observableArrayList(filtrados));
        if (prevId != null) {
            filtrados.stream()
                    .filter(u -> u.getIdUsuario() == prevId)
                    .findFirst()
                    .ifPresentOrElse(
                            u -> tblUsuarios.getSelectionModel().select(u),
                            () -> tblUsuarios.getSelectionModel().clearSelection());
        } else {
            tblUsuarios.getSelectionModel().clearSelection();
        }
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
        if (desactivar && (sel.getPrestamosActivos() > 0
                || sel.getPrestamosVencidos() > 0
                || sel.getIncidenciasPendientes() > 0)) {
            AlertUtil.warning("Acción bloqueada",
                    "No puede desactivar al estudiante mientras tenga préstamos activos, vencidos o incidencias pendientes.");
            return;
        }
        String titulo = desactivar ? "Desactivar Estudiante" : "Reactivar Estudiante";
        String mensaje = desactivar
                ? "¿Confirma desactivar a " + sel.getNombreCompleto() + " (No. Cuenta " + sel.getIdentificadorInstitucional() + ")?"
                        + "\nSu historial de préstamos e incidencias se conservará intacto."
                : "¿Confirma reactivar a " + sel.getNombreCompleto() + " para habilitar nuevos préstamos?";
        if (!AlertUtil.confirm(titulo, mensaje)) {
            return;
        }
        UsuarioSolicitante draft = copiarUsuario(sel);
        draft.setActivo(!desactivar);
        try {
            usuarioDAO.actualizar(draft);
            handleBuscar();
            AlertUtil.success(
                    desactivar ? "Estudiante Desactivado" : "Estudiante Reactivado",
                    desactivar ? "¡Estudiante desactivado!" : "¡Estudiante reactivado exitosamente!",
                    draft.getNombreCompleto() + " (" + draft.getIdentificadorInstitucional() + ")"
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

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo del estudiante");

        ComboBox<Carrera> cmbCarrera = new ComboBox<>(FXCollections.observableArrayList(carreras));
        cmbCarrera.setMaxWidth(Double.MAX_VALUE);

        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("estudiante@unah.hn");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("9845-1122 (8 dígitos HN)");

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

        UiUtil.applyDigitsLimit(txtIdentificador, 11);
        UiUtil.applyPersonNameFilter(txtNombre, 120);
        UiUtil.applyNoWhitespaceFilter(txtCorreo, 120);
        UiUtil.applyHondurasPhoneMask(txtTelefono);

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

        UiUtil.installAutoClearError(txtIdentificador, txtNombre, cmbCarrera, txtCorreo, txtTelefono, chkActivo);
        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            UiUtil.clearFieldErrors(txtIdentificador, txtNombre, cmbCarrera, txtCorreo, txtTelefono, chkActivo);
            List<String> errs = new ArrayList<>();

            String errCuenta = ValidationUtil.validarCuentaUnah(txtIdentificador.getText());
            if (errCuenta != null) {
                UiUtil.markFieldError(txtIdentificador, true);
                errs.add(errCuenta);
            } else {
                String cuenta = ValidationUtil.safeTrim(txtIdentificador.getText());
                boolean duplicada = todosEstudiantes.stream()
                        .anyMatch(u -> cuenta.equals(u.getIdentificadorInstitucional())
                                && (!esEdicion || u.getIdUsuario() != existente.getIdUsuario()));
                if (duplicada) {
                    UiUtil.markFieldError(txtIdentificador, true);
                    errs.add("Ya existe otro estudiante registrado con el No. de Cuenta " + cuenta + ".");
                }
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
            } else {
                String correo = ValidationUtil.safeTrim(txtCorreo.getText()).toLowerCase(Locale.ROOT);
                if (!correo.isEmpty()) {
                    boolean correoDuplicado = todosEstudiantes.stream()
                            .anyMatch(u -> u.getCorreo() != null
                                    && correo.equalsIgnoreCase(u.getCorreo().trim())
                                    && (!esEdicion || u.getIdUsuario() != existente.getIdUsuario()));
                    if (correoDuplicado) {
                        UiUtil.markFieldError(txtCorreo, true);
                        errs.add("Ya existe otro estudiante registrado con el correo institucional " + correo + ".");
                    }
                }
            }
            String errTel = ValidationUtil.validarTelefonoHonduras(txtTelefono.getText());
            if (errTel != null) {
                UiUtil.markFieldError(txtTelefono, true);
                errs.add(errTel);
            }
            if (esEdicion && !chkActivo.isSelected()
                    && (existente.getPrestamosActivos() > 0
                            || existente.getPrestamosVencidos() > 0
                            || existente.getIncidenciasPendientes() > 0)) {
                UiUtil.markFieldError(chkActivo, true);
                errs.add("No puede desactivar al estudiante mientras tenga préstamos activos/vencidos o incidencias pendientes.");
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnGuardar) {
            UsuarioSolicitante u = esEdicion ? copiarUsuario(existente) : new UsuarioSolicitante();
            u.setTipoUsuario("ESTUDIANTE");
            u.setIdentificadorInstitucional(txtIdentificador.getText().trim());
            u.setNombreCompleto(txtNombre.getText().trim());
            u.setIdCarrera(cmbCarrera.getValue().getIdCarrera());
            u.setCorreo(ValidationUtil.safeTrim(txtCorreo.getText()).toLowerCase(Locale.ROOT));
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

    private static UsuarioSolicitante copiarUsuario(UsuarioSolicitante src) {
        UsuarioSolicitante copy = new UsuarioSolicitante();
        copy.setIdUsuario(src.getIdUsuario());
        copy.setTipoUsuario(src.getTipoUsuario());
        copy.setIdentificadorInstitucional(src.getIdentificadorInstitucional());
        copy.setNombreCompleto(src.getNombreCompleto());
        copy.setIdCarrera(src.getIdCarrera());
        copy.setCarreraNombre(src.getCarreraNombre());
        copy.setCorreo(src.getCorreo());
        copy.setTelefono(src.getTelefono());
        copy.setActivo(src.isActivo());
        copy.setPrestamosActivos(src.getPrestamosActivos());
        copy.setPrestamosVencidos(src.getPrestamosVencidos());
        copy.setIncidenciasPendientes(src.getIncidenciasPendientes());
        return copy;
    }
}
