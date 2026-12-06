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

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrestamosController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbEstadoFiltro;
    @FXML private Button btnNuevoPrestamo;
    @FXML private Button btnComprobanteHtml;
    @FXML private Button btnEnviarRecordatorio;
    @FXML private Button btnDevolverItem;
    @FXML private Label lblDetalleTitulo;
    @FXML private Label lblResumenPrestamos;

    @FXML private TableView<Prestamo> tblPrestamos;
    @FXML private TableColumn<Prestamo, String> colCodigo;
    @FXML private TableColumn<Prestamo, String> colEstado;
    @FXML private TableColumn<Prestamo, String> colSolicitante;
    @FXML private TableColumn<Prestamo, String> colDocenteResp;
    @FXML private TableColumn<Prestamo, String> colCustodio;
    @FXML private TableColumn<Prestamo, String> colSalida;
    @FXML private TableColumn<Prestamo, String> colLimite;
    @FXML private TableColumn<Prestamo, String> colPendientes;
    @FXML private TableColumn<Prestamo, String> colProposito;

    @FXML private TableView<DetallePrestamo> tblDetalle;
    @FXML private TableColumn<DetallePrestamo, String> colDetInventario;
    @FXML private TableColumn<DetallePrestamo, String> colDetRecurso;
    @FXML private TableColumn<DetallePrestamo, String> colDetCustodio;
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
                "TODOS", "ACTIVO", "VENCIDO", "DEVUELTO", "DEVUELTO_CON_INCIDENCIA"));
        cmbEstadoFiltro.setValue("TODOS");

        boolean puedeOperar = SessionManager.canOperateLoansAndInventory();
        btnNuevoPrestamo.setDisable(!puedeOperar);
        btnDevolverItem.setDisable(!puedeOperar);

        configurarTablas();

        txtBuscar.textProperty().addListener((o, ov, nv) -> handleBuscar());
        cmbEstadoFiltro.valueProperty().addListener((o, ov, nv) -> handleBuscar());

        tblPrestamos.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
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
        colDocenteResp.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDocenteResponsableNombre() == null ? "—" : d.getValue().getDocenteResponsableNombre()));
        colCustodio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustodioAutorizaNombre()));
        colSalida.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraSalida())));
        colLimite.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraLimite())));
        colPendientes.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getItemsPendientes() + " / " + d.getValue().getTotalItems()));
        colProposito.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProposito()));

        colDetInventario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colDetRecurso.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRecursoNombre()));
        colDetCustodio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustodioRecursoNombre()));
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
        List<UsuarioSolicitante> docentes;
        List<Recurso> recursosDisponibles;
        try {
            solicitantes = usuarioDAO.listar("", "TODOS", true);
            docentes = usuarioDAO.listar("", "DOCENTE", true);
            recursosDisponibles = recursoDAO.listar(
                    "", 0, SessionManager.getCustodioFilterId(), "DISPONIBLE", true);
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudieron cargar los catálogos para préstamo: " + ex.getMessage());
            return;
        }

        if (recursosDisponibles.isEmpty()) {
            AlertUtil.warning("Sin stock disponible", "No hay recursos disponibles bajo su custodia en este momento.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Préstamo Multi-Ítem");
        ButtonType btnRegistrar = new ButtonType("Autorizar y Registrar Préstamo", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnRegistrar, ButtonType.CANCEL);

        // --- Paso 1: Solicitante y Respaldo ---
        ComboBox<UsuarioSolicitante> cmbSolicitante = new ComboBox<>(FXCollections.observableArrayList(solicitantes));
        cmbSolicitante.setMaxWidth(Double.MAX_VALUE);
        cmbSolicitante.setPromptText("Seleccione estudiante o docente...");

        Label lblElegibilidadTitulo = new Label("Verificación automática de elegibilidad");
        lblElegibilidadTitulo.getStyleClass().add("form-label");
        Label lblElegibilidad = new Label("Seleccione un solicitante para verificar préstamos vencidos, incidencias abiertas y si requiere respaldo docente.");
        lblElegibilidad.getStyleClass().add("form-hint");
        lblElegibilidad.setWrapText(true);
        VBox boxElegibilidad = new VBox(4, lblElegibilidadTitulo, lblElegibilidad);
        boxElegibilidad.getStyleClass().add("form-card");
        boxElegibilidad.setPadding(new Insets(10, 12, 10, 12));

        ComboBox<UsuarioSolicitante> cmbDocenteResp = new ComboBox<>(FXCollections.observableArrayList(docentes));
        cmbDocenteResp.setMaxWidth(Double.MAX_VALUE);
        cmbDocenteResp.setPromptText("Solo si el estudiante es de otra carrera");
        cmbDocenteResp.setDisable(true);

        CheckBox chkOverride = new CheckBox("Autorizar excepción por Jefatura pese a vencidos o incidencias pendientes");
        chkOverride.setVisible(SessionManager.isJefe());
        chkOverride.setManaged(SessionManager.isJefe());

        final boolean[] requiereDocente = {false};

        cmbSolicitante.valueProperty().addListener((obs, oldV, sel) -> {
            if (sel == null) return;
            try {
                Optional<ElegibilidadUsuario> opt = usuarioDAO.verificarElegibilidad(sel.getIdUsuario());
                if (opt.isEmpty()) return;
                ElegibilidadUsuario el = opt.get();
                requiereDocente[0] = el.isRequiereDocenteResponsable();
                cmbDocenteResp.setDisable(!requiereDocente[0]);
                if (!requiereDocente[0]) {
                    cmbDocenteResp.setValue(null);
                }

                boolean bloqueado = el.getPrestamosVencidos() > 0 || el.getIncidenciasAbiertas() > 0 || !el.isActivo();
                boxElegibilidad.getStyleClass().removeAll("form-card", "block-alert-card", "docente-alert-card");
                lblElegibilidadTitulo.getStyleClass().removeAll("form-label", "block-alert-title", "docente-alert-title", "status-ok");
                lblElegibilidad.getStyleClass().removeAll("form-hint", "block-alert-body", "docente-alert-body");

                if (bloqueado) {
                    boxElegibilidad.getStyleClass().add("block-alert-card");
                    lblElegibilidadTitulo.getStyleClass().add("block-alert-title");
                    lblElegibilidad.getStyleClass().add("block-alert-body");
                    lblElegibilidadTitulo.setText("PRÉSTAMO BLOQUEADO POR REGLA DE NEGOCIO");
                    lblElegibilidad.setText("Carrera: " + el.getCarreraNombre()
                            + " · Vencidos: " + el.getPrestamosVencidos()
                            + " · Incidencias abiertas: " + el.getIncidenciasAbiertas()
                            + ".\nEl sistema bloqueará nuevos retiros hasta resolver lo pendiente (solo Jefatura de Laboratorio puede autorizar excepción)."
                            + (el.isRequiereDocenteResponsable() ? "\nAdemás requiere Docente Responsable obligatorio." : ""));
                } else if (el.isRequiereDocenteResponsable()) {
                    boxElegibilidad.getStyleClass().add("docente-alert-card");
                    lblElegibilidadTitulo.getStyleClass().add("docente-alert-title");
                    lblElegibilidad.getStyleClass().add("docente-alert-body");
                    lblElegibilidadTitulo.setText("ESTUDIANTE DE OTRA CARRERA — DOCENTE RESPONSABLE OBLIGATORIO");
                    lblElegibilidad.setText("Carrera: " + el.getCarreraNombre()
                            + " · Sin bloqueos (activos: " + el.getPrestamosActivos() + "). "
                            + "El préstamo quedará bajo la responsabilidad directa del docente seleccionado.");
                } else {
                    boxElegibilidad.getStyleClass().add("form-card");
                    lblElegibilidadTitulo.getStyleClass().add("status-ok");
                    lblElegibilidad.getStyleClass().add("form-hint");
                    lblElegibilidadTitulo.setText("SOLICITANTE HABILITADO PARA PRÉSTAMO");
                    lblElegibilidad.setText("Carrera: " + el.getCarreraNombre()
                            + " · Sin vencidos ni incidencias pendientes (activos: " + el.getPrestamosActivos() + ").");
                }
                UiUtil.resizeDialogToScene(dialog);
            } catch (SQLException ex) {
                lblElegibilidad.setText("Error al verificar elegibilidad: " + ex.getMessage());
            }
        });

        GridPane grid1 = new GridPane();
        grid1.setHgap(12);
        grid1.setVgap(8);
        ColumnConstraints c50a = new ColumnConstraints();
        c50a.setPercentWidth(50);
        c50a.setHgrow(Priority.ALWAYS);
        ColumnConstraints c50b = new ColumnConstraints();
        c50b.setPercentWidth(50);
        c50b.setHgrow(Priority.ALWAYS);
        grid1.getColumnConstraints().addAll(c50a, c50b);
        grid1.add(UiUtil.createField("Solicitante *", cmbSolicitante), 0, 0);
        grid1.add(UiUtil.createField("Docente Responsable", cmbDocenteResp), 1, 0);

        VBox card1 = UiUtil.createSectionCard("1", "Solicitante y Respaldo Académico",
                grid1, boxElegibilidad, chkOverride);

        // --- Paso 2: Horario ágil y Propósito ---
        LocalDateTime ahora = LocalDateTime.now();
        DatePicker dpSalida = new DatePicker(ahora.toLocalDate());
        TextField txtHoraSalida = new TextField(ahora.format(DateTimeUtil.TIME_HM));
        txtHoraSalida.setPrefWidth(74);
        DatePicker dpLimite = new DatePicker(ahora.toLocalDate());
        TextField txtHoraLimite = new TextField(ahora.plusHours(3).format(DateTimeUtil.TIME_HM));
        txtHoraLimite.setPrefWidth(74);

        CheckBox chkMultidia = new CheckBox("Excepción fuera de reglamento (varios días)");
        TextField txtJustificacion = new TextField();
        txtJustificacion.setPromptText("Justificación obligatoria para préstamo de varios días");
        VBox boxJustif = UiUtil.createField("Justificación multi-día *", txtJustificacion);
        boxJustif.managedProperty().bind(boxJustif.visibleProperty());
        boxJustif.visibleProperty().bind(chkMultidia.selectedProperty());
        chkMultidia.selectedProperty().addListener((o, ov, nv) -> UiUtil.resizeDialogToScene(dialog));

        Button chip2h = new Button("+2 horas");
        chip2h.getStyleClass().add("chip-button");
        chip2h.setOnAction(e -> {
            LocalDateTime fin = LocalDateTime.now().plusHours(2);
            dpLimite.setValue(fin.toLocalDate());
            txtHoraLimite.setText(fin.format(DateTimeUtil.TIME_HM));
            chkMultidia.setSelected(false);
        });
        Button chip3h = new Button("+3 horas");
        chip3h.getStyleClass().add("chip-button");
        chip3h.setOnAction(e -> {
            LocalDateTime fin = LocalDateTime.now().plusHours(3);
            dpLimite.setValue(fin.toLocalDate());
            txtHoraLimite.setText(fin.format(DateTimeUtil.TIME_HM));
            chkMultidia.setSelected(false);
        });
        Button chipJornada = new Button("Hoy 18:00");
        chipJornada.getStyleClass().add("chip-button");
        chipJornada.setOnAction(e -> {
            dpLimite.setValue(dpSalida.getValue());
            txtHoraLimite.setText("18:00");
            chkMultidia.setSelected(false);
        });
        Button chipFinde = new Button("Multi-día (+2 días)");
        chipFinde.getStyleClass().add("chip-button");
        chipFinde.setOnAction(e -> {
            LocalDateTime fin = LocalDateTime.now().plusDays(2);
            dpLimite.setValue(fin.toLocalDate());
            txtHoraLimite.setText("10:00");
            chkMultidia.setSelected(true);
        });

        HBox chipsHorario = new HBox(8, new Label("Duración rápida:"), chip2h, chip3h, chipJornada, chipFinde);
        chipsHorario.setAlignment(Pos.CENTER_LEFT);

        TextField txtProposito = new TextField();
        txtProposito.setPromptText("Ej. Práctica de Redes II, presentación de proyecto...");
        TextField txtObsGen = new TextField();
        txtObsGen.setPromptText("Notas adicionales opcionales");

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

        // --- Paso 3: Carrito Multi-Ítem ---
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

        Spinner<Integer> spnCant = new Spinner<>(1, 100, 1);
        spnCant.setPrefWidth(72);
        ComboBox<String> cmbEstadoEntrega = new ComboBox<>(FXCollections.observableArrayList("OPTIMO", "BUENO", "DESGASTE"));
        cmbEstadoEntrega.setValue("OPTIMO");
        CheckBox chkAccEntrega = new CheckBox("Accesorios OK");
        chkAccEntrega.setSelected(true);
        TextField txtObsEntrega = new TextField();
        txtObsEntrega.setPromptText("Golpes previos / estado al entregar");
        HBox.setHgrow(txtObsEntrega, Priority.ALWAYS);

        StackPane boxMiniFoto = new StackPane();
        boxMiniFoto.getStyleClass().addAll("image-preview-frame", "image-preview-clickable");
        boxMiniFoto.managedProperty().bind(boxMiniFoto.visibleProperty());
        boxMiniFoto.setVisible(false);
        boxMiniFoto.setOnMouseClicked(e -> imagenService.mostrarVisorElegante(cmbRecurso.getValue()));

        cmbRecurso.valueProperty().addListener((o, ov, nr) -> {
            if (nr != null) {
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

        CheckBox chkEnviarCorreo = new CheckBox("Enviar comprobante por correo HTML");
        chkEnviarCorreo.setSelected(true);
        CheckBox chkAbrirHtml = new CheckBox("Abrir comprobante imprimible en navegador");

        HBox rowOpcionesPost = new HBox(14, btnQuitarItem, chkEnviarCorreo, chkAbrirHtml);
        rowOpcionesPost.setAlignment(Pos.CENTER_LEFT);

        VBox card3 = UiUtil.createSectionCard("3", "Recursos y Verificación Física Previa",
                rowSelectRec, rowVerif, tblCarrito, rowOpcionesPost);

        VBox body = new VBox(12, card1, card2, card3, lblErr);
        body.setPadding(new Insets(14));

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(830);
        scroll.setPrefViewportHeight(570);
        dialog.getDialogPane().setContent(scroll);

        UiUtil.styleDialog(dialog, "Registrar Préstamo Multi-Ítem",
                "Custodio autorizador: " + SessionManager.getCurrentCustodio().getNombreCompleto(),
                btnRegistrar);

        UiUtil.attachValidation(dialog, btnRegistrar, () -> {
            if (cmbSolicitante.getValue() == null) {
                return "Seleccione el usuario solicitante.";
            }
            if (requiereDocente[0] && cmbDocenteResp.getValue() == null) {
                return "Estudiante de otra carrera: debe asignar obligatoriamente un docente responsable.";
            }
            LocalTime horaSal = DateTimeUtil.parseTime(txtHoraSalida.getText());
            LocalTime horaLim = DateTimeUtil.parseTime(txtHoraLimite.getText());
            if (dpSalida.getValue() == null || dpLimite.getValue() == null || horaSal == null || horaLim == null) {
                return "Verifique fechas y formato de hora HH:mm (ejemplo 14:30).";
            }
            if (chkMultidia.isSelected() && ValidationUtil.isBlank(txtJustificacion.getText())) {
                return "Indique la justificación para el préstamo multi-día.";
            }
            if (ValidationUtil.isBlank(txtProposito.getText())) {
                return "Especifique el propósito o práctica del préstamo.";
            }
            if (carrito.isEmpty()) {
                return "Agregue al menos un recurso en la sección 3.";
            }
            return null;
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnRegistrar) {
            LocalDateTime dtSalida = LocalDateTime.of(dpSalida.getValue(), DateTimeUtil.parseTime(txtHoraSalida.getText()));
            LocalDateTime dtLimite = LocalDateTime.of(dpLimite.getValue(), DateTimeUtil.parseTime(txtHoraLimite.getText()));

            try {
                String codigo = prestamoDAO.registrarPrestamoCompleto(
                        cmbSolicitante.getValue().getIdUsuario(),
                        cmbDocenteResp.getValue() != null ? cmbDocenteResp.getValue().getIdUsuario() : null,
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
                UiUtil.showToast("Préstamo " + codigo + " autorizado correctamente.", UiUtil.ToastType.SUCCESS);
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
                notificacionService.getHtmlService().guardarYAbrirEnNavegador("comprobante_" + codigo, html);
            }
            if (enviarCorreo) {
                notificacionService.notificarNuevoPrestamo(creado, dets, res -> {
                    if (res.esExitoso()) {
                        UiUtil.showToast(res.mensaje(), UiUtil.ToastType.INFO);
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
    private void handleComprobanteHtml() {
        Prestamo sel = tblPrestamos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione un préstamo de la tabla superior para generar su comprobante HTML.");
            return;
        }
        try {
            List<DetallePrestamo> dets = prestamoDAO.listarDetalle(sel.getIdPrestamo());
            String html = notificacionService.getHtmlService().renderComprobantePrestamo(sel, dets);
            notificacionService.getHtmlService().guardarYAbrirEnNavegador("comprobante_" + sel.getCodigoPrestamo(), html);
            UiUtil.showToast("Comprobante HTML abierto para " + sel.getCodigoPrestamo(), UiUtil.ToastType.SUCCESS);
        } catch (SQLException | IOException ex) {
            AlertUtil.error("Error al generar HTML", ex.getMessage());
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
            UiUtil.showToast("Preparando recordatorio HTML...", UiUtil.ToastType.INFO);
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
    private void handleDevolverItem() {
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

        Label lblObsPrevias = new Label(det.getObservacionesEntrega() == null || det.getObservacionesEntrega().isBlank()
                ? "Entrega previa (" + UiUtil.formatEnum(det.getEstadoFisicoEntrega()) + "): sin daños ni observaciones."
                : "Entrega previa (" + UiUtil.formatEnum(det.getEstadoFisicoEntrega()) + "): " + det.getObservacionesEntrega());
        lblObsPrevias.setWrapText(true);
        lblObsPrevias.setMaxWidth(Double.MAX_VALUE);
        lblObsPrevias.getStyleClass().add("info-banner-gold");

        Spinner<Integer> spnCantDev = new Spinner<>(0, det.getCantidadPrestada(), det.getCantidadPrestada());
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
        TextArea txtDescInc = new TextArea();
        txtDescInc.setPromptText("Detalle del daño, falla o componente extraviado...");
        txtDescInc.setPrefRowCount(2);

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

        VBox panelInc = new VBox(8, gridInc);
        panelInc.managedProperty().bind(panelInc.visibleProperty());
        panelInc.visibleProperty().bind(chkIncidencia.selectedProperty());
        chkIncidencia.selectedProperty().addListener((o, ov, nv) -> UiUtil.resizeDialogToScene(dialog));

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox content = new VBox(12,
                lblObsPrevias,
                UiUtil.createSectionCard("1", "Verificación de Devolución", grid),
                UiUtil.createSectionCard("!", "Incidencia (opcional)", chkIncidencia, panelInc),
                lblErr
        );
        content.setPadding(new Insets(14));
        content.setPrefWidth(640);
        dialog.getDialogPane().setContent(content);

        UiUtil.styleDialog(dialog, "Registrar Devolución Física",
                det.getNumeroInventario() + " — " + det.getRecursoNombre(), btnConfirmar);

        UiUtil.attachValidation(dialog, btnConfirmar, () -> {
            if (chkIncidencia.isSelected()) {
                if (ValidationUtil.isBlank(txtDescInc.getText())) {
                    return "Describa la incidencia detectada al momento de la devolución.";
                }
                try {
                    ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText());
                } catch (IllegalArgumentException ex) {
                    return ex.getMessage();
                }
            }
            return null;
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnConfirmar) {
            try {
                BigDecimal monto = chkIncidencia.isSelected()
                        ? ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText())
                        : null;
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
                        ValidationUtil.safeTrim(txtDescInc.getText()),
                        cmbAccionInv.getValue(),
                        cmbResolucion.getValue(),
                        monto
                );
                handleBuscar();
                UiUtil.showToast("Devolución procesada para " + det.getNumeroInventario() + ".", UiUtil.ToastType.SUCCESS);
            } catch (SQLException ex) {
                AlertUtil.error("Error al procesar devolución", ex.getMessage());
            }
        }
    }
}
