package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.dao.PrestamoDAO;
import hn.unah.choluteca.lab.dao.RecursoDAO;
import hn.unah.choluteca.lab.dao.UsuarioDAO;
import hn.unah.choluteca.lab.model.DetallePrestamo;
import hn.unah.choluteca.lab.model.ElegibilidadUsuario;
import hn.unah.choluteca.lab.model.ItemPrestamoRequest;
import hn.unah.choluteca.lab.model.Prestamo;
import hn.unah.choluteca.lab.model.Recurso;
import hn.unah.choluteca.lab.model.UsuarioSolicitante;
import hn.unah.choluteca.lab.service.ImagenRecursoService;
import hn.unah.choluteca.lab.service.NotificacionService;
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
import javafx.scene.image.Image;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrestamosController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbEstadoFiltro;
    @FXML private Button btnNuevoPrestamo;
    @FXML private Button btnImprimirComprobante;
    @FXML private Button btnGuardarPdfComprobante;
    @FXML private Button btnEnviarRecordatorio;
    @FXML private Button btnAnularPrestamo;
    @FXML private Button btnDevolverItem;
    @FXML private Label lblDetalleTitulo;
    @FXML private Label lblResumenPrestamos;

    @FXML private TableView<Prestamo> tblPrestamos;
    @FXML private TableColumn<Prestamo, String> colCodigo;
    @FXML private TableColumn<Prestamo, String> colEstado;
    @FXML private TableColumn<Prestamo, String> colSolicitante;
    @FXML private TableColumn<Prestamo, String> colSalida;
    @FXML private TableColumn<Prestamo, String> colLimite;
    @FXML private TableColumn<Prestamo, String> colPendientes;
    @FXML private TableColumn<Prestamo, String> colProposito;

    @FXML private TableView<DetallePrestamo> tblDetalle;
    @FXML private TableColumn<DetallePrestamo, String> colDetInventario;
    @FXML private TableColumn<DetallePrestamo, String> colDetRecurso;
    @FXML private TableColumn<DetallePrestamo, String> colDetCant;
    @FXML private TableColumn<DetallePrestamo, String> colDetEstadoEntrega;
    @FXML private TableColumn<DetallePrestamo, String> colDetObsEntrega;
    @FXML private TableColumn<DetallePrestamo, String> colDetEstadoDev;
    @FXML private TableColumn<DetallePrestamo, String> colDetDevuelto;

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RecursoDAO recursoDAO = new RecursoDAO();
    private final NotificacionService notificacionService = new NotificacionService();
    private final ImagenRecursoService imagenService = new ImagenRecursoService();

    @FXML
    public void initialize() {
        cmbEstadoFiltro.setItems(FXCollections.observableArrayList(
                "TODOS", "ACTIVO", "VENCIDO", "DEVUELTO", "DEVUELTO_CON_INCIDENCIA", "CANCELADO"));
        cmbEstadoFiltro.setValue("TODOS");

        boolean puedeOperar = SessionManager.canOperateLoansAndInventory();
        btnNuevoPrestamo.setDisable(!puedeOperar);
        btnDevolverItem.setDisable(!puedeOperar);
        btnAnularPrestamo.setDisable(true);

        configurarTablas();

        txtBuscar.textProperty().addListener((o, ov, nv) -> handleBuscar());
        cmbEstadoFiltro.valueProperty().addListener((o, ov, nv) -> handleBuscar());

        tblPrestamos.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            boolean puedeAnular = puedeOperar && sel != null
                    && ("ACTIVO".equals(sel.getEstadoPrestamo()) || "VENCIDO".equals(sel.getEstadoPrestamo()))
                    && sel.getItemsPendientes() == sel.getTotalItems();
            btnAnularPrestamo.setDisable(!puedeAnular);
            btnDevolverItem.setDisable(!puedeOperar || sel == null || "CANCELADO".equals(sel.getEstadoPrestamo()));
            if (sel != null) {
                cargarDetalle(sel);
            } else {
                tblDetalle.getItems().clear();
                lblDetalleTitulo.setText("Detalle de recursos del préstamo seleccionado");
            }
        });

        handleBuscar();
    }

    private void configurarTablas() {
        UiUtil.setEmptyPlaceholder(tblPrestamos, "No se encontraron préstamos con el filtro actual.");
        UiUtil.setEmptyPlaceholder(tblDetalle, "Seleccione un préstamo arriba para inspeccionar sus ítems.");

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrestamo()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoPrestamo()));
        colEstado.setCellFactory(UiUtil.createBadgeColumnCell());
        colSolicitante.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSolicitanteIdentificador() + " · " + d.getValue().getSolicitanteNombre()));
        colSalida.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraSalida())));
        colLimite.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraLimite())));
        colPendientes.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getItemsPendientes() + " / " + d.getValue().getTotalItems()));
        colProposito.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProposito()));

        colDetInventario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colDetRecurso.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRecursoNombre()));
        colDetCant.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCantidadPrestada() + " / " + d.getValue().getCantidadDevuelta()));
        colDetEstadoEntrega.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoFisicoEntrega()));
        colDetEstadoEntrega.setCellFactory(UiUtil.createBadgeColumnCell());
        colDetObsEntrega.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservacionesEntrega() == null ? "—" : d.getValue().getObservacionesEntrega()));
        colDetEstadoDev.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEstadoFisicoDevolucion() == null ? "—" : d.getValue().getEstadoFisicoDevolucion()));
        colDetEstadoDev.setCellFactory(UiUtil.createBadgeColumnCell());
        colDetDevuelto.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isDevuelto() ? "SÍ" : "PENDIENTE"));
        colDetDevuelto.setCellFactory(UiUtil.createBadgeColumnCell());

        tblPrestamos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Prestamo item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("row-overdue");
                if (!empty && item != null && "VENCIDO".equals(item.getEstadoPrestamo())) {
                    getStyleClass().add("row-overdue");
                }
            }
        });

        tblDetalle.setRowFactory(tv -> {
            TableRow<DetallePrestamo> row = new TableRow<>();
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && !row.isEmpty() && !row.getItem().isDevuelto()
                        && SessionManager.canOperateLoansAndInventory()) {
                    handleDevolverItem();
                }
            });
            return row;
        });
    }

    public void abrirFormularioNuevoPrestamo() {
        if (SessionManager.canOperateLoansAndInventory()) {
            handleNuevoPrestamo();
        }
    }

    public void filtrarPorEstado(String estado) {
        cmbEstadoFiltro.setValue(estado);
        handleBuscar();
    }

    public void buscarPorCodigo(String codigo) {
        cmbEstadoFiltro.setValue("TODOS");
        txtBuscar.setText(codigo == null ? "" : codigo);
        handleBuscar();
    }

    @FXML
    private void handleLimpiar() {
        txtBuscar.clear();
        cmbEstadoFiltro.setValue("TODOS");
        handleBuscar();
    }

    @FXML
    private void handleBuscar() {
        try {
            List<Prestamo> lista = prestamoDAO.listar(
                    ValidationUtil.safeTrim(txtBuscar.getText()),
                    cmbEstadoFiltro.getValue(),
                    SessionManager.getCustodioFilterId()
            );
            tblPrestamos.setItems(FXCollections.observableArrayList(lista));
            lblResumenPrestamos.setText(lista.size() + " transacción(es)");
            if (!lista.isEmpty()) {
                tblPrestamos.getSelectionModel().selectFirst();
            } else {
                tblDetalle.getItems().clear();
            }
        } catch (SQLException ex) {
            AlertUtil.error("Error de consulta", "No se pudieron cargar los préstamos: " + ex.getMessage());
        }
    }

    private void cargarDetalle(Prestamo p) {
        lblDetalleTitulo.setText("Ítems del préstamo " + p.getCodigoPrestamo() + " — " + p.getSolicitanteNombre());
        try {
            tblDetalle.setItems(FXCollections.observableArrayList(prestamoDAO.listarDetalle(p.getIdPrestamo())));
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudo cargar el detalle del préstamo: " + ex.getMessage());
        }
    }

    @FXML
    private void handleNuevoPrestamo() {
        List<UsuarioSolicitante> solicitantes;
        List<Recurso> recursosDisponibles;
        try {
            solicitantes = usuarioDAO.listar("", "ESTUDIANTE", true);
            recursosDisponibles = recursoDAO.listar(
                    "", 0, SessionManager.getCustodioFilterId(), "DISPONIBLE", true);
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudieron cargar los catálogos para préstamo: " + ex.getMessage());
            return;
        }

        if (recursosDisponibles.isEmpty()) {
            AlertUtil.warning("Sin stock disponible", "No hay recursos disponibles en el laboratorio en este momento.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Préstamo");
        ButtonType btnRegistrar = new ButtonType("Autorizar y Registrar Préstamo", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnRegistrar, ButtonType.CANCEL);

        // --- Paso 1: Estudiante Solicitante y Elegibilidad ---
        UiUtil.StudentSearchSelector selectorEst = UiUtil.createStudentSearchSelector(
                solicitantes, "Buscar por No. Cuenta UNAH, nombre o carrera...");
        ComboBox<UsuarioSolicitante> cmbSolicitante = selectorEst.comboBox();

        Label lblElegibilidadTitulo = new Label("Verificación automática de elegibilidad");
        lblElegibilidadTitulo.getStyleClass().add("form-label");
        Label lblElegibilidad = new Label();
        lblElegibilidad.getStyleClass().add("form-hint");
        lblElegibilidad.setWrapText(true);
        VBox boxElegibilidad = new VBox(4, lblElegibilidadTitulo, lblElegibilidad);
        boxElegibilidad.getStyleClass().add("form-card");
        boxElegibilidad.setPadding(new Insets(10, 12, 10, 12));
        boxElegibilidad.managedProperty().bind(boxElegibilidad.visibleProperty());
        boxElegibilidad.setVisible(false);

        CheckBox chkOverride = new CheckBox("Autorizar excepción por Encargado del Laboratorio pese a vencidos o incidencias pendientes");
        chkOverride.setVisible(false);
        chkOverride.setManaged(false);
        chkOverride.setSelected(false);

        final boolean[] estudianteBloqueado = {false};

        Label lblBloqTitulo = new Label("Formulario bloqueado por restricciones del estudiante");
        lblBloqTitulo.getStyleClass().add("block-alert-title");
        Label lblBloqDetalle = new Label(SessionManager.isJefe()
                ? "Las secciones 2 y 3 permanecerán deshabilitadas hasta que el Encargado del Laboratorio marque 'Autorizar excepción' en la sección 1."
                : "Las secciones 2 y 3 permanecerán deshabilitadas hasta resolver los pendientes del estudiante (solo el Encargado del Laboratorio puede autorizar una excepción).");
        lblBloqDetalle.getStyleClass().add("block-alert-body");
        lblBloqDetalle.setWrapText(true);
        VBox bannerBloqueoFormulario = new VBox(4, lblBloqTitulo, lblBloqDetalle);
        bannerBloqueoFormulario.getStyleClass().add("block-alert-card");
        bannerBloqueoFormulario.setPadding(new Insets(10, 12, 10, 12));
        bannerBloqueoFormulario.managedProperty().bind(bannerBloqueoFormulario.visibleProperty());
        bannerBloqueoFormulario.setVisible(false);

        VBox card1 = UiUtil.createSectionCard("1", "Estudiante Solicitante",
                UiUtil.createField("Estudiante UNAH *", selectorEst.container()),
                boxElegibilidad, chkOverride);

        // --- Paso 2: Horario ágil y Propósito ---
        LocalDateTime ahora = LocalDateTime.now();
        DatePicker dpSalida = new DatePicker(ahora.toLocalDate());
        UiUtil.configureDatePicker(dpSalida);
        TextField txtHoraSalida = new TextField(ahora.format(DateTimeUtil.TIME_HM));
        txtHoraSalida.setPrefWidth(74);
        UiUtil.applyTimeMask(txtHoraSalida);
        LocalDateTime limiteDefault = ahora.plusHours(3);
        boolean cruzaMedianoche = limiteDefault.toLocalDate().isAfter(ahora.toLocalDate());
        DatePicker dpLimite = new DatePicker(cruzaMedianoche ? ahora.toLocalDate() : limiteDefault.toLocalDate());
        UiUtil.configureDatePicker(dpLimite);
        TextField txtHoraLimite = new TextField(cruzaMedianoche ? "23:59" : limiteDefault.format(DateTimeUtil.TIME_HM));
        txtHoraLimite.setPrefWidth(74);
        UiUtil.applyTimeMask(txtHoraLimite);

        CheckBox chkMultidia = new CheckBox("Excepción fuera de reglamento (varios días)");
        TextField txtJustificacion = new TextField();
        txtJustificacion.setPromptText("Justificación obligatoria para préstamo de varios días");
        UiUtil.applyMaxLength(txtJustificacion, 300);
        VBox boxJustif = UiUtil.createField("Justificación multi-día *", txtJustificacion);
        boxJustif.managedProperty().bind(boxJustif.visibleProperty());
        boxJustif.visibleProperty().bind(chkMultidia.selectedProperty());
        chkMultidia.selectedProperty().addListener((o, ov, nv) -> UiUtil.resizeDialogToScene(dialog));

        java.util.function.Supplier<LocalDateTime> getBaseSalida = () -> {
            LocalDate fSal = dpSalida.getValue() != null ? dpSalida.getValue() : LocalDate.now();
            LocalTime hSal = DateTimeUtil.parseTime(txtHoraSalida.getText());
            return LocalDateTime.of(fSal, hSal != null ? hSal : LocalTime.now());
        };

        Button chip2h = new Button("+2 horas");
        chip2h.getStyleClass().add("chip-button");
        chip2h.setOnAction(e -> {
            LocalDateTime base = getBaseSalida.get();
            LocalDateTime fin = base.plusHours(2);
            dpLimite.setValue(fin.toLocalDate());
            txtHoraLimite.setText(fin.format(DateTimeUtil.TIME_HM));
            chkMultidia.setSelected(fin.toLocalDate().isAfter(base.toLocalDate()));
        });
        Button chip3h = new Button("+3 horas");
        chip3h.getStyleClass().add("chip-button");
        chip3h.setOnAction(e -> {
            LocalDateTime base = getBaseSalida.get();
            LocalDateTime fin = base.plusHours(3);
            dpLimite.setValue(fin.toLocalDate());
            txtHoraLimite.setText(fin.format(DateTimeUtil.TIME_HM));
            chkMultidia.setSelected(fin.toLocalDate().isAfter(base.toLocalDate()));
        });
        Button chipJornada = new Button("Fin de jornada");
        chipJornada.getStyleClass().add("chip-button");
        chipJornada.setOnAction(e -> {
            LocalDateTime base = getBaseSalida.get();
            dpLimite.setValue(base.toLocalDate());
            txtHoraLimite.setText(base.toLocalTime().isBefore(LocalTime.of(18, 0)) ? "18:00" : "23:59");
            chkMultidia.setSelected(false);
        });
        Button chipFinde = new Button("Multi-día (+2 días)");
        chipFinde.getStyleClass().add("chip-button");
        chipFinde.setOnAction(e -> {
            LocalDateTime base = getBaseSalida.get();
            LocalDateTime fin = base.plusDays(2);
            dpLimite.setValue(fin.toLocalDate());
            txtHoraLimite.setText("10:00");
            chkMultidia.setSelected(true);
        });

        HBox chipsHorario = new HBox(8, new Label("Duración rápida:"), chip2h, chip3h, chipJornada, chipFinde);
        chipsHorario.setAlignment(Pos.CENTER_LEFT);

        TextField txtProposito = new TextField();
        txtProposito.setPromptText("Ej. Práctica de Redes II, presentación de proyecto...");
        UiUtil.applyMaxLength(txtProposito, 255);
        TextField txtObsGen = new TextField();
        txtObsGen.setPromptText("Notas adicionales opcionales");
        UiUtil.applyMaxLength(txtObsGen, 500);

        ColumnConstraints c50a = new ColumnConstraints();
        c50a.setPercentWidth(50);
        c50a.setHgrow(Priority.ALWAYS);
        ColumnConstraints c50b = new ColumnConstraints();
        c50b.setPercentWidth(50);
        c50b.setHgrow(Priority.ALWAYS);
        GridPane grid2 = new GridPane();
        grid2.setHgap(12);
        grid2.setVgap(8);
        grid2.getColumnConstraints().addAll(c50a, c50b);
        grid2.add(UiUtil.createField("Fecha y hora de salida *", new HBox(6, dpSalida, txtHoraSalida)), 0, 0);
        grid2.add(UiUtil.createField("Fecha y hora límite *", new HBox(6, dpLimite, txtHoraLimite)), 1, 0);
        grid2.add(UiUtil.createField("Propósito o práctica académica *", txtProposito), 0, 1);
        grid2.add(UiUtil.createField("Observaciones generales", txtObsGen), 1, 1);

        VBox card2 = UiUtil.createSectionCard("2", "Horario y Propósito",
                chipsHorario, grid2, chkMultidia, boxJustif);

        // --- Paso 3: Recursos a Prestar (Uno o Varios) ---
        TextField txtFiltrarRec = new TextField();
        txtFiltrarRec.setPromptText("Filtrar recurso disponible por código o nombre...");
        ObservableList<Recurso> recursosFiltrados = FXCollections.observableArrayList(recursosDisponibles);
        ComboBox<Recurso> cmbRecurso = new ComboBox<>(recursosFiltrados);
        cmbRecurso.setMaxWidth(Double.MAX_VALUE);

        txtFiltrarRec.textProperty().addListener((o, ov, q) -> {
            String term = q == null ? "" : q.trim().toLowerCase();
            recursosFiltrados.setAll(recursosDisponibles.stream()
                    .filter(r -> term.isEmpty()
                            || r.getNombre().toLowerCase().contains(term)
                            || r.getNumeroInventario().toLowerCase().contains(term))
                    .toList());
            if (!recursosFiltrados.isEmpty()) {
                cmbRecurso.getSelectionModel().selectFirst();
            }
        });

        Spinner<Integer> spnCant = new Spinner<>();
        UiUtil.configurePositiveIntSpinner(spnCant, 1, 100, 1, false);
        spnCant.setPrefWidth(72);
        ComboBox<String> cmbEstadoEntrega = new ComboBox<>(FXCollections.observableArrayList("OPTIMO", "BUENO", "DESGASTE"));
        cmbEstadoEntrega.setValue("OPTIMO");
        CheckBox chkAccEntrega = new CheckBox("Accesorios OK");
        chkAccEntrega.setSelected(true);
        TextField txtObsEntrega = new TextField();
        txtObsEntrega.setPromptText("Golpes previos / estado al entregar");
        UiUtil.applyMaxLength(txtObsEntrega, 300);
        HBox.setHgrow(txtObsEntrega, Priority.ALWAYS);

        StackPane boxMiniFoto = new StackPane();
        boxMiniFoto.getStyleClass().addAll("image-preview-frame", "image-preview-clickable");
        boxMiniFoto.managedProperty().bind(boxMiniFoto.visibleProperty());
        boxMiniFoto.setVisible(false);
        boxMiniFoto.setOnMouseClicked(e -> imagenService.mostrarVisorElegante(cmbRecurso.getValue()));

        cmbRecurso.valueProperty().addListener((o, ov, nr) -> {
            if (nr != null) {
                int maxDisp = Math.max(1, nr.getCantidadDisponible());
                ((SpinnerValueFactory.IntegerSpinnerValueFactory) spnCant.getValueFactory()).setMax(maxDisp);
                if (spnCant.getValue() > maxDisp) {
                    spnCant.getValueFactory().setValue(1);
                }
                cmbEstadoEntrega.setValue("DANADO".equals(nr.getEstadoFisico()) ? "DESGASTE" : nr.getEstadoFisico());
                txtObsEntrega.setText(nr.getObservacionesFisicas() == null ? "" : nr.getObservacionesFisicas());
            }
            Optional<Image> optImg = nr == null
                    ? Optional.empty()
                    : imagenService.cargarImagen(nr.getImagenRuta(), 56, 42);
            if (optImg.isPresent()) {
                imagenService.renderPreviewEnMarco(boxMiniFoto, optImg.get(), 56, 42, "", false);
                boxMiniFoto.setVisible(true);
            } else {
                boxMiniFoto.setVisible(false);
            }
        });

        ObservableList<ItemPrestamoRequest> carrito = FXCollections.observableArrayList();
        TableView<ItemPrestamoRequest> tblCarrito = new TableView<>(carrito);
        tblCarrito.setPrefHeight(145);
        UiUtil.setEmptyPlaceholder(tblCarrito, "Aún no ha agregado recursos a este préstamo.");

        TableColumn<ItemPrestamoRequest, String> cInv = new TableColumn<>("Inventario");
        cInv.setPrefWidth(120);
        cInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        TableColumn<ItemPrestamoRequest, String> cNom = new TableColumn<>("Recurso");
        cNom.setPrefWidth(220);
        cNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRecursoNombre()));
        TableColumn<ItemPrestamoRequest, Integer> cCant = new TableColumn<>("Cant.");
        cCant.setPrefWidth(55);
        cCant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidad()));
        TableColumn<ItemPrestamoRequest, String> cFis = new TableColumn<>("Físico");
        cFis.setPrefWidth(95);
        cFis.setCellValueFactory(d -> new SimpleStringProperty(UiUtil.formatEnum(d.getValue().getEstadoFisicoEntrega())));
        TableColumn<ItemPrestamoRequest, String> cObs = new TableColumn<>("Obs. Previas");
        cObs.setPrefWidth(240);
        cObs.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservacionesEntrega() == null ? "—" : d.getValue().getObservacionesEntrega()));
        tblCarrito.getColumns().setAll(List.of(cInv, cNom, cCant, cFis, cObs));

        Label lblErr = UiUtil.createInlineErrorLabel();

        Button btnAgregarItem = new Button("+ Agregar Ítem");
        btnAgregarItem.getStyleClass().add("btn-gold");
        btnAgregarItem.setOnAction(e -> {
            Recurso r = cmbRecurso.getValue();
            if (r == null) {
                UiUtil.showInlineError(lblErr, "Seleccione un recurso disponible antes de agregar.");
                return;
            }
            int cant = spnCant.getValue();
            if (cant > r.getCantidadDisponible()) {
                UiUtil.showInlineError(lblErr, "Stock insuficiente para " + r.getNombre() + " (disponible: " + r.getCantidadDisponible() + ").");
                return;
            }
            boolean yaExiste = carrito.stream().anyMatch(it -> it.getIdRecurso() == r.getIdRecurso());
            if (yaExiste) {
                UiUtil.showInlineError(lblErr, "Ese recurso ya está en la lista. Quítelo si desea ajustar la cantidad.");
                return;
            }
            UiUtil.hideInlineError(lblErr);
            ItemPrestamoRequest item = new ItemPrestamoRequest();
            item.setIdRecurso(r.getIdRecurso());
            item.setNumeroInventario(r.getNumeroInventario());
            item.setRecursoNombre(r.getNombre());
            item.setCantidad(cant);
            item.setEstadoFisicoEntrega(cmbEstadoEntrega.getValue());
            item.setAccesoriosVerificados(chkAccEntrega.isSelected());
            item.setObservacionesEntrega(ValidationUtil.safeTrim(txtObsEntrega.getText()));
            carrito.add(item);
        });

        Button btnQuitarItem = new Button("Quitar seleccionado");
        btnQuitarItem.getStyleClass().add("btn-ghost");
        btnQuitarItem.setOnAction(e -> {
            ItemPrestamoRequest sel = tblCarrito.getSelectionModel().getSelectedItem();
            if (sel != null) carrito.remove(sel);
        });

        HBox rowSelectRec = new HBox(8, txtFiltrarRec, cmbRecurso, boxMiniFoto);
        rowSelectRec.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(cmbRecurso, Priority.ALWAYS);
        txtFiltrarRec.setPrefWidth(230);

        HBox rowVerif = new HBox(8, new Label("Cant:"), spnCant, new Label("Físico:"), cmbEstadoEntrega,
                chkAccEntrega, txtObsEntrega, btnAgregarItem);
        rowVerif.setAlignment(Pos.CENTER_LEFT);

        CheckBox chkEnviarCorreo = new CheckBox("Enviar comprobante por correo");
        chkEnviarCorreo.setSelected(true);
        CheckBox chkAbrirHtml = new CheckBox("Abrir comprobante para imprimir");

        HBox rowOpcionesPost = new HBox(14, btnQuitarItem, chkEnviarCorreo, chkAbrirHtml);
        rowOpcionesPost.setAlignment(Pos.CENTER_LEFT);

        Label lblNotaItems = new Label("Puede agregar una sola herramienta o varios recursos en el mismo comprobante.");
        lblNotaItems.getStyleClass().add("form-hint");

        VBox card3 = UiUtil.createSectionCard("3", "Recursos y Verificación Física Previa",
                lblNotaItems, rowSelectRec, rowVerif, tblCarrito, rowOpcionesPost);

        VBox body = new VBox(12, card1, bannerBloqueoFormulario, card2, card3, lblErr);
        body.setPadding(new Insets(14));

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(830);
        scroll.setPrefViewportHeight(570);
        dialog.getDialogPane().setContent(scroll);

        UiUtil.styleDialog(dialog, "Registrar Préstamo",
                "Complete los datos del estudiante y seleccione los equipos a entregar",
                btnRegistrar);

        Node btnRegistrarNode = dialog.getDialogPane().lookupButton(btnRegistrar);
        Runnable actualizarBloqueoFormulario = () -> {
            boolean bloquear = estudianteBloqueado[0] && !(SessionManager.isJefe() && chkOverride.isSelected());
            card2.setDisable(bloquear);
            card3.setDisable(bloquear);
            bannerBloqueoFormulario.setVisible(bloquear);
            if (btnRegistrarNode != null) {
                btnRegistrarNode.setDisable(bloquear);
            }
            if (!bloquear) {
                UiUtil.hideInlineError(lblErr);
            }
        };

        cmbSolicitante.valueProperty().addListener((obs, oldV, sel) -> {
            chkOverride.setSelected(false);
            if (sel == null) {
                estudianteBloqueado[0] = false;
                chkOverride.setVisible(false);
                chkOverride.setManaged(false);
                boxElegibilidad.setVisible(false);
                actualizarBloqueoFormulario.run();
                return;
            }
            try {
                Optional<ElegibilidadUsuario> opt = usuarioDAO.verificarElegibilidad(sel.getIdUsuario());
                if (opt.isEmpty()) return;
                ElegibilidadUsuario el = opt.get();

                boolean bloqueado = el.getPrestamosVencidos() > 0 || el.getIncidenciasAbiertas() > 0 || !el.isActivo();
                estudianteBloqueado[0] = bloqueado;
                boolean puedeAutorizarExcepcion = bloqueado && SessionManager.isJefe();
                chkOverride.setVisible(puedeAutorizarExcepcion);
                chkOverride.setManaged(puedeAutorizarExcepcion);

                boxElegibilidad.getStyleClass().removeAll("form-card", "block-alert-card", "docente-alert-card");
                lblElegibilidadTitulo.getStyleClass().removeAll("form-label", "block-alert-title", "docente-alert-title", "status-ok");
                lblElegibilidad.getStyleClass().removeAll("form-hint", "block-alert-body", "docente-alert-body");

                if (bloqueado) {
                    boxElegibilidad.getStyleClass().add("block-alert-card");
                    lblElegibilidadTitulo.getStyleClass().add("block-alert-title");
                    lblElegibilidad.getStyleClass().add("block-alert-body");
                    lblElegibilidadTitulo.setText("Préstamo restringido por pendientes");
                    lblElegibilidad.setText("Carrera: " + el.getCarreraNombre()
                            + " · Vencidos: " + el.getPrestamosVencidos()
                            + " · Incidencias abiertas: " + el.getIncidenciasAbiertas()
                            + ".\nSe bloqueó el resto del formulario hasta resolver lo pendiente o autorizar excepción por el Encargado del Laboratorio.");
                } else {
                    boxElegibilidad.getStyleClass().add("form-card");
                    lblElegibilidadTitulo.getStyleClass().add("status-ok");
                    lblElegibilidad.getStyleClass().add("form-hint");
                    lblElegibilidadTitulo.setText("Estudiante habilitado");
                    lblElegibilidad.setText("Carrera: " + el.getCarreraNombre()
                            + " · Sin vencidos ni incidencias pendientes (activos: " + el.getPrestamosActivos() + ").");
                }
                boxElegibilidad.setVisible(true);
                actualizarBloqueoFormulario.run();
            } catch (SQLException ex) {
                estudianteBloqueado[0] = false;
                chkOverride.setVisible(false);
                chkOverride.setManaged(false);
                lblElegibilidadTitulo.setText("Error de verificación");
                lblElegibilidad.setText("Error al verificar elegibilidad: " + ex.getMessage());
                boxElegibilidad.setVisible(true);
                actualizarBloqueoFormulario.run();
            }
        });

        chkOverride.selectedProperty().addListener((o, ov, nv) -> {
            actualizarBloqueoFormulario.run();
            UiUtil.resizeDialogToScene(dialog);
        });
        actualizarBloqueoFormulario.run();

        UiUtil.installAutoClearError(selectorEst.searchField(), dpSalida, txtHoraSalida,
                dpLimite, txtHoraLimite, txtJustificacion, txtProposito);
        UiUtil.attachValidation(dialog, btnRegistrar, () -> {
            UiUtil.clearFieldErrors(selectorEst.searchField(), dpSalida, txtHoraSalida,
                    dpLimite, txtHoraLimite, txtJustificacion, txtProposito);
            List<String> errs = new ArrayList<>();

            if (cmbSolicitante.getValue() == null) {
                UiUtil.markFieldError(selectorEst.searchField(), true);
                errs.add("Seleccione el estudiante solicitante en la sección 1.");
            } else if (estudianteBloqueado[0] && !(SessionManager.isJefe() && chkOverride.isSelected())) {
                errs.add("El estudiante está bloqueado por préstamos vencidos o incidencias pendientes. Autorice la excepción para continuar.");
            }
            if (dpSalida.getValue() == null) {
                UiUtil.markFieldError(dpSalida, true);
                errs.add("Seleccione la fecha de salida del préstamo.");
            }
            LocalTime horaSal = DateTimeUtil.parseTime(txtHoraSalida.getText());
            if (horaSal == null) {
                UiUtil.markFieldError(txtHoraSalida, true);
                errs.add("La hora de salida debe tener formato válido HH:mm (de 00:00 a 23:59, ej. 08:30).");
            }
            if (dpLimite.getValue() == null) {
                UiUtil.markFieldError(dpLimite, true);
                errs.add("Seleccione la fecha límite de devolución.");
            }
            LocalTime horaLim = DateTimeUtil.parseTime(txtHoraLimite.getText());
            if (horaLim == null) {
                UiUtil.markFieldError(txtHoraLimite, true);
                errs.add("La hora límite debe tener formato válido HH:mm (de 00:00 a 23:59, ej. 14:30).");
            }
            if (dpSalida.getValue() != null && horaSal != null && dpLimite.getValue() != null && horaLim != null) {
                LocalDateTime dtSal = LocalDateTime.of(dpSalida.getValue(), horaSal);
                LocalDateTime dtLim = LocalDateTime.of(dpLimite.getValue(), horaLim);
                if (!dtLim.isAfter(dtSal)) {
                    UiUtil.markFieldError(dpLimite, true);
                    UiUtil.markFieldError(txtHoraLimite, true);
                    errs.add("La fecha y hora límite debe ser posterior a la fecha y hora de salida.");
                } else if ((Duration.between(dtSal, dtLim).toHours() > 24 || dpLimite.getValue().isAfter(dpSalida.getValue()))
                        && !chkMultidia.isSelected()) {
                    UiUtil.markFieldError(dpLimite, true);
                    errs.add("Un préstamo que supera el día actual requiere marcar 'Excepción fuera de reglamento (varios días)'.");
                }
            }
            if (chkMultidia.isSelected() && ValidationUtil.isBlank(txtJustificacion.getText())) {
                UiUtil.markFieldError(txtJustificacion, true);
                errs.add("Indique la justificación obligatoria para el préstamo multi-día.");
            }
            if (ValidationUtil.isBlank(txtProposito.getText())) {
                UiUtil.markFieldError(txtProposito, true);
                errs.add("Especifique el propósito o práctica académica del préstamo.");
            }
            if (carrito.isEmpty()) {
                errs.add("Agregue al menos un recurso disponible en la sección 3.");
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnRegistrar) {
            LocalDateTime dtSalida = LocalDateTime.of(dpSalida.getValue(), DateTimeUtil.parseTime(txtHoraSalida.getText()));
            LocalDateTime dtLimite = LocalDateTime.of(dpLimite.getValue(), DateTimeUtil.parseTime(txtHoraLimite.getText()));

            try {
                UsuarioSolicitante estudiante = cmbSolicitante.getValue();
                int totalItems = carrito.size();
                String codigo = prestamoDAO.registrarPrestamoCompleto(
                        estudiante.getIdUsuario(),
                        null,
                        SessionManager.getCurrentCustodio().getIdCustodio(),
                        dtSalida,
                        dtLimite,
                        chkMultidia.isSelected(),
                        ValidationUtil.safeTrim(txtJustificacion.getText()),
                        txtProposito.getText().trim(),
                        ValidationUtil.safeTrim(txtObsGen.getText()),
                        chkOverride.isSelected(),
                        new ArrayList<>(carrito)
                );
                handleBuscar();
                AlertUtil.success("Préstamo Realizado",
                        "¡Préstamo realizado exitosamente!",
                        "Código: " + codigo
                                + "\nEstudiante: " + estudiante.getNombreCompleto() + " (" + estudiante.getIdentificadorInstitucional() + ")"
                                + "\nRecursos entregados: " + totalItems + (totalItems == 1 ? " ítem." : " ítems."));
                despacharPostPrestamo(codigo, chkEnviarCorreo.isSelected(), chkAbrirHtml.isSelected());
            } catch (SQLException ex) {
                AlertUtil.error("No se pudo registrar el préstamo", ex.getMessage());
            }
        }
    }

    private void despacharPostPrestamo(String codigo, boolean enviarCorreo, boolean abrirHtml) {
        if (!enviarCorreo && !abrirHtml) return;
        try {
            List<Prestamo> encontrados = prestamoDAO.listar(codigo, "TODOS", 0);
            if (encontrados.isEmpty()) return;
            Prestamo creado = encontrados.get(0);
            List<DetallePrestamo> dets = prestamoDAO.listarDetalle(creado.getIdPrestamo());

            if (abrirHtml) {
                String html = notificacionService.getHtmlService().renderComprobantePrestamo(creado, dets);
                notificacionService.getHtmlService().imprimirDocumento("comprobante_" + codigo, html);
            }
            if (enviarCorreo) {
                notificacionService.notificarNuevoPrestamo(creado, dets, res -> {
                    if (res.esExitoso()) {
                        UiUtil.showToast(res.mensaje(),
                                res.enviadoPorSmtp() ? UiUtil.ToastType.SUCCESS : UiUtil.ToastType.INFO);
                    } else {
                        UiUtil.showToast(res.error(), UiUtil.ToastType.WARNING);
                    }
                });
            }
        } catch (SQLException | IOException ex) {
            UiUtil.showToast("Préstamo guardado, aviso HTML/correo pendiente: " + ex.getMessage(), UiUtil.ToastType.WARNING);
        }
    }

    @FXML
    private void handleImprimirComprobante() {
        Prestamo sel = tblPrestamos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un préstamo de la tabla superior para imprimir su comprobante.");
            return;
        }
        try {
            List<DetallePrestamo> dets = prestamoDAO.listarDetalle(sel.getIdPrestamo());
            String html = notificacionService.getHtmlService().renderComprobantePrestamo(sel, dets);
            notificacionService.getHtmlService().imprimirDocumento("comprobante_" + sel.getCodigoPrestamo(), html);
            UiUtil.showToast("Comprobante " + sel.getCodigoPrestamo() + " abierto en vista de impresión.", UiUtil.ToastType.SUCCESS);
        } catch (SQLException | IOException ex) {
            AlertUtil.error("Error al imprimir comprobante", ex.getMessage());
        }
    }

    @FXML
    private void handleGuardarComprobantePdf() {
        Prestamo sel = tblPrestamos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un préstamo de la tabla superior para guardarlo en PDF.");
            return;
        }
        try {
            List<DetallePrestamo> dets = prestamoDAO.listarDetalle(sel.getIdPrestamo());
            String html = notificacionService.getHtmlService().renderComprobantePrestamo(sel, dets);
            Optional<Path> pdfOpt = notificacionService.getHtmlService().guardarComoPdfConDialogo(
                    tblPrestamos.getScene().getWindow(),
                    "comprobante_" + sel.getCodigoPrestamo() + ".pdf",
                    html);
            if (pdfOpt.isPresent()) {
                Path pdf = pdfOpt.get();
                UiUtil.showToast("PDF guardado: " + pdf.getFileName(), UiUtil.ToastType.SUCCESS);
                notificacionService.getHtmlService().abrirArchivo(pdf);
            }
        } catch (SQLException | IOException ex) {
            AlertUtil.error("Error al guardar PDF", ex.getMessage());
        }
    }

    @FXML
    private void handleEnviarRecordatorio() {
        Prestamo sel = tblPrestamos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un préstamo de la tabla superior para enviar recordatorio.");
            return;
        }
        try {
            List<DetallePrestamo> dets = prestamoDAO.listarDetalle(sel.getIdPrestamo());
            UiUtil.showToast("Preparando recordatorio...", UiUtil.ToastType.INFO);
            notificacionService.notificarRecordatorioPrestamo(sel, dets, res -> {
                if (res.esExitoso()) {
                    UiUtil.showToast(res.mensaje(), UiUtil.ToastType.SUCCESS);
                    if (!res.enviadoPorSmtp() && res.archivoVistaPrevia() != null) {
                        try {
                            notificacionService.getHtmlService().abrirEnNavegador(res.archivoVistaPrevia());
                        } catch (IOException ignored) {
                        }
                    }
                } else {
                    AlertUtil.warning("No se pudo enviar recordatorio", res.error());
                }
            });
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void handleAnularPrestamo() {
        Prestamo sel = tblPrestamos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un préstamo de la tabla superior para anularlo.");
            return;
        }
        if (!"ACTIVO".equals(sel.getEstadoPrestamo()) && !"VENCIDO".equals(sel.getEstadoPrestamo())) {
            AlertUtil.warning("Acción no disponible", "Solo se pueden anular préstamos en estado ACTIVO o VENCIDO.");
            return;
        }
        if (sel.getItemsPendientes() != sel.getTotalItems()) {
            AlertUtil.warning("Préstamo con devoluciones",
                    "Este préstamo ya tiene ítems devueltos. Complete la devolución restante en lugar de anularlo.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Anular Préstamo (Borrado Lógico)");
        ButtonType btnConfirmar = new ButtonType("Confirmar Anulación", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConfirmar, ButtonType.CANCEL);

        Label lblInfo = new Label(
                "Esta acción marcará el préstamo " + sel.getCodigoPrestamo()
                        + " como CANCELADO sin eliminarlo de la base de datos y restituirá al inventario los recursos asignados.");
        lblInfo.getStyleClass().add("info-banner-gold");
        lblInfo.setWrapText(true);

        TextArea txtMotivo = new TextArea();
        txtMotivo.setPromptText("Describa el motivo de la anulación (ej. error de digitación o retiro cancelado)...");
        txtMotivo.setPrefRowCount(3);
        UiUtil.applyMaxLength(txtMotivo, 300);

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                lblInfo,
                UiUtil.createSectionCard("!", "Motivo de anulación",
                        UiUtil.createField("Motivo obligatorio *", txtMotivo)),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(540);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog, "Anular Préstamo " + sel.getCodigoPrestamo(),
                sel.getSolicitanteIdentificador() + " — " + sel.getSolicitanteNombre(), btnConfirmar);

        UiUtil.installAutoClearError(txtMotivo);
        UiUtil.attachValidation(dialog, btnConfirmar, () -> {
            UiUtil.clearFieldErrors(txtMotivo);
            if (ValidationUtil.isBlank(txtMotivo.getText())) {
                UiUtil.markFieldError(txtMotivo, true);
                return "Indique el motivo de anulación para dejar respaldo en la bitácora.";
            }
            return null;
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnConfirmar) {
            try {
                prestamoDAO.cancelar(
                        sel.getIdPrestamo(),
                        SessionManager.getCurrentCustodio().getIdCustodio(),
                        txtMotivo.getText().trim()
                );
                handleBuscar();
                AlertUtil.success("Préstamo Anulado",
                        "¡Préstamo anulado exitosamente!",
                        "El préstamo " + sel.getCodigoPrestamo() + " pasó a estado Cancelado (borrado lógico) y los equipos regresaron al stock disponible.");
            } catch (SQLException ex) {
                AlertUtil.error("No se pudo anular el préstamo", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleDevolverItem() {
        Prestamo prestamoSel = tblPrestamos.getSelectionModel().getSelectedItem();
        if (prestamoSel != null && "CANCELADO".equals(prestamoSel.getEstadoPrestamo())) {
            AlertUtil.warning("Préstamo anulado", "Este préstamo fue anulado y no admite devoluciones.");
            return;
        }
        DetallePrestamo det = tblDetalle.getSelectionModel().getSelectedItem();
        if (det == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un ítem de la tabla inferior para registrar su devolución.");
            return;
        }
        if (det.isDevuelto()) {
            AlertUtil.info("Ítem ya devuelto", "Este recurso ya fue recibido anteriormente.");
            return;
        }
        if (!SessionManager.canManageCustodio(det.getIdCustodioRecurso())) {
            AlertUtil.warning("Custodia descentralizada",
                    "Solo el custodio asignado (" + det.getCustodioRecursoNombre() + ") o Jefatura puede recibir este recurso.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Registrar Devolución Física");
        ButtonType btnConfirmar = new ButtonType("Confirmar Devolución", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConfirmar, ButtonType.CANCEL);

        Recurso recursoRef = null;
        try {
            recursoRef = recursoDAO.listar(det.getNumeroInventario(), 0, 0, "TODOS", false).stream()
                    .filter(r -> r.getIdRecurso() == det.getIdRecurso())
                    .findFirst().orElse(null);
        } catch (SQLException ignored) {
        }
        final Recurso recRefFinal = recursoRef;

        StackPane boxFotoRef = new StackPane();
        boxFotoRef.getStyleClass().add("image-preview-frame");
        Optional<Image> optImgRef = recRefFinal == null
                ? Optional.empty()
                : imagenService.cargarImagen(recRefFinal.getImagenRuta(), 96, 72);
        imagenService.renderPreviewEnMarco(boxFotoRef, optImgRef.orElse(null), 96, 72,
                optImgRef.isPresent() ? "" : "Sin foto", false);
        if (optImgRef.isPresent()) {
            boxFotoRef.getStyleClass().add("image-preview-clickable");
            boxFotoRef.setOnMouseClicked(e -> imagenService.mostrarVisorElegante(recRefFinal));
        }

        Label lblObsPrevias = new Label(det.getObservacionesEntrega() == null || det.getObservacionesEntrega().isBlank()
                ? "Entrega previa (" + UiUtil.formatEnum(det.getEstadoFisicoEntrega()) + "): sin daños ni observaciones."
                : "Entrega previa (" + UiUtil.formatEnum(det.getEstadoFisicoEntrega()) + "): " + det.getObservacionesEntrega());
        lblObsPrevias.setWrapText(true);
        lblObsPrevias.setMaxWidth(Double.MAX_VALUE);
        lblObsPrevias.getStyleClass().add("info-banner-gold");

        VBox infoPrevio = new VBox(5, lblObsPrevias);
        if (optImgRef.isPresent()) {
            Label lblHintFoto = new Label("Referencia del catálogo para comparar (clic en la foto para ampliar).");
            lblHintFoto.getStyleClass().add("form-hint");
            infoPrevio.getChildren().add(lblHintFoto);
        }
        HBox.setHgrow(infoPrevio, Priority.ALWAYS);

        HBox headerPrevio = new HBox(12, boxFotoRef, infoPrevio);
        headerPrevio.setAlignment(Pos.CENTER_LEFT);

        Spinner<Integer> spnCantDev = new Spinner<>();
        UiUtil.configurePositiveIntSpinner(spnCantDev, 0, det.getCantidadPrestada(), det.getCantidadPrestada(), false);
        spnCantDev.setMaxWidth(Double.MAX_VALUE);
        ComboBox<String> cmbEstadoDev = new ComboBox<>(FXCollections.observableArrayList(
                "OPTIMO", "BUENO", "DESGASTE", "DANADO"));
        cmbEstadoDev.setMaxWidth(Double.MAX_VALUE);
        cmbEstadoDev.setValue(det.getEstadoFisicoEntrega());
        CheckBox chkAccDev = new CheckBox("Accesorios y componentes completos");
        chkAccDev.setSelected(true);
        TextArea txtObsDev = new TextArea();
        txtObsDev.setPromptText("Observaciones físicas al recibir el equipo...");
        txtObsDev.setPrefRowCount(2);
        UiUtil.applyMaxLength(txtObsDev, 500);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);
        grid.add(UiUtil.createField("Cantidad devuelta (de " + det.getCantidadPrestada() + ")", spnCantDev), 0, 0);
        grid.add(UiUtil.createField("Estado físico devuelto", cmbEstadoDev), 1, 0);
        grid.add(chkAccDev, 0, 1, 2, 1);
        grid.add(UiUtil.createField("Observaciones de devolución", txtObsDev), 0, 2, 2, 1);

        CheckBox chkIncidencia = new CheckBox("Reportar daño, falla/desgaste o extravío en esta devolución");
        ComboBox<String> cmbTipoInc = new ComboBox<>(FXCollections.observableArrayList(
                "DANO_FISICO", "FALLA_DESGASTE", "EXTRAVIO_PERDIDA"));
        cmbTipoInc.setMaxWidth(Double.MAX_VALUE);
        cmbTipoInc.setValue("DANO_FISICO");
        ComboBox<String> cmbSev = new ComboBox<>(FXCollections.observableArrayList("LEVE", "MODERADA", "GRAVE"));
        cmbSev.setMaxWidth(Double.MAX_VALUE);
        cmbSev.setValue("MODERADA");
        ComboBox<String> cmbAccionInv = new ComboBox<>(FXCollections.observableArrayList(
                "NINGUNA", "ENVIAR_REPARACION", "DAR_DE_BAJA"));
        cmbAccionInv.setMaxWidth(Double.MAX_VALUE);
        cmbAccionInv.setValue("ENVIAR_REPARACION");
        ComboBox<String> cmbResolucion = new ComboBox<>(FXCollections.observableArrayList(
                "REPOSICION", "PAGO", "REPARACION_INTERNA", "NINGUNA"));
        cmbResolucion.setMaxWidth(Double.MAX_VALUE);
        cmbResolucion.setValue("REPOSICION");
        TextField txtMonto = new TextField();
        txtMonto.setPromptText("Ej. 450.00");
        UiUtil.applyDecimalLimit(txtMonto, 7, 2);
        TextArea txtDescInc = new TextArea();
        txtDescInc.setPromptText("Detalle del daño, falla o componente extraviado...");
        txtDescInc.setPrefRowCount(2);
        UiUtil.applyMaxLength(txtDescInc, 420);

        GridPane gridInc = new GridPane();
        gridInc.setHgap(12);
        gridInc.setVgap(8);
        gridInc.getColumnConstraints().addAll(c1, c2);
        gridInc.add(UiUtil.createField("Tipo de incidencia", cmbTipoInc), 0, 0);
        gridInc.add(UiUtil.createField("Severidad", cmbSev), 1, 0);
        gridInc.add(UiUtil.createField("Acción en inventario", cmbAccionInv), 0, 1);
        gridInc.add(UiUtil.createField("Resolución requerida", cmbResolucion), 1, 1);
        gridInc.add(UiUtil.createField("Monto estimado (L)", txtMonto), 0, 2);
        gridInc.add(UiUtil.createField("Descripción de la incidencia *", txtDescInc), 0, 3, 2, 1);

        ImagenRecursoService.EvidencePicker evidencePicker = imagenService.createEvidencePicker(dialog);
        VBox panelInc = new VBox(10, gridInc, evidencePicker.container());
        panelInc.managedProperty().bind(panelInc.visibleProperty());
        panelInc.visibleProperty().bind(chkIncidencia.selectedProperty());
        chkIncidencia.selectedProperty().addListener((o, ov, nv) -> UiUtil.resizeDialogToScene(dialog));

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox content = new VBox(12,
                headerPrevio,
                UiUtil.createSectionCard("1", "Verificación de Devolución", grid),
                UiUtil.createSectionCard("!", "Incidencia (opcional)", chkIncidencia, panelInc),
                lblErr
        );
        content.setPadding(new Insets(14));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(670);
        scroll.setPrefViewportHeight(540);
        dialog.getDialogPane().setContent(scroll);

        UiUtil.styleDialog(dialog, "Registrar Devolución Física",
                det.getNumeroInventario() + " — " + det.getRecursoNombre(), btnConfirmar);

        UiUtil.installAutoClearError(txtDescInc, txtMonto);
        UiUtil.attachValidation(dialog, btnConfirmar, () -> {
            UiUtil.clearFieldErrors(txtDescInc, txtMonto);
            List<String> errs = new ArrayList<>();
            if (spnCantDev.getValue() == 0 && !chkIncidencia.isSelected()) {
                errs.add("Si la cantidad devuelta es 0, debe reportar una incidencia (extravío o daño) para documentar el faltante.");
            }
            if (chkIncidencia.isSelected()) {
                if (ValidationUtil.isBlank(txtDescInc.getText())) {
                    UiUtil.markFieldError(txtDescInc, true);
                    errs.add("Describa la incidencia detectada al momento de la devolución.");
                }
                try {
                    BigDecimal monto = ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText());
                    if ("PAGO".equals(cmbResolucion.getValue()) && (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)) {
                        UiUtil.markFieldError(txtMonto, true);
                        errs.add("Para la resolución 'Pago / cobro' ingrese un monto estimado mayor que cero.");
                    }
                } catch (IllegalArgumentException ex) {
                    UiUtil.markFieldError(txtMonto, true);
                    errs.add(ex.getMessage());
                }
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnConfirmar) {
            try {
                BigDecimal monto = chkIncidencia.isSelected()
                        ? ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText())
                        : null;
                String descIncidenciaFinal = ValidationUtil.safeTrim(txtDescInc.getText());
                File archivoEv = chkIncidencia.isSelected() ? evidencePicker.getSelectedFile() : null;
                if (archivoEv != null) {
                    try {
                        String rutaEv = imagenService.guardarEvidenciaLocal(archivoEv, det.getNumeroInventario());
                        descIncidenciaFinal = imagenService.adjuntarRutaEvidencia(descIncidenciaFinal, rutaEv);
                    } catch (IOException ioEx) {
                        AlertUtil.error("Error al guardar evidencia", ioEx.getMessage());
                        return;
                    }
                }
                prestamoDAO.devolverItem(
                        det.getIdDetalle(),
                        SessionManager.getCurrentCustodio().getIdCustodio(),
                        spnCantDev.getValue(),
                        cmbEstadoDev.getValue(),
                        chkAccDev.isSelected(),
                        ValidationUtil.safeTrim(txtObsDev.getText()),
                        chkIncidencia.isSelected(),
                        cmbTipoInc.getValue(),
                        cmbSev.getValue(),
                        descIncidenciaFinal,
                        cmbAccionInv.getValue(),
                        cmbResolucion.getValue(),
                        monto
                );
                handleBuscar();
                AlertUtil.success("Devolución Registrada",
                        "¡Devolución registrada exitosamente!",
                        "Recurso: " + det.getNumeroInventario() + " — " + det.getRecursoNombre()
                                + "\nCantidad devuelta: " + spnCantDev.getValue()
                                + (chkIncidencia.isSelected()
                                ? "\nSe registró la incidencia asociada" + (archivoEv != null ? " con fotografía de evidencia." : " en el historial.")
                                : "\nEl stock disponible ha sido actualizado."));
            } catch (SQLException ex) {
                AlertUtil.error("Error al procesar devolución", ex.getMessage());
            }
        }
    }
}
