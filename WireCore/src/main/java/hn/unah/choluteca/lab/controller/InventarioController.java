package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.dao.CatalogoDAO;
import hn.unah.choluteca.lab.dao.RecursoDAO;
import hn.unah.choluteca.lab.model.CategoriaRecurso;
import hn.unah.choluteca.lab.model.HistorialEstadoRecurso;
import hn.unah.choluteca.lab.model.KitComponente;
import hn.unah.choluteca.lab.model.Recurso;
import hn.unah.choluteca.lab.service.ImagenRecursoService;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.SessionManager;
import hn.unah.choluteca.lab.util.UiUtil;
import hn.unah.choluteca.lab.util.ValidationUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InventarioController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<CategoriaRecurso> cmbCategoriaFiltro;
    @FXML private ComboBox<String> cmbEstadoFiltro;
    @FXML private Button btnLimpiar;
    @FXML private Button btnNuevoKit;
    @FXML private Button btnNuevoRecurso;
    @FXML private Button btnEditarRecurso;
    @FXML private Button btnGestionarKit;
    @FXML private Button btnCambiarEstado;
    @FXML private Button btnVerFoto;
    @FXML private Button btnVerHistorial;
    @FXML private Label lblResumenInventario;

    @FXML private TableView<Recurso> tblRecursos;
    @FXML private TableColumn<Recurso, String> colInventario;
    @FXML private TableColumn<Recurso, String> colNombre;
    @FXML private TableColumn<Recurso, String> colCategoria;
    @FXML private TableColumn<Recurso, String> colEsKit;
    @FXML private TableColumn<Recurso, String> colStock;
    @FXML private TableColumn<Recurso, String> colEstadoFisico;
    @FXML private TableColumn<Recurso, String> colEstadoOperativo;
    @FXML private TableColumn<Recurso, String> colVidaUtil;

    // Panel lateral de vista rápida y kit
    @FXML private StackPane boxPreviewImagen;
    @FXML private Label lblDetalleCodigo;
    @FXML private Label lblDetalleNombre;
    @FXML private Label lblDetalleMeta;
    @FXML private Label lblDetalleObs;
    @FXML private TableView<KitComponente> tblDetalleKit;
    @FXML private TableColumn<KitComponente, String> colDetKitNombre;
    @FXML private TableColumn<KitComponente, Integer> colDetKitCant;
    @FXML private TableColumn<KitComponente, String> colDetKitObs;
    @FXML private HBox boxKitRapido;
    @FXML private TextField txtKitRapidoNombre;
    @FXML private Spinner<Integer> spnKitRapidoCant;
    @FXML private Button btnKitRapidoAgregar;
    @FXML private Button btnKitRapidoQuitar;

    private final RecursoDAO recursoDAO = new RecursoDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final ImagenRecursoService imagenService = new ImagenRecursoService();
    private boolean suprimiendoFiltros = false;

    @FXML
    public void initialize() {
        boolean puedeOperar = SessionManager.canOperateLoansAndInventory();
        btnNuevoKit.setDisable(!puedeOperar);
        btnNuevoRecurso.setDisable(!puedeOperar);
        btnEditarRecurso.setDisable(true);
        btnGestionarKit.setDisable(true);
        btnCambiarEstado.setDisable(true);
        btnVerFoto.setDisable(true);
        btnVerHistorial.setDisable(true);
        boxKitRapido.setDisable(true);
        configurarIconosAcciones();

        imagenService.renderPreviewEnMarco(boxPreviewImagen, null, 320, 144,
                "Seleccione un recurso para ver su fotografía", false);
        boxPreviewImagen.setOnMouseClicked(ev -> {
            if (!btnVerFoto.isDisabled()) {
                handleVerFoto();
            }
        });

        UiUtil.configurePositiveIntSpinner(spnKitRapidoCant, 1, 100, 1, false);
        UiUtil.applyMaxLength(txtKitRapidoNombre, 120);

        cargarFiltros();
        configurarTablas();
        configurarListeners();
        handleBuscar();
    }

    private void configurarIconosAcciones() {
        btnLimpiar.setGraphic(UiUtil.createButtonIcon(
                "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z",
                0.56, "btn-icon"));
        btnLimpiar.setGraphicTextGap(6);

        btnNuevoKit.setGraphic(UiUtil.createButtonIcon(
                "M11.99 18.54l-7.37-5.73L3 14.07l9 7 9-7-1.63-1.27-7.38 5.74zM12 16l7.36-5.73L21 9l-9-7-9 7 1.63 1.27L12 16z",
                0.58, "btn-icon"));
        btnNuevoKit.setGraphicTextGap(7);
        btnNuevoKit.setTooltip(new javafx.scene.control.Tooltip("Registrar un kit o paquete con múltiples componentes"));

        btnNuevoRecurso.setGraphic(UiUtil.createButtonIcon(
                "M15 9H9v6h6V9zm-2 4h-2v-2h2v2zm8-2V9h-2V7c0-1.1-.9-2-2-2h-2V3h-2v2h-2V3H9v2H7c-1.1 0-2 .9-2 2v2H3v2h2v2H3v2h2v2c0 1.1.9 2 2 2h2v2h2v-2h2v2h2v-2h2c1.1 0 2-.9 2-2v-2h2v-2h-2v-2h2zm-4 6H7V7h10v10z",
                0.58, "btn-icon"));
        btnNuevoRecurso.setGraphicTextGap(7);
        btnNuevoRecurso.setTooltip(new javafx.scene.control.Tooltip("Registrar un equipo o recurso individual"));

        btnEditarRecurso.setGraphic(UiUtil.createButtonIcon(
                "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
                0.54, "btn-icon"));
        btnEditarRecurso.setGraphicTextGap(5);

        btnCambiarEstado.setGraphic(UiUtil.createButtonIcon(
                "M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10zm-6-4h2V7h4V5h-4V3h-2v6z",
                0.54, "btn-icon"));
        btnCambiarEstado.setGraphicTextGap(5);

        btnVerFoto.setGraphic(UiUtil.createButtonIcon(
                "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z",
                0.54, "btn-icon"));
        btnVerFoto.setGraphicTextGap(5);

        btnVerHistorial.setGraphic(UiUtil.createButtonIcon(
                "M13 3a9 9 0 0 0-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42A8.954 8.954 0 0 0 13 21a9 9 0 0 0 0-18zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z",
                0.54, "btn-icon"));
        btnVerHistorial.setGraphicTextGap(5);

        btnGestionarKit.setGraphic(UiUtil.createButtonIcon(
                "M14 10H2v2h12v-2zm0-4H2v2h12V6zM2 16h8v-2H2v2zm19.5-4.5L23 13l-6.99 7-4.51-4.5L13 14l3.01 3 5.49-5.5z",
                0.54, "btn-icon"));
        btnGestionarKit.setGraphicTextGap(5);
    }

    private void cargarFiltros() {
        cmbEstadoFiltro.setItems(FXCollections.observableArrayList(
                "TODOS", "DISPONIBLE", "PRESTADO", "EN_REPARACION", "DADO_DE_BAJA"));
        cmbEstadoFiltro.setValue("TODOS");
        UiUtil.applyEnumDisplay(cmbEstadoFiltro);

        CategoriaRecurso todasCat = new CategoriaRecurso(0, "Todas las categorías");
        cmbCategoriaFiltro.getItems().setAll(todasCat);
        cmbCategoriaFiltro.setValue(todasCat);
        try {
            List<CategoriaRecurso> cats = catalogoDAO.listarCategorias();
            cmbCategoriaFiltro.getItems().addAll(cats);
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudieron cargar las categorías del catálogo: " + ex.getMessage());
        }
    }

    private void configurarTablas() {
        UiUtil.setEmptyPlaceholder(tblRecursos, "No hay recursos que coincidan con el filtro actual.");
        UiUtil.setEmptyPlaceholder(tblDetalleKit, "Este recurso no tiene componentes registrados (o no es un kit).");

        colInventario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colCategoria.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoriaNombre()));
        colEsKit.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isEsKit() ? "Kit · " + d.getValue().getCantidadComponentesKit() + " pzs" : "Individual"));
        colStock.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCantidadDisponible() + " / " + d.getValue().getCantidadTotal()));
        colEstadoFisico.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoFisico()));
        colEstadoFisico.setCellFactory(UiUtil.createBadgeColumnCell());
        colEstadoOperativo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoOperativo()));
        colEstadoOperativo.setCellFactory(UiUtil.createBadgeColumnCell());
        colVidaUtil.setCellValueFactory(d -> {
            Recurso r = d.getValue();
            String uso = r.getMesesUsoActual() == null ? "—" : r.getMesesUsoActual() + "m";
            String vida = r.getVidaUtilMeses() == null ? "—" : r.getVidaUtilMeses() + "m";
            return new SimpleStringProperty(uso + " / " + vida);
        });

        colDetKitNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreComponente()));
        colDetKitCant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidadIncluida()));
        colDetKitObs.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservaciones() == null ? "—" : d.getValue().getObservaciones()));

        tblRecursos.setRowFactory(tv -> {
            TableRow<Recurso> row = new TableRow<>();
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && !row.isEmpty() && SessionManager.canOperateLoansAndInventory()) {
                    handleEditar();
                }
            });
            return row;
        });
    }

    private void configurarListeners() {
        txtBuscar.textProperty().addListener((o, ov, nv) -> {
            if (!suprimiendoFiltros) handleBuscar();
        });
        cmbCategoriaFiltro.valueProperty().addListener((o, ov, nv) -> {
            if (!suprimiendoFiltros) handleBuscar();
        });
        cmbEstadoFiltro.valueProperty().addListener((o, ov, nv) -> {
            if (!suprimiendoFiltros) handleBuscar();
        });

        tblRecursos.getSelectionModel().selectedItemProperty().addListener((o, ov, sel) -> actualizarPanelLateral(sel));
    }

    private void actualizarPanelLateral(Recurso sel) {
        if (sel == null) {
            lblDetalleCodigo.setText("Sin selección");
            lblDetalleCodigo.getStyleClass().setAll("badge", "badge-neutral");
            lblDetalleNombre.setText("Seleccione un recurso de la tabla");
            lblDetalleMeta.setText("Podrá editarlo, consultar su vida útil o agregar componentes si es un kit.");
            lblDetalleObs.setText("");
            tblDetalleKit.getItems().clear();
            btnEditarRecurso.setDisable(true);
            btnGestionarKit.setDisable(true);
            btnCambiarEstado.setDisable(true);
            btnVerFoto.setDisable(true);
            btnVerHistorial.setDisable(true);
            boxKitRapido.setDisable(true);
            boxPreviewImagen.getStyleClass().remove("image-preview-clickable");
            imagenService.renderPreviewEnMarco(boxPreviewImagen, null, 320, 144,
                    "Seleccione un recurso para ver su fotografía", false);
            return;
        }

        boolean puedeEditar = SessionManager.canOperateLoansAndInventory()
                && SessionManager.canManageCustodio(sel.getIdCustodio());
        boolean puedeGestionarKit = puedeEditar && sel.isEsKit() && sel.isActivo();
        btnEditarRecurso.setDisable(!puedeEditar || !sel.isActivo());
        btnGestionarKit.setDisable(!puedeGestionarKit);
        btnCambiarEstado.setDisable(!puedeEditar);
        btnVerHistorial.setDisable(false);
        boxKitRapido.setDisable(!puedeGestionarKit);

        Optional<Image> optImg = imagenService.cargarImagen(sel.getImagenRuta(), 330, 144);
        imagenService.renderPreviewEnMarco(
                boxPreviewImagen,
                optImg.orElse(null),
                320,
                144,
                "Sin fotografía registrada · Edite el recurso para agregarla",
                optImg.isPresent()
        );
        if (optImg.isPresent()) {
            if (!boxPreviewImagen.getStyleClass().contains("image-preview-clickable")) {
                boxPreviewImagen.getStyleClass().add("image-preview-clickable");
            }
        } else {
            boxPreviewImagen.getStyleClass().remove("image-preview-clickable");
        }
        btnVerFoto.setDisable(optImg.isEmpty());

        lblDetalleCodigo.setText(sel.getNumeroInventario());
        lblDetalleCodigo.getStyleClass().setAll("badge", sel.isEsKit() ? "badge-warning" : "badge-info");
        lblDetalleNombre.setText(sel.getNombre() + (sel.isEsKit() ? " (Kit de Herramientas)" : ""));
        lblDetalleMeta.setText("Custodio: " + sel.getCustodioNombre()
                + "\nUbicación: " + (sel.getUbicacion() == null ? "Sin especificar" : sel.getUbicacion())
                + "\nStock: " + sel.getCantidadDisponible() + " disponible(s) de " + sel.getCantidadTotal()
                + " · Estado: " + UiUtil.formatEnum(sel.getEstadoOperativo()));
        lblDetalleObs.setText(sel.getObservacionesFisicas() == null || sel.getObservacionesFisicas().isBlank()
                ? ""
                : "Obs. física: " + sel.getObservacionesFisicas());

        recargarKitLateral(sel.getIdRecurso());
    }

    private void recargarKitLateral(int idRecurso) {
        try {
            tblDetalleKit.setItems(FXCollections.observableArrayList(recursoDAO.listarComponentesKit(idRecurso)));
        } catch (SQLException ex) {
            tblDetalleKit.getItems().clear();
        }
    }

    public void abrirFormularioNuevoRecurso() {
        abrirFormularioNuevoRecurso(false);
    }

    public void abrirFormularioNuevoRecurso(boolean iniciarComoKit) {
        if (SessionManager.canOperateLoansAndInventory()) {
            mostrarDialogoRecurso(null, iniciarComoKit);
        }
    }

    @FXML
    private void handleLimpiarFiltros() {
        suprimiendoFiltros = true;
        try {
            txtBuscar.clear();
            if (!cmbCategoriaFiltro.getItems().isEmpty()) {
                cmbCategoriaFiltro.setValue(cmbCategoriaFiltro.getItems().get(0));
            }
            cmbEstadoFiltro.setValue("TODOS");
        } finally {
            suprimiendoFiltros = false;
        }
        handleBuscar();
    }

    @FXML
    private void handleBuscar() {
        try {
            Integer catId = cmbCategoriaFiltro.getValue() != null ? cmbCategoriaFiltro.getValue().getIdCategoria() : 0;
            List<Recurso> lista = recursoDAO.listar(
                    ValidationUtil.safeTrim(txtBuscar.getText()),
                    catId,
                    0,
                    cmbEstadoFiltro.getValue(),
                    false
            );
            Recurso previo = tblRecursos.getSelectionModel().getSelectedItem();
            tblRecursos.setItems(FXCollections.observableArrayList(lista));
            lblResumenInventario.setText(lista.size() + " recurso(s)");
            if (previo != null) {
                lista.stream().filter(r -> r.getIdRecurso() == previo.getIdRecurso()).findFirst()
                        .ifPresentOrElse(r -> tblRecursos.getSelectionModel().select(r),
                                () -> actualizarPanelLateral(null));
            } else if (!lista.isEmpty()) {
                tblRecursos.getSelectionModel().selectFirst();
            } else {
                actualizarPanelLateral(null);
            }
        } catch (SQLException ex) {
            AlertUtil.error("Error de consulta", "No se pudo consultar el inventario: " + ex.getMessage());
        }
    }

    @FXML
    private void handleAgregarComponenteRapido() {
        Recurso sel = tblRecursos.getSelectionModel().getSelectedItem();
        if (sel == null || !sel.isActivo() || !sel.isEsKit()) {
            AlertUtil.warning("Acción no disponible", "Seleccione un kit activo para agregar componentes.");
            return;
        }
        String nombre = ValidationUtil.safeTrim(txtKitRapidoNombre.getText());
        if (nombre.isEmpty() || nombre.replaceAll("[^\\p{L}0-9]", "").length() < 2) {
            AlertUtil.warning("Componente inválido",
                    "Escriba un nombre válido para el componente o accesorio (mínimo 2 letras o números).");
            return;
        }
        boolean yaExiste = tblDetalleKit.getItems().stream()
                .anyMatch(k -> k.getNombreComponente() != null && k.getNombreComponente().equalsIgnoreCase(nombre));
        if (yaExiste) {
            AlertUtil.warning("Componente duplicado",
                    "El componente \"" + nombre + "\" ya figura en este kit. Use 'Gestionar' para editarlo si es necesario.");
            return;
        }
        try {
            recursoDAO.agregarComponenteKit(
                    sel.getIdRecurso(),
                    nombre,
                    spnKitRapidoCant.getValue(),
                    "",
                    SessionManager.getCurrentCustodio().getIdCustodio()
            );
            txtKitRapidoNombre.clear();
            spnKitRapidoCant.getValueFactory().setValue(1);
            handleBuscar();
            UiUtil.showToast("Componente '" + nombre + "' agregado al kit.", UiUtil.ToastType.SUCCESS);
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void handleQuitarComponenteRapido() {
        KitComponente kc = tblDetalleKit.getSelectionModel().getSelectedItem();
        if (kc == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un componente de la lista lateral para quitarlo.");
            return;
        }
        if (!AlertUtil.confirm("Quitar componente",
                "¿Confirma quitar \"" + kc.getNombreComponente() + "\" de este kit?")) {
            return;
        }
        try {
            recursoDAO.eliminarComponenteKit(kc.getIdComponente(), SessionManager.getCurrentCustodio().getIdCustodio());
            handleBuscar();
            UiUtil.showToast("Componente quitado del kit.", UiUtil.ToastType.INFO);
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void handleNuevo() {
        mostrarDialogoRecurso(null, false);
    }

    @FXML
    private void handleNuevoKit() {
        mostrarDialogoRecurso(null, true);
    }

    @FXML
    private void handleVerFoto() {
        Recurso sel = tblRecursos.getSelectionModel().getSelectedItem();
        if (sel != null && sel.getImagenRuta() != null && !sel.getImagenRuta().isBlank()) {
            imagenService.mostrarVisorElegante(sel);
        }
    }

    @FXML
    private void handleEditar() {
        Recurso sel = tblRecursos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un recurso de la tabla.");
            return;
        }
        if (!SessionManager.canManageCustodio(sel.getIdCustodio())) {
            AlertUtil.warning("Custodia descentralizada",
                    "Este recurso está bajo custodia de " + sel.getCustodioNombre() + ". Solo su custodio o Jefatura pueden editarlo.");
            return;
        }
        mostrarDialogoRecurso(sel, sel.isEsKit());
    }

    private void mostrarDialogoRecurso(Recurso existente, boolean iniciarComoKit) {
        boolean esEdicion = existente != null;
        List<CategoriaRecurso> categorias;
        List<KitComponente> componentesIniciales = new ArrayList<>();
        List<Recurso> todosRecursos;
        try {
            categorias = catalogoDAO.listarCategorias();
            if (esEdicion) {
                componentesIniciales = recursoDAO.listarComponentesKit(existente.getIdRecurso());
                todosRecursos = List.of();
            } else {
                todosRecursos = recursoDAO.listar("", 0, 0, "TODOS", false);
            }
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudieron cargar los catálogos: " + ex.getMessage());
            return;
        }
        final List<Recurso> catalogoParaCodigo = todosRecursos;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(esEdicion ? "Editar Recurso" : "Nuevo Recurso o Kit");
        ButtonType btnGuardar = new ButtonType(esEdicion ? "Guardar Cambios" : "Registrar en Inventario", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        // Selector visual ágil: Individual vs Kit de Herramientas
        ToggleGroup tgModalidad = new ToggleGroup();
        ToggleButton tglIndividual = new ToggleButton("Recurso Individual / Lote");
        ToggleButton tglKit = new ToggleButton("Kit de Herramientas / Accesorios");
        tglIndividual.setToggleGroup(tgModalidad);
        tglKit.setToggleGroup(tgModalidad);
        tglIndividual.getStyleClass().add("toggle-pill");
        tglKit.getStyleClass().add("toggle-pill");
        tgModalidad.selectedToggleProperty().addListener((o, ov, nv) -> {
            if (nv == null && ov != null) {
                ov.setSelected(true);
            }
        });

        TextField txtInv = new TextField();
        txtInv.setEditable(false);
        txtInv.setFocusTraversable(false);
        txtInv.getStyleClass().add("text-field-readonly");
        txtInv.setTooltip(new Tooltip(esEdicion
                ? "El número de inventario es un código fijo y no se puede editar."
                : "Código generado automáticamente según modalidad y categoría."));

        SVGPath lockIcon = UiUtil.createSvgIcon(
                "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z",
                0.56, "readonly-code-icon");
        Label lblLock = new Label(esEdicion ? "Fijo" : "Automático");
        lblLock.getStyleClass().add("readonly-code-label");
        HBox pillCodigo = new HBox(5, lockIcon, lblLock);
        pillCodigo.setAlignment(Pos.CENTER_LEFT);
        pillCodigo.getStyleClass().add("readonly-code-pill");

        HBox invBox = new HBox(8, txtInv, pillCodigo);
        invBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(txtInv, Priority.ALWAYS);

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej. Kit de Redes #3 o Switch Cisco 2960");
        UiUtil.applyMaxLength(txtNombre, 120);
        ComboBox<CategoriaRecurso> cmbCat = new ComboBox<>(FXCollections.observableArrayList(categorias));
        cmbCat.setMaxWidth(Double.MAX_VALUE);

        Spinner<Integer> spnTotal = new Spinner<>();
        UiUtil.configurePositiveIntSpinner(spnTotal, 1, 500, 1, true);
        spnTotal.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cmbFisico = new ComboBox<>(FXCollections.observableArrayList("OPTIMO", "BUENO", "DESGASTE", "DANADO"));
        cmbFisico.setMaxWidth(Double.MAX_VALUE);
        UiUtil.applyEnumDisplay(cmbFisico);
        TextField txtUbicacion = new TextField();
        txtUbicacion.setPromptText("Ej. Estante A-01 Lab Redes");
        UiUtil.applyMaxLength(txtUbicacion, 120);
        DatePicker dpAdquisicion = new DatePicker();
        dpAdquisicion.setMaxWidth(Double.MAX_VALUE);
        UiUtil.configureDatePicker(dpAdquisicion);
        Button btnLimpiarFecha = new Button("Limpiar");
        UiUtil.styleInlineButton(btnLimpiarFecha, "btn-ghost");
        btnLimpiarFecha.setFocusTraversable(false);
        btnLimpiarFecha.setOnAction(e -> dpAdquisicion.setValue(null));
        HBox.setHgrow(dpAdquisicion, Priority.ALWAYS);
        HBox boxFechaAdq = new HBox(6, dpAdquisicion, btnLimpiarFecha);
        boxFechaAdq.setAlignment(Pos.CENTER_LEFT);
        TextField txtVidaUtil = new TextField();
        txtVidaUtil.setPromptText("Ej. 48 (meses)");
        UiUtil.applyDigitsLimit(txtVidaUtil, 3);
        TextField txtDesc = new TextField();
        txtDesc.setPromptText("Breve descripción técnica");
        UiUtil.applyMaxLength(txtDesc, 500);
        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Estado físico actual, marcas previas o accesorios incluidos...");
        txtObs.setPrefRowCount(2);
        UiUtil.applyMaxLength(txtObs, 500);

        Runnable actualizarCodigoAuto = () -> {
            if (!esEdicion) {
                txtInv.setText(sugerirNumeroInventario(cmbCat.getValue(), tglKit.isSelected(), catalogoParaCodigo));
            }
        };
        cmbCat.valueProperty().addListener((o, ov, nv) -> actualizarCodigoAuto.run());

        // Sección 2 integrada: Contenido del Kit
        ObservableList<KitComponente> componentesDraft = FXCollections.observableArrayList(componentesIniciales);
        List<Integer> idsEliminados = new ArrayList<>();

        TableView<KitComponente> tblKitDraft = new TableView<>(componentesDraft);
        tblKitDraft.setPrefHeight(145);
        UiUtil.setEmptyPlaceholder(tblKitDraft, "Agregue los componentes del kit o use una plantilla rápida.");

        TableColumn<KitComponente, String> cNom = new TableColumn<>("Componente / Herramienta");
        cNom.setPrefWidth(270);
        cNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreComponente()));
        TableColumn<KitComponente, Integer> cCant = new TableColumn<>("Cant.");
        cCant.setPrefWidth(65);
        cCant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidadIncluida()));
        TableColumn<KitComponente, String> cObs = new TableColumn<>("Observaciones");
        cObs.setPrefWidth(220);
        cObs.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservaciones() == null ? "—" : d.getValue().getObservaciones()));
        tblKitDraft.getColumns().setAll(List.of(cNom, cCant, cObs));

        Label lblErr = UiUtil.createInlineErrorLabel();

        TextField txtCompNombre = new TextField();
        txtCompNombre.setPromptText("Ej. Ponchadora RJ45, Tester UTP, Sensor DHT22...");
        UiUtil.applyMaxLength(txtCompNombre, 120);
        HBox.setHgrow(txtCompNombre, Priority.ALWAYS);
        Spinner<Integer> spnCompCant = new Spinner<>();
        UiUtil.configurePositiveIntSpinner(spnCompCant, 1, 100, 1, false);
        spnCompCant.setPrefWidth(72);
        TextField txtCompObs = new TextField();
        txtCompObs.setPromptText("Nota opcional");
        UiUtil.applyMaxLength(txtCompObs, 255);
        txtCompObs.setPrefWidth(150);

        UiUtil.installAutoClearError(txtCompNombre);
        Runnable agregarDraft = () -> {
            UiUtil.clearFieldErrors(txtCompNombre);
            String nombreComp = ValidationUtil.safeTrim(txtCompNombre.getText());
            if (nombreComp.isEmpty() || nombreComp.replaceAll("[^\\p{L}0-9]", "").length() < 2) {
                UiUtil.markFieldError(txtCompNombre, true);
                UiUtil.showInlineError(lblErr, "Ingrese un nombre válido para el componente (mínimo 2 letras o números).");
                UiUtil.resizeDialogToScene(dialog);
                return;
            }
            boolean yaExiste = componentesDraft.stream()
                    .anyMatch(k -> k.getNombreComponente().equalsIgnoreCase(nombreComp));
            if (yaExiste) {
                UiUtil.markFieldError(txtCompNombre, true);
                UiUtil.showInlineError(lblErr, "El componente \"" + nombreComp + "\" ya está en la lista del kit.");
                UiUtil.resizeDialogToScene(dialog);
                return;
            }
            UiUtil.hideInlineError(lblErr);
            KitComponente kc = new KitComponente();
            kc.setNombreComponente(nombreComp);
            kc.setCantidadIncluida(spnCompCant.getValue());
            kc.setObservaciones(ValidationUtil.safeTrim(txtCompObs.getText()));
            componentesDraft.add(kc);
            txtCompNombre.clear();
            txtCompObs.clear();
            spnCompCant.getValueFactory().setValue(1);
            txtCompNombre.requestFocus();
        };
        txtCompNombre.setOnAction(e -> agregarDraft.run());
        txtCompObs.setOnAction(e -> agregarDraft.run());

        Button btnAddComp = new Button("+ Agregar");
        UiUtil.styleInlineButton(btnAddComp, "btn-secondary");
        btnAddComp.setOnAction(e -> agregarDraft.run());

        Button btnDelComp = new Button("Quitar seleccionado");
        UiUtil.styleInlineButton(btnDelComp, "btn-ghost");
        btnDelComp.setOnAction(e -> {
            KitComponente selComp = tblKitDraft.getSelectionModel().getSelectedItem();
            if (selComp == null) {
                UiUtil.showInlineError(lblErr, "Seleccione un componente de la lista del kit para quitarlo.");
                return;
            }
            UiUtil.hideInlineError(lblErr);
            if (selComp.getIdComponente() > 0) {
                idsEliminados.add(selComp.getIdComponente());
            }
            componentesDraft.remove(selComp);
        });

        Button chipRedes = new Button("Plantilla Kit Redes");
        chipRedes.getStyleClass().add("chip-button");
        chipRedes.setOnAction(e -> cargarPlantillaKit(componentesDraft,
                List.of(new String[]{"Ponchadora RJ45/RJ11", "1", "Operativa"},
                        new String[]{"Tester de cableado UTP", "1", "Con batería 9V"},
                        new String[]{"Pelacables rotativo", "1", "Cuchilla buena"},
                        new String[]{"Destornilladores de precisión", "6", "Estuche completo"})));

        Button chipIot = new Button("Plantilla Kit IoT");
        chipIot.getStyleClass().add("chip-button");
        chipIot.setOnAction(e -> cargarPlantillaKit(componentesDraft,
                List.of(new String[]{"Placa ESP32 DevKit", "2", "Con cable USB"},
                        new String[]{"Sensor ultrasónico / DHT22", "2", "Pines verificados"},
                        new String[]{"Protoboard 830 pts + Jumpers", "1", "Juego completo"})));

        Button chipTv = new Button("Plantilla TV + Rack");
        chipTv.getStyleClass().add("chip-button");
        chipTv.setOnAction(e -> cargarPlantillaKit(componentesDraft,
                List.of(new String[]{"Televisor / Pantalla", "1", "Sin píxeles muertos"},
                        new String[]{"Rack metálico móvil", "1", "Ruedas con freno"},
                        new String[]{"Control remoto + HDMI + Regleta", "1", "Accesorios completos"})));

        HBox plantillasBar = new HBox(8, new Label("Plantillas rápidas:"), chipRedes, chipIot, chipTv);
        plantillasBar.setAlignment(Pos.CENTER_LEFT);

        VBox cardKit = UiUtil.createSectionCard("2", "Contenido del Kit (accesorios / herramientas incluidas)",
                plantillasBar,
                new HBox(8, txtCompNombre, spnCompCant, txtCompObs, btnAddComp),
                tblKitDraft,
                new HBox(8, btnDelComp)
        );

        cardKit.managedProperty().bind(cardKit.visibleProperty());
        cardKit.setVisible(false);

        tglKit.selectedProperty().addListener((o, ov, isKit) -> {
            cardKit.setVisible(isKit);
            actualizarCodigoAuto.run();
            UiUtil.resizeDialogToScene(dialog);
        });

        if (esEdicion) {
            if (existente.isEsKit()) tglKit.setSelected(true);
            else tglIndividual.setSelected(true);

            txtInv.setText(existente.getNumeroInventario());
            txtNombre.setText(existente.getNombre());
            txtDesc.setText(existente.getDescripcion() == null ? "" : existente.getDescripcion());
            categorias.stream().filter(c -> c.getIdCategoria() == existente.getIdCategoria()).findFirst().ifPresent(cmbCat::setValue);
            spnTotal.getValueFactory().setValue(existente.getCantidadTotal());
            cmbFisico.setValue(existente.getEstadoFisico() == null ? "OPTIMO" : existente.getEstadoFisico());
            txtUbicacion.setText(existente.getUbicacion() == null ? "" : existente.getUbicacion());
            dpAdquisicion.setValue(existente.getFechaAdquisicion());
            txtVidaUtil.setText(existente.getVidaUtilMeses() == null ? "" : String.valueOf(existente.getVidaUtilMeses()));
            txtObs.setText(existente.getObservacionesFisicas() == null ? "" : existente.getObservacionesFisicas());
        } else {
            if (!categorias.isEmpty()) {
                CategoriaRecurso preCat = iniciarComoKit
                        ? categorias.stream().filter(c -> c.getNombre().toLowerCase().contains("kit")).findFirst().orElse(categorias.get(0))
                        : categorias.get(0);
                cmbCat.setValue(preCat);
            }
            if (iniciarComoKit) tglKit.setSelected(true);
            else tglIndividual.setSelected(true);
            cmbFisico.setValue("OPTIMO");
            actualizarCodigoAuto.run();
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col1.setHgrow(Priority.ALWAYS);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        col2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, col2);

        grid.add(UiUtil.createField("Número de Inventario *", invBox), 0, 0);
        grid.add(UiUtil.createField("Nombre del Recurso / Kit *", txtNombre), 1, 0);
        grid.add(UiUtil.createField("Categoría *", cmbCat), 0, 1);
        grid.add(UiUtil.createField("Ubicación Física", txtUbicacion), 1, 1);
        grid.add(UiUtil.createField("Cantidad Total *", spnTotal), 0, 2);
        grid.add(UiUtil.createField("Estado Físico", cmbFisico), 1, 2);
        grid.add(UiUtil.createField("Fecha de Adquisición", boxFechaAdq), 0, 3);
        grid.add(UiUtil.createField("Vida Útil estimada (meses)", txtVidaUtil), 1, 3);
        grid.add(UiUtil.createField("Descripción breve", txtDesc), 0, 4, 2, 1);
        grid.add(UiUtil.createField("Observaciones físicas previas", txtObs), 0, 5, 2, 1);

        final File[] archivoNuevoSeleccionado = {null};
        final String[] rutaImagenActual = {esEdicion ? existente.getImagenRuta() : null};

        StackPane previewForm = new StackPane();
        previewForm.getStyleClass().add("image-preview-frame");
        previewForm.setMaxWidth(104);

        Label lblArchivoFoto = new Label();
        lblArchivoFoto.getStyleClass().add("form-hint");
        lblArchivoFoto.setWrapText(true);

        Button btnElegirFoto = new Button("Seleccionar imagen...");
        UiUtil.styleInlineButton(btnElegirFoto, "btn-secondary");
        Button btnQuitarFoto = new Button("Quitar");
        UiUtil.styleInlineButton(btnQuitarFoto, "btn-ghost");

        Runnable refrescarPreviewForm = () -> {
            Optional<Image> optFoto = archivoNuevoSeleccionado[0] != null
                    ? imagenService.cargarImagenArchivo(archivoNuevoSeleccionado[0], 104, 72)
                    : imagenService.cargarImagen(rutaImagenActual[0], 104, 72);
            imagenService.renderPreviewEnMarco(previewForm, optFoto.orElse(null), 104, 72, "", false);
            if (archivoNuevoSeleccionado[0] != null) {
                lblArchivoFoto.setText("Nueva foto: " + archivoNuevoSeleccionado[0].getName()
                        + " (se guardará al confirmar)");
                btnQuitarFoto.setDisable(false);
            } else if (rutaImagenActual[0] != null && !rutaImagenActual[0].isBlank()) {
                lblArchivoFoto.setText("Foto actual: " + rutaImagenActual[0]);
                btnQuitarFoto.setDisable(false);
            } else {
                lblArchivoFoto.setText("PNG, JPG, GIF o BMP (máx. 10 MB) · Opcional (copia local en imagenes_recursos/)");
                btnQuitarFoto.setDisable(true);
            }
        };

        btnElegirFoto.setOnAction(e -> {
            File f = imagenService.seleccionarImagenArchivo(dialog.getDialogPane().getScene().getWindow());
            if (f != null) {
                try {
                    imagenService.validarArchivoImagen(f);
                    Optional<Image> test = imagenService.cargarImagenArchivo(f, 104, 72);
                    if (test.isPresent()) {
                        archivoNuevoSeleccionado[0] = f;
                        refrescarPreviewForm.run();
                    } else {
                        AlertUtil.warning("Archivo no válido", "No se pudo leer la imagen seleccionada.");
                    }
                } catch (IOException ex) {
                    AlertUtil.warning("Archivo no válido", ex.getMessage());
                }
            }
        });

        btnQuitarFoto.setOnAction(e -> {
            archivoNuevoSeleccionado[0] = null;
            rutaImagenActual[0] = null;
            refrescarPreviewForm.run();
        });

        refrescarPreviewForm.run();

        HBox botonesFoto = new HBox(8, btnElegirFoto, btnQuitarFoto);
        botonesFoto.setAlignment(Pos.CENTER_LEFT);
        VBox infoFoto = new VBox(6, botonesFoto, lblArchivoFoto);
        infoFoto.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoFoto, Priority.ALWAYS);

        HBox boxFotoPicker = new HBox(12, previewForm, infoFoto);
        boxFotoPicker.setAlignment(Pos.CENTER_LEFT);
        grid.add(UiUtil.createField("Fotografía del recurso (opcional)", boxFotoPicker), 0, 6, 2, 1);

        VBox cardDatos = UiUtil.createSectionCard("1", "Ficha Técnica del Recurso",
                new HBox(10, tglIndividual, tglKit),
                grid
        );

        VBox body = new VBox(12, cardDatos, cardKit, lblErr);
        body.setPadding(new Insets(14));

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(720);
        scroll.setPrefViewportHeight(540);
        dialog.getDialogPane().setContent(scroll);

        UiUtil.styleDialog(dialog,
                esEdicion ? "Editar Recurso / Kit" : "Registrar Nuevo Recurso o Kit",
                "Complete los datos generales y, si es un kit, agregue sus componentes en un solo paso",
                btnGuardar);

        UiUtil.installAutoClearError(txtNombre, cmbCat, spnTotal, dpAdquisicion, txtVidaUtil);
        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            UiUtil.clearFieldErrors(txtNombre, cmbCat, spnTotal, dpAdquisicion, txtVidaUtil);
            List<String> errs = new ArrayList<>();

            if (ValidationUtil.isBlank(txtInv.getText())) {
                errs.add("El número de inventario autogenerado no puede estar vacío.");
            }
            String nombreRec = ValidationUtil.safeTrim(txtNombre.getText());
            if (nombreRec.isEmpty() || nombreRec.replaceAll("[^\\p{L}0-9]", "").length() < 2) {
                UiUtil.markFieldError(txtNombre, true);
                errs.add("Ingrese un nombre válido para el recurso o kit (mínimo 2 letras o números).");
            }
            if (cmbCat.getValue() == null) {
                UiUtil.markFieldError(cmbCat, true);
                errs.add("Seleccione la categoría del recurso.");
            }
            String errCant = UiUtil.validateSpinnerRange(spnTotal, "La cantidad total", 1, 500);
            if (errCant != null) {
                UiUtil.markFieldError(spnTotal, true);
                errs.add(errCant);
            } else if (esEdicion
                    && ("DISPONIBLE".equals(existente.getEstadoOperativo())
                    || "PRESTADO".equals(existente.getEstadoOperativo()))) {
                int prestadas = Math.max(0, existente.getCantidadTotal() - existente.getCantidadDisponible());
                if (spnTotal.getValue() < prestadas) {
                    UiUtil.markFieldError(spnTotal, true);
                    errs.add("La cantidad total no puede ser menor que las unidades actualmente prestadas (" + prestadas + ").");
                }
            }
            if (cmbFisico.getValue() == null) {
                UiUtil.markFieldError(cmbFisico, true);
                errs.add("Seleccione el estado físico del recurso.");
            }
            if (dpAdquisicion.getValue() != null && dpAdquisicion.getValue().isAfter(LocalDate.now())
                    && (!esEdicion || !dpAdquisicion.getValue().equals(existente.getFechaAdquisicion()))) {
                UiUtil.markFieldError(dpAdquisicion, true);
                errs.add("La fecha de adquisición no puede ser posterior a la fecha actual.");
            }
            try {
                Integer vida = ValidationUtil.parseOptionalPositiveInt(txtVidaUtil.getText());
                if (vida != null && vida > 360) {
                    UiUtil.markFieldError(txtVidaUtil, true);
                    errs.add("La vida útil no debe superar los 360 meses (30 años).");
                }
            } catch (IllegalArgumentException ex) {
                UiUtil.markFieldError(txtVidaUtil, true);
                errs.add("La vida útil debe ser un número entero positivo de meses (entre 1 y 360).");
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnGuardar) {
            String nuevaRutaGuardada = null;
            try {
                Recurso r = new Recurso();
                if (esEdicion) {
                    r.setIdRecurso(existente.getIdRecurso());
                    r.setNumeroInventario(existente.getNumeroInventario());
                    r.setIdCustodio(existente.getIdCustodio());
                } else {
                    r.setNumeroInventario(txtInv.getText().trim());
                    r.setIdCustodio(SessionManager.getCurrentCustodio().getIdCustodio());
                }
                r.setNombre(txtNombre.getText().trim());
                r.setDescripcion(ValidationUtil.safeTrim(txtDesc.getText()));
                r.setIdCategoria(cmbCat.getValue().getIdCategoria());
                r.setEsKit(tglKit.isSelected());
                r.setCantidadTotal(spnTotal.getValue());
                r.setEstadoFisico(cmbFisico.getValue() == null ? "OPTIMO" : cmbFisico.getValue());
                r.setUbicacion(ValidationUtil.safeTrim(txtUbicacion.getText()));
                r.setFechaAdquisicion(dpAdquisicion.getValue());
                r.setVidaUtilMeses(ValidationUtil.parseOptionalPositiveInt(txtVidaUtil.getText()));
                r.setObservacionesFisicas(ValidationUtil.safeTrim(txtObs.getText()));

                if (archivoNuevoSeleccionado[0] != null) {
                    try {
                        nuevaRutaGuardada = imagenService.guardarCopiaLocal(
                                archivoNuevoSeleccionado[0], r.getNumeroInventario());
                        rutaImagenActual[0] = nuevaRutaGuardada;
                    } catch (IOException ioEx) {
                        AlertUtil.error("Error al guardar imagen", ioEx.getMessage());
                        return;
                    }
                }
                r.setImagenRuta(rutaImagenActual[0]);

                int ejecutor = SessionManager.getCurrentCustodio().getIdCustodio();
                int idRecursoGuardado;
                if (esEdicion) {
                    recursoDAO.actualizar(r, ejecutor);
                    idRecursoGuardado = r.getIdRecurso();
                } else {
                    idRecursoGuardado = recursoDAO.crear(r, ejecutor);
                }

                for (int idDel : idsEliminados) {
                    recursoDAO.eliminarComponenteKit(idDel, ejecutor);
                }
                if (tglKit.isSelected()) {
                    for (KitComponente kc : componentesDraft) {
                        if (kc.getIdComponente() == 0) {
                            recursoDAO.agregarComponenteKit(
                                    idRecursoGuardado,
                                    kc.getNombreComponente(),
                                    kc.getCantidadIncluida(),
                                    kc.getObservaciones(),
                                    ejecutor
                            );
                        }
                    }
                }

                handleBuscar();
                if (esEdicion) {
                    AlertUtil.success("Recurso Actualizado",
                            "¡Recurso actualizado exitosamente!",
                            r.getNumeroInventario() + " — " + r.getNombre() + "\nLos cambios se guardaron en el inventario.");
                } else {
                    AlertUtil.success("Recurso Registrado",
                            "¡Recurso registrado exitosamente!",
                            r.getNumeroInventario() + " — " + r.getNombre() + "\nYa está registrado en el catálogo del laboratorio.");
                }
            } catch (SQLException ex) {
                imagenService.eliminarArchivoSilencioso(nuevaRutaGuardada);
                handleBuscar();
                AlertUtil.error("Error al guardar recurso", ex.getMessage());
            }
        }
    }

    private void cargarPlantillaKit(ObservableList<KitComponente> target, List<String[]> items) {
        for (String[] row : items) {
            boolean ya = target.stream().anyMatch(k -> k.getNombreComponente().equalsIgnoreCase(row[0]));
            if (!ya) {
                KitComponente kc = new KitComponente();
                kc.setNombreComponente(row[0]);
                kc.setCantidadIncluida(Integer.parseInt(row[1]));
                kc.setObservaciones(row[2]);
                target.add(kc);
            }
        }
    }

    private String sugerirNumeroInventario(CategoriaRecurso cat, boolean esKit, List<Recurso> catalogo) {
        String prefix = "REC";
        if (esKit) {
            prefix = "KIT";
        } else if (cat != null && cat.getNombre() != null) {
            String n = cat.getNombre().toUpperCase();
            if (n.contains("RED")) prefix = "RED";
            else if (n.contains("KIT")) prefix = "KIT";
            else if (n.contains("IOT")) prefix = "IOT";
            else if (n.contains("PANTALLA") || n.contains("AUDIO")) prefix = "TV";
            else if (n.contains("MOBILIARIO") || n.contains("OFICINA")) prefix = "MOB";
            else if (n.contains("SERVIDOR") || n.contains("COMPUTADORA")) prefix = "CMP";
        }
        String base = "UNAH-CH-" + prefix + "-";
        int max = 0;
        List<Recurso> fuente = (catalogo != null && !catalogo.isEmpty()) ? catalogo : tblRecursos.getItems();
        for (Recurso r : fuente) {
            String inv = r.getNumeroInventario();
            if (inv != null && inv.startsWith(base)) {
                try {
                    int n = Integer.parseInt(inv.substring(base.length()));
                    if (n > max) max = n;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return base + String.format("%03d", max + 1);
    }

    @FXML
    private void handleGestionarKit() {
        Recurso sel = tblRecursos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un kit para gestionar sus componentes.");
            return;
        }
        if (!sel.isActivo() || !sel.isEsKit()) {
            AlertUtil.warning("Acción no disponible", "Solo los kits activos admiten edición de componentes.");
            return;
        }
        if (!SessionManager.canManageCustodio(sel.getIdCustodio())) {
            AlertUtil.warning("Custodia descentralizada",
                    "Solo el custodio responsable (" + sel.getCustodioNombre() + ") o Jefatura puede editar los componentes.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Componentes del Kit");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        TableView<KitComponente> tblKit = new TableView<>();
        tblKit.setPrefHeight(240);
        tblKit.setPrefWidth(580);
        UiUtil.setEmptyPlaceholder(tblKit, "Sin componentes registrados en este kit.");

        TableColumn<KitComponente, String> colComp = new TableColumn<>("Componente / Accesorio");
        colComp.setPrefWidth(250);
        colComp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreComponente()));
        TableColumn<KitComponente, Integer> colCant = new TableColumn<>("Cant.");
        colCant.setPrefWidth(65);
        colCant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidadIncluida()));
        TableColumn<KitComponente, String> colObs = new TableColumn<>("Observaciones");
        colObs.setPrefWidth(250);
        colObs.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservaciones() == null ? "—" : d.getValue().getObservaciones()));
        tblKit.getColumns().setAll(List.of(colComp, colCant, colObs));

        Runnable recargar = () -> {
            try {
                tblKit.setItems(FXCollections.observableArrayList(recursoDAO.listarComponentesKit(sel.getIdRecurso())));
            } catch (SQLException ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        };
        recargar.run();

        TextField txtComp = new TextField();
        txtComp.setPromptText("Nombre del componente o accesorio");
        UiUtil.applyMaxLength(txtComp, 120);
        HBox.setHgrow(txtComp, Priority.ALWAYS);
        Spinner<Integer> spnCant = new Spinner<>();
        UiUtil.configurePositiveIntSpinner(spnCant, 1, 100, 1, false);
        spnCant.setPrefWidth(75);
        TextField txtObs = new TextField();
        txtObs.setPromptText("Observaciones");
        UiUtil.applyMaxLength(txtObs, 255);
        txtObs.setPrefWidth(165);

        Runnable agregar = () -> {
            String nombreComp = ValidationUtil.safeTrim(txtComp.getText());
            if (nombreComp.isEmpty() || nombreComp.replaceAll("[^\\p{L}0-9]", "").length() < 2) {
                AlertUtil.warning("Componente inválido", "Escriba un nombre válido para el componente (mínimo 2 letras o números).");
                return;
            }
            boolean yaExiste = tblKit.getItems().stream()
                    .anyMatch(k -> k.getNombreComponente() != null && k.getNombreComponente().equalsIgnoreCase(nombreComp));
            if (yaExiste) {
                AlertUtil.warning("Componente duplicado",
                        "El componente \"" + nombreComp + "\" ya está registrado en este kit.");
                return;
            }
            try {
                recursoDAO.agregarComponenteKit(
                        sel.getIdRecurso(),
                        nombreComp,
                        spnCant.getValue(),
                        ValidationUtil.safeTrim(txtObs.getText()),
                        SessionManager.getCurrentCustodio().getIdCustodio()
                );
                txtComp.clear();
                txtObs.clear();
                spnCant.getValueFactory().setValue(1);
                recargar.run();
            } catch (SQLException ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        };
        txtComp.setOnAction(e -> agregar.run());
        txtObs.setOnAction(e -> agregar.run());

        Button btnAgregar = new Button("+ Agregar");
        UiUtil.styleInlineButton(btnAgregar, "btn-secondary");
        btnAgregar.setOnAction(e -> agregar.run());

        Button btnEliminar = new Button("Eliminar seleccionado");
        UiUtil.styleInlineButton(btnEliminar, "btn-danger");
        btnEliminar.setOnAction(e -> {
            KitComponente kc = tblKit.getSelectionModel().getSelectedItem();
            if (kc == null) {
                AlertUtil.warning("Selección requerida", "Seleccione un componente de la tabla para eliminarlo.");
                return;
            }
            if (!AlertUtil.confirm("Eliminar componente",
                    "¿Confirma quitar \"" + kc.getNombreComponente() + "\" de este kit?")) {
                return;
            }
            try {
                recursoDAO.eliminarComponenteKit(kc.getIdComponente(), SessionManager.getCurrentCustodio().getIdCustodio());
                recargar.run();
            } catch (SQLException ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        });

        VBox box = new VBox(12,
                UiUtil.createSectionCard("KIT", "Listado de accesorios incluidos",
                        tblKit,
                        new HBox(8, txtComp, spnCant, txtObs, btnAgregar),
                        new HBox(8, btnEliminar))
        );
        box.setPadding(new Insets(14));
        dialog.getDialogPane().setContent(box);
        UiUtil.styleDialog(dialog, "Componentes del Kit — " + sel.getNumeroInventario(), sel.getNombre(), null);
        dialog.showAndWait();
        handleBuscar();
    }

    @FXML
    private void handleCambiarEstado() {
        Recurso sel = tblRecursos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un recurso para cambiar su estado.");
            return;
        }
        if (!SessionManager.canManageCustodio(sel.getIdCustodio())) {
            AlertUtil.warning("Custodia descentralizada",
                    "Solo el custodio responsable o Jefatura puede cambiar el estado operativo de este bien.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cambiar Estado de Recurso");
        ButtonType btnAplicar = new ButtonType("Aplicar Cambio", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAplicar, ButtonType.CANCEL);

        ComboBox<String> cmbOp = new ComboBox<>(FXCollections.observableArrayList(
                "DISPONIBLE", "EN_REPARACION", "DADO_DE_BAJA"));
        cmbOp.setMaxWidth(Double.MAX_VALUE);
        cmbOp.setValue("PRESTADO".equals(sel.getEstadoOperativo()) ? "DISPONIBLE" : sel.getEstadoOperativo());
        UiUtil.applyEnumDisplay(cmbOp);

        ComboBox<String> cmbFis = new ComboBox<>(FXCollections.observableArrayList(
                "OPTIMO", "BUENO", "DESGASTE", "DANADO"));
        cmbFis.setMaxWidth(Double.MAX_VALUE);
        cmbFis.setValue(sel.getEstadoFisico() == null ? "OPTIMO" : sel.getEstadoFisico());
        UiUtil.applyEnumDisplay(cmbFis);

        TextArea txtMotivo = new TextArea();
        txtMotivo.setPromptText("Describa el motivo (reparación, desgaste, baja definitiva o reincorporación)...");
        txtMotivo.setPrefRowCount(3);
        UiUtil.applyMaxLength(txtMotivo, 300);

        CheckBox chkConfirmoBaja = new CheckBox("Confirmo retirar este recurso del inventario activo (conservando su historial)");
        chkConfirmoBaja.setWrapText(true);
        chkConfirmoBaja.managedProperty().bind(chkConfirmoBaja.visibleProperty());
        chkConfirmoBaja.setVisible("DADO_DE_BAJA".equals(cmbOp.getValue()));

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

        grid.add(UiUtil.createField("Nuevo Estado Operativo *", cmbOp), 0, 0);
        grid.add(UiUtil.createField("Nuevo Estado Físico *", cmbFis), 1, 0);
        grid.add(UiUtil.createField("Motivo del cambio *", txtMotivo), 0, 1, 2, 1);
        grid.add(chkConfirmoBaja, 0, 2, 2, 1);

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("!", "Actualización de disponibilidad / baja", grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(520);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog, "Cambiar Estado de Recurso",
                sel.getNumeroInventario() + " — " + sel.getNombre(), btnAplicar);

        Runnable actualizarEstiloBaja = () -> {
            boolean esBaja = "DADO_DE_BAJA".equals(cmbOp.getValue());
            chkConfirmoBaja.setVisible(esBaja);
            if (!esBaja) {
                chkConfirmoBaja.setSelected(false);
            }
            Node btnNode = dialog.getDialogPane().lookupButton(btnAplicar);
            if (btnNode instanceof Button btn) {
                UiUtil.styleInlineButton(btn, esBaja ? "btn-danger-solid" : "btn-primary");
            }
            UiUtil.resizeDialogToScene(dialog);
        };
        cmbOp.valueProperty().addListener((o, ov, nv) -> actualizarEstiloBaja.run());
        actualizarEstiloBaja.run();

        UiUtil.installAutoClearError(txtMotivo, cmbOp, cmbFis);
        UiUtil.attachValidation(dialog, btnAplicar, () -> {
            UiUtil.clearFieldErrors(txtMotivo, cmbOp, cmbFis);
            List<String> errs = new ArrayList<>();
            if (cmbOp.getValue() == null) {
                UiUtil.markFieldError(cmbOp, true);
                errs.add("Seleccione el nuevo estado operativo.");
            }
            if (cmbFis.getValue() == null) {
                UiUtil.markFieldError(cmbFis, true);
                errs.add("Seleccione el nuevo estado físico.");
            }
            if (ValidationUtil.isBlank(txtMotivo.getText())) {
                UiUtil.markFieldError(txtMotivo, true);
                errs.add("Debe documentar el motivo del cambio de estado para la bitácora.");
            }
            if ("DADO_DE_BAJA".equals(cmbOp.getValue()) && !chkConfirmoBaja.isSelected()) {
                errs.add("Marque la casilla de confirmación para dar de baja este recurso.");
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnAplicar) {
            try {
                recursoDAO.cambiarEstado(
                        sel.getIdRecurso(),
                        cmbOp.getValue(),
                        cmbFis.getValue(),
                        txtMotivo.getText().trim(),
                        SessionManager.getCurrentCustodio().getIdCustodio()
                );
                handleBuscar();
                AlertUtil.success("Estado Actualizado",
                        "¡Estado del recurso actualizado exitosamente!",
                        sel.getNumeroInventario() + " — " + sel.getNombre()
                                + "\nOperativo: " + UiUtil.formatEnum(cmbOp.getValue())
                                + " · Físico: " + UiUtil.formatEnum(cmbFis.getValue()) + ".");
            } catch (SQLException ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleVerHistorial() {
        Recurso sel = tblRecursos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un recurso para consultar su historial y vida útil.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Historial y Vida Útil");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        TableView<HistorialEstadoRecurso> tbl = new TableView<>();
        tbl.setPrefWidth(780);
        tbl.setPrefHeight(300);
        UiUtil.setEmptyPlaceholder(tbl, "Sin movimientos registrados todavía.");

        TableColumn<HistorialEstadoRecurso, String> cFecha = new TableColumn<>("Fecha / Hora");
        cFecha.setPrefWidth(125);
        cFecha.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaCambio())));

        TableColumn<HistorialEstadoRecurso, String> cOp = new TableColumn<>("Estado Operativo");
        cOp.setPrefWidth(190);
        cOp.setCellValueFactory(d -> new SimpleStringProperty(
                UiUtil.formatEnum(d.getValue().getEstadoOperativoAnterior())
                        + " -> " + UiUtil.formatEnum(d.getValue().getEstadoOperativoNuevo())));

        TableColumn<HistorialEstadoRecurso, String> cFis = new TableColumn<>("Estado Físico");
        cFis.setPrefWidth(160);
        cFis.setCellValueFactory(d -> new SimpleStringProperty(
                UiUtil.formatEnum(d.getValue().getEstadoFisicoAnterior())
                        + " -> " + UiUtil.formatEnum(d.getValue().getEstadoFisicoNuevo())));

        TableColumn<HistorialEstadoRecurso, String> cCus = new TableColumn<>("Custodio");
        cCus.setPrefWidth(145);
        cCus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustodioNombre()));

        TableColumn<HistorialEstadoRecurso, String> cMotivo = new TableColumn<>("Motivo");
        cMotivo.setPrefWidth(260);
        cMotivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMotivo()));

        tbl.getColumns().setAll(List.of(cFecha, cOp, cFis, cCus, cMotivo));

        try {
            tbl.setItems(FXCollections.observableArrayList(recursoDAO.listarHistorial(sel.getIdRecurso())));
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudo consultar el historial del recurso: " + ex.getMessage());
            return;
        }

        VBox box = new VBox(12,
                UiUtil.createSectionCard("H", "Bitácora de estados del bien", tbl)
        );
        box.setPadding(new Insets(14));
        dialog.getDialogPane().setContent(box);

        String sub = sel.getNombre() + " · Adquisición: " + DateTimeUtil.format(sel.getFechaAdquisicion())
                + " · Uso: " + (sel.getMesesUsoActual() == null ? "—" : sel.getMesesUsoActual() + "m")
                + " / Vida útil: " + (sel.getVidaUtilMeses() == null ? "—" : sel.getVidaUtilMeses() + "m");
        UiUtil.styleDialog(dialog, "Historial — " + sel.getNumeroInventario(), sub, null);
        dialog.showAndWait();
    }
}
