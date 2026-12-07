package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.dao.CatalogoDAO;
import hn.unah.choluteca.lab.dao.IncidenciaDAO;
import hn.unah.choluteca.lab.dao.PrestamoDAO;
import hn.unah.choluteca.lab.dao.RecursoDAO;
import hn.unah.choluteca.lab.dao.ReporteDAO;
import hn.unah.choluteca.lab.dao.UsuarioDAO;
import hn.unah.choluteca.lab.model.AuditoriaInventario;
import hn.unah.choluteca.lab.model.Carrera;
import hn.unah.choluteca.lab.model.CategoriaRecurso;
import hn.unah.choluteca.lab.model.DetallePrestamo;
import hn.unah.choluteca.lab.model.Incidencia;
import hn.unah.choluteca.lab.model.Prestamo;
import hn.unah.choluteca.lab.model.Recurso;
import hn.unah.choluteca.lab.model.ReporteAuditoriaItem;
import hn.unah.choluteca.lab.model.ReportePrestamoActivo;
import hn.unah.choluteca.lab.model.UsuarioSolicitante;
import hn.unah.choluteca.lab.service.HtmlTemplateService;
import hn.unah.choluteca.lab.service.ImagenRecursoService;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.ExcelExporter;
import hn.unah.choluteca.lab.util.SessionManager;
import hn.unah.choluteca.lab.util.UiUtil;
import hn.unah.choluteca.lab.util.ValidationUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ReportesController {

    private record TopEquipoRow(
            String numeroInventario,
            String nombre,
            String categoria,
            int vecesPrestado,
            int totalUnidades,
            String estadoOperativo
    ) {}

    private record CarreraStatRow(
            String carrera,
            int estudiantes,
            int prestamos,
            int activos,
            int vencidos,
            int incidencias
    ) {}

    private record VidaUtilRow(
            String prioridad,
            String numeroInventario,
            String nombre,
            String categoria,
            LocalDate fechaAdquisicion,
            String usoTexto,
            String porcentajeTexto,
            int porcentajeOrden,
            String estadoFisico,
            String estadoOperativo,
            String ubicacion
    ) {}

    @FXML private TabPane rootTabPane;

    // Tab 1: Resumen y Métricas
    @FXML private Label lblKpiDispValor;
    @FXML private Label lblKpiDispSub;
    @FXML private Label lblKpiCumplValor;
    @FXML private Label lblKpiCumplSub;
    @FXML private Label lblKpiCostosValor;
    @FXML private Label lblKpiCostosSub;
    @FXML private Label lblKpiVidaValor;
    @FXML private Label lblKpiVidaSub;

    @FXML private TableView<TopEquipoRow> tblTopEquipos;
    @FXML private TableColumn<TopEquipoRow, String> colTopInv;
    @FXML private TableColumn<TopEquipoRow, String> colTopNombre;
    @FXML private TableColumn<TopEquipoRow, String> colTopCat;
    @FXML private TableColumn<TopEquipoRow, Integer> colTopVeces;
    @FXML private TableColumn<TopEquipoRow, Integer> colTopUnidades;
    @FXML private TableColumn<TopEquipoRow, String> colTopEstado;

    @FXML private TableView<CarreraStatRow> tblPorCarrera;
    @FXML private TableColumn<CarreraStatRow, String> colCarNombre;
    @FXML private TableColumn<CarreraStatRow, Integer> colCarEstudiantes;
    @FXML private TableColumn<CarreraStatRow, Integer> colCarPrestamos;
    @FXML private TableColumn<CarreraStatRow, Integer> colCarActivos;
    @FXML private TableColumn<CarreraStatRow, Integer> colCarVencidos;
    @FXML private TableColumn<CarreraStatRow, Integer> colCarInc;

    // Tab 2: Disponibilidad
    @FXML private ComboBox<CategoriaRecurso> cmbDispCategoria;
    @FXML private TextField txtDispBuscar;
    @FXML private Label lblDispResumen;
    @FXML private TableView<Recurso> tblDisponibilidad;
    @FXML private TableColumn<Recurso, String> colDispInv;
    @FXML private TableColumn<Recurso, String> colDispNombre;
    @FXML private TableColumn<Recurso, String> colDispCat;
    @FXML private TableColumn<Recurso, String> colDispArea;
    @FXML private TableColumn<Recurso, String> colDispStock;
    @FXML private TableColumn<Recurso, String> colDispFisico;
    @FXML private TableColumn<Recurso, String> colDispEstado;

    // Tab 3: Quién tiene cada equipo
    @FXML private CheckBox chkSoloVencidos;
    @FXML private Label lblQtResumen;
    @FXML private TableView<ReportePrestamoActivo> tblQuienTiene;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtCodigo;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtEstado;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtInv;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtRecurso;
    @FXML private TableColumn<ReportePrestamoActivo, Integer> colQtCant;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtSolicitante;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtIdSolicitante;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtCarrera;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtLimite;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtRetraso;

    // Tab 4: Historial de préstamos e incidencias / costos
    @FXML private ComboBox<String> cmbHistPrestEstado;
    @FXML private Label lblHistPrestResumen;
    @FXML private TableView<Prestamo> tblHistPrestamos;
    @FXML private TableColumn<Prestamo, String> colHpCodigo;
    @FXML private TableColumn<Prestamo, String> colHpEstado;
    @FXML private TableColumn<Prestamo, String> colHpEstudiante;
    @FXML private TableColumn<Prestamo, String> colHpCuenta;
    @FXML private TableColumn<Prestamo, String> colHpSalida;
    @FXML private TableColumn<Prestamo, String> colHpLimite;
    @FXML private TableColumn<Prestamo, String> colHpDevReal;
    @FXML private TableColumn<Prestamo, Integer> colHpItems;
    @FXML private TableColumn<Prestamo, String> colHpProposito;

    @FXML private ComboBox<String> cmbIncReporteEstado;
    @FXML private Label lblIncReporteResumen;
    @FXML private TableView<Incidencia> tblIncReporte;
    @FXML private TableColumn<Incidencia, Integer> colIrId;
    @FXML private TableColumn<Incidencia, String> colIrEstado;
    @FXML private TableColumn<Incidencia, String> colIrTipo;
    @FXML private TableColumn<Incidencia, String> colIrSev;
    @FXML private TableColumn<Incidencia, String> colIrRecurso;
    @FXML private TableColumn<Incidencia, String> colIrResponsable;
    @FXML private TableColumn<Incidencia, String> colIrResol;
    @FXML private TableColumn<Incidencia, String> colIrMonto;
    @FXML private TableColumn<Incidencia, String> colIrFecha;
    @FXML private TableColumn<Incidencia, String> colIrDesc;

    // Tab 5: Vida Útil y Taller
    @FXML private ComboBox<String> cmbVidaFiltro;
    @FXML private Label lblVidaResumen;
    @FXML private TableView<VidaUtilRow> tblVidaUtil;
    @FXML private TableColumn<VidaUtilRow, String> colVidaPrioridad;
    @FXML private TableColumn<VidaUtilRow, String> colVidaInv;
    @FXML private TableColumn<VidaUtilRow, String> colVidaNombre;
    @FXML private TableColumn<VidaUtilRow, String> colVidaCat;
    @FXML private TableColumn<VidaUtilRow, String> colVidaAdq;
    @FXML private TableColumn<VidaUtilRow, String> colVidaUso;
    @FXML private TableColumn<VidaUtilRow, String> colVidaPct;
    @FXML private TableColumn<VidaUtilRow, String> colVidaFisico;
    @FXML private TableColumn<VidaUtilRow, String> colVidaOperativo;
    @FXML private TableColumn<VidaUtilRow, String> colVidaUbic;

    // Tab 6: Auditoría Física
    @FXML private ComboBox<String> cmbAudEstado;
    @FXML private TableView<ReporteAuditoriaItem> tblAuditoria;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudInv;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudNombre;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudCat;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudCant;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudFisico;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudOperativo;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudUso;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudUbicacion;

    // Tab 7: Actas de Auditoría
    @FXML private TableView<AuditoriaInventario> tblHistAuditorias;
    @FXML private TableColumn<AuditoriaInventario, String> colHaCodigo;
    @FXML private TableColumn<AuditoriaInventario, String> colHaFecha;
    @FXML private TableColumn<AuditoriaInventario, String> colHaAuditor;
    @FXML private TableColumn<AuditoriaInventario, String> colHaComision;
    @FXML private TableColumn<AuditoriaInventario, Integer> colHaTotal;
    @FXML private TableColumn<AuditoriaInventario, Integer> colHaNovedades;
    @FXML private TableColumn<AuditoriaInventario, String> colHaObs;

    private final ReporteDAO reporteDAO = new ReporteDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final RecursoDAO recursoDAO = new RecursoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final IncidenciaDAO incidenciaDAO = new IncidenciaDAO();
    private final HtmlTemplateService htmlService = new HtmlTemplateService();
    private final ImagenRecursoService imagenService = new ImagenRecursoService();

    private static final String FILTRO_VIDA_RIESGO = "Solo en riesgo / taller / baja";
    private static final String FILTRO_VIDA_TODOS = "Todos los recursos";
    private List<Recurso> disponibilidadBase = new ArrayList<>();

    @FXML
    public void initialize() {
        configurarIconosEsteticos();
        cargarFiltros();
        configurarTablas();
        configurarListeners();
        cargarTodoReportes();
    }

    private void configurarIconosEsteticos() {
        String[] tabIconPaths = {
                "M5 9.2h3V19H5zM10.6 5h2.8v14h-2.8zm5.6 8H19v6h-2.8z",
                "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-9 14l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z",
                "M19 3h-4.18C14.4 1.84 13.3 1 12 1c-1.3 0-2.4.84-2.82 2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm0 4c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm6 12H6v-1.4c0-2 4-3.1 6-3.1s6 1.1 6 3.1V19z",
                "M13 3a9 9 0 0 0-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42A8.954 8.954 0 0 0 13 21a9 9 0 0 0 0-18zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z",
                "M22.7 19l-9.1-9.1c.9-2.3.4-5-1.5-6.9-2-2-5-2.4-7.4-1.3L9 6 6 9 1.6 4.7C.4 7.1.9 10.1 2.9 12.1c1.9 1.9 4.6 2.4 6.9 1.5l9.1 9.1c.4.4 1 .4 1.4 0l2.3-2.3c.5-.4.5-1.1.1-1.4z",
                "M14 10H2v2h12v-2zm0-4H2v2h12V6zM2 16h8v-2H2v2zm19.5-4.5L23 13l-6.99 7-4.51-4.5L13 14l3.01 3 5.49-5.5z",
                "M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z"
        };
        List<Tab> tabs = rootTabPane.getTabs();
        for (int i = 0; i < tabs.size(); i++) {
            Tab tab = tabs.get(i);
            if (i < tabIconPaths.length && tab.getGraphic() == null) {
                tab.setGraphic(UiUtil.createButtonIcon(tabIconPaths[i], 0.56, "tab-icon"));
            }
            decorarBotonesReportes(tab.getContent());
        }
    }

    private void decorarBotonesReportes(Node node) {
        if (node == null) {
            return;
        }
        if (node instanceof Button btn) {
            if (btn.getGraphic() == null) {
                String texto = btn.getText() == null ? "" : btn.getText().trim();
                String iconPath = switch (texto) {
                    case "Imprimir" -> "M19 8H5c-1.66 0-3 1.34-3 3v6h4v4h12v-4h4v-6c0-1.66-1.34-3-3-3zm-3 11H8v-5h8v5zm3-7c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm-1-9H6v4h12V3z";
                    case "Guardar PDF" -> "M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm-2 16l-4-4h2.5v-3h3v3H16l-4 4zm1-9V3.5L18.5 9H13z";
                    case "Exportar CSV", "Exportar Excel" -> "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-2h2v2zm0-4H7v-2h2v2zm0-4H7V7h2v2zm8 8h-6v-2h6v2zm0-4h-6v-2h6v2zm0-4h-6V7h6v2z";
                    case "Actualizar Métricas", "Actualizar" -> "M17.65 6.35A7.958 7.958 0 0 0 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z";
                    case "Registrar Levantamiento" -> "M19 3h-4.18C14.4 1.84 13.3 1 12 1c-1.3 0-2.4.84-2.82 2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm-2 14l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z";
                    default -> null;
                };
                if (iconPath != null) {
                    btn.setGraphic(UiUtil.createButtonIcon(iconPath, 0.58, "btn-icon"));
                    btn.setGraphicTextGap(6);
                }
            }
            return;
        }
        if (node instanceof SplitPane sp) {
            for (Node item : sp.getItems()) {
                decorarBotonesReportes(item);
            }
            return;
        }
        if (node instanceof ScrollPane scr) {
            decorarBotonesReportes(scr.getContent());
            return;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                decorarBotonesReportes(child);
            }
        }
    }

    @FXML
    private void cargarTodoReportes() {
        cargarResumenYEstadisticas();
        cargarDisponibilidad();
        cargarQuienTiene();
        cargarHistorialPrestamos();
        cargarIncidenciasReporte();
        cargarVidaUtil();
        cargarAuditoria();
        cargarHistorialAuditorias();
    }

    private void cargarFiltros() {
        cmbAudEstado.setItems(FXCollections.observableArrayList(
                "TODOS", "DISPONIBLE", "PRESTADO", "EN_REPARACION", "DADO_DE_BAJA"));
        UiUtil.applyEnumDisplay(cmbAudEstado);
        cmbAudEstado.setValue("TODOS");

        cmbHistPrestEstado.setItems(FXCollections.observableArrayList(
                "TODOS", "ACTIVO", "VENCIDO", "DEVUELTO", "DEVUELTO_CON_INCIDENCIA", "CANCELADO"));
        UiUtil.applyEnumDisplay(cmbHistPrestEstado);
        cmbHistPrestEstado.setValue("TODOS");

        cmbIncReporteEstado.setItems(FXCollections.observableArrayList(
                "TODOS", "ABIERTA", "EN_SEGUIMIENTO", "RESUELTA"));
        UiUtil.applyEnumDisplay(cmbIncReporteEstado);
        cmbIncReporteEstado.setValue("TODOS");

        cmbVidaFiltro.setItems(FXCollections.observableArrayList(
                FILTRO_VIDA_RIESGO, FILTRO_VIDA_TODOS));
        cmbVidaFiltro.setValue(FILTRO_VIDA_RIESGO);

        CategoriaRecurso todasCat = new CategoriaRecurso(0, "Todas las categorías");
        cmbDispCategoria.getItems().clear();
        cmbDispCategoria.getItems().add(todasCat);
        cmbDispCategoria.setValue(todasCat);
        try {
            cmbDispCategoria.getItems().addAll(catalogoDAO.listarCategorias());
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudieron cargar las categorías: " + ex.getMessage());
        }
    }

    private void configurarListeners() {
        cmbDispCategoria.valueProperty().addListener((o, ov, nv) -> cargarDisponibilidad());
        txtDispBuscar.textProperty().addListener((o, ov, nv) -> filtrarDisponibilidadEnMemoria());
        chkSoloVencidos.selectedProperty().addListener((o, ov, nv) -> cargarQuienTiene());
        cmbHistPrestEstado.valueProperty().addListener((o, ov, nv) -> cargarHistorialPrestamos());
        cmbIncReporteEstado.valueProperty().addListener((o, ov, nv) -> cargarIncidenciasReporte());
        cmbVidaFiltro.valueProperty().addListener((o, ov, nv) -> cargarVidaUtil());
        cmbAudEstado.valueProperty().addListener((o, ov, nv) -> cargarAuditoria());
    }

    private void configurarTablas() {
        UiUtil.setEmptyPlaceholder(tblTopEquipos, "Aún no hay préstamos registrados para calcular ranking.");
        UiUtil.setEmptyPlaceholder(tblPorCarrera, "No hay estudiantes ni carreras registradas.");
        UiUtil.setEmptyPlaceholder(tblDisponibilidad, "No hay recursos registrados bajo este criterio.");
        UiUtil.setEmptyPlaceholder(tblQuienTiene, "No hay préstamos activos o vencidos con este filtro.");
        UiUtil.setEmptyPlaceholder(tblHistPrestamos, "No hay préstamos para el filtro seleccionado.");
        UiUtil.setEmptyPlaceholder(tblIncReporte, "No hay incidencias registradas bajo este filtro.");
        UiUtil.setEmptyPlaceholder(tblVidaUtil, "Todos los equipos operan dentro de su vida útil.");
        UiUtil.setEmptyPlaceholder(tblAuditoria, "No hay bienes para auditar con este filtro.");
        UiUtil.setEmptyPlaceholder(tblHistAuditorias, "Aún no se han registrado actas de auditoría.");

        // Tab 1: Top equipos + Carreras
        colTopInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().numeroInventario()));
        colTopNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nombre()));
        colTopCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().categoria()));
        colTopVeces.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().vecesPrestado()));
        colTopUnidades.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().totalUnidades()));
        colTopEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estadoOperativo()));
        colTopEstado.setCellFactory(UiUtil.createBadgeColumnCell());

        colCarNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().carrera()));
        colCarEstudiantes.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().estudiantes()));
        colCarPrestamos.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().prestamos()));
        colCarActivos.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().activos()));
        colCarVencidos.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().vencidos()));
        colCarInc.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().incidencias()));

        // Tab 2: Disponibilidad
        colDispInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colDispNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colDispCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoriaNombre()));
        colDispArea.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getUbicacion() != null && !d.getValue().getUbicacion().isBlank()
                        ? d.getValue().getUbicacion()
                        : d.getValue().getCustodioArea()));
        colDispStock.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCantidadDisponible() + " / " + d.getValue().getCantidadTotal()));
        colDispFisico.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoFisico()));
        colDispFisico.setCellFactory(UiUtil.createBadgeColumnCell());
        colDispEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoOperativo()));
        colDispEstado.setCellFactory(UiUtil.createBadgeColumnCell());

        // Tab 3: Quién tiene cada recurso
        colQtCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrestamo()));
        colQtEstado.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isEstaVencido() ? "VENCIDO" : "ACTIVO"));
        colQtEstado.setCellFactory(UiUtil.createBadgeColumnCell());
        colQtInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colQtRecurso.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRecursoNombre()));
        colQtCant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidadPrestada()));
        colQtSolicitante.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSolicitanteNombre()));
        colQtIdSolicitante.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSolicitanteIdentificador()));
        colQtCarrera.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSolicitanteCarrera() == null ? "—" : d.getValue().getSolicitanteCarrera()));
        colQtLimite.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraLimite())));
        colQtRetraso.setCellValueFactory(d -> new SimpleStringProperty(formatRetraso(d.getValue())));

        // Tab 4: Historial de préstamos + incidencias
        colHpCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrestamo()));
        colHpEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoPrestamo()));
        colHpEstado.setCellFactory(UiUtil.createBadgeColumnCell());
        colHpEstudiante.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSolicitanteNombre()));
        colHpCuenta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSolicitanteIdentificador()));
        colHpSalida.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraSalida())));
        colHpLimite.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraLimite())));
        colHpDevReal.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraDevolucionReal())));
        colHpItems.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getTotalItems()));
        colHpProposito.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProposito()));

        colIrId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getIdIncidencia()));
        colIrEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoIncidencia()));
        colIrEstado.setCellFactory(UiUtil.createBadgeColumnCell());
        colIrTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoIncidencia()));
        colIrTipo.setCellFactory(UiUtil.createBadgeColumnCell());
        colIrSev.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSeveridad()));
        colIrSev.setCellFactory(UiUtil.createBadgeColumnCell());
        colIrRecurso.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getNumeroInventario() + " · " + d.getValue().getRecursoNombre()));
        colIrResponsable.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getResponsableNombre() == null
                        ? "Uso / Desgaste Interno"
                        : d.getValue().getResponsableIdentificador() + " · " + d.getValue().getResponsableNombre()));
        colIrResol.setCellValueFactory(d -> new SimpleStringProperty(UiUtil.formatEnum(d.getValue().getResolucionRequerida())));
        colIrMonto.setCellValueFactory(d -> new SimpleStringProperty(formatMonto(d.getValue().getMontoEstimado())));
        colIrFecha.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaReporte())));
        colIrDesc.setCellValueFactory(d -> new SimpleStringProperty(formatDescLimpia(d.getValue().getDescripcion())));

        // Tab 5: Vida útil y mantenimiento
        colVidaPrioridad.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().prioridad()));
        colVidaPrioridad.setCellFactory(UiUtil.createBadgeColumnCell());
        colVidaInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().numeroInventario()));
        colVidaNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nombre()));
        colVidaCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().categoria()));
        colVidaAdq.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().fechaAdquisicion())));
        colVidaUso.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().usoTexto()));
        colVidaPct.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().porcentajeTexto()));
        colVidaFisico.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estadoFisico()));
        colVidaFisico.setCellFactory(UiUtil.createBadgeColumnCell());
        colVidaOperativo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estadoOperativo()));
        colVidaOperativo.setCellFactory(UiUtil.createBadgeColumnCell());
        colVidaUbic.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().ubicacion()));

        // Tab 6: Auditoría física
        colAudInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colAudNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colAudCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoriaNombre()));
        colAudCant.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCantidadDisponible() + " / " + d.getValue().getCantidadTotal()));
        colAudFisico.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoFisico()));
        colAudFisico.setCellFactory(UiUtil.createBadgeColumnCell());
        colAudOperativo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoOperativo()));
        colAudOperativo.setCellFactory(UiUtil.createBadgeColumnCell());
        colAudUso.setCellValueFactory(d -> new SimpleStringProperty(
                formatUsoVida(d.getValue().getMesesUsoActual(), d.getValue().getVidaUtilMeses())));
        colAudUbicacion.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getUbicacion() == null ? "—" : d.getValue().getUbicacion()));

        // Tab 7: Historial de actas
        colHaCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoAuditoria()));
        colHaFecha.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaAuditoria())));
        colHaAuditor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAuditorNombre()));
        colHaComision.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrigenComision()));
        colHaTotal.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getTotalRecursosVerificados()));
        colHaNovedades.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getTotalConNovedades()));
        colHaObs.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservaciones() == null ? "—" : d.getValue().getObservaciones()));
    }

    private void cargarResumenYEstadisticas() {
        try {
            int idCustodioFiltro = SessionManager.getCustodioFilterId();
            List<Recurso> todosRecursos = recursoDAO.listar("", 0, idCustodioFiltro, "TODOS", false);
            List<Prestamo> todosPrestamos = prestamoDAO.listar("", "TODOS", idCustodioFiltro);
            List<UsuarioSolicitante> todosEstudiantes = usuarioDAO.listar("", "ESTUDIANTE", false);
            List<Incidencia> todasIncidencias = incidenciaDAO.listar("TODOS", "TODOS", idCustodioFiltro);
            List<Carrera> carreras = catalogoDAO.listarCarreras();
            List<ReporteAuditoriaItem> inventarioAud = reporteDAO.auditoriaInventario(idCustodioFiltro, "TODOS");

            // 1. KPI Disponibilidad real en unidades
            int dispUnid = 0;
            int totUnid = 0;
            Map<Integer, Recurso> recursoPorId = new HashMap<>();
            for (Recurso r : todosRecursos) {
                recursoPorId.put(r.getIdRecurso(), r);
                if (r.isActivo()) {
                    dispUnid += r.getCantidadDisponible();
                    totUnid += r.getCantidadTotal();
                }
            }
            int pctDisp = totUnid > 0 ? (int) Math.round((dispUnid * 100.0) / totUnid) : 0;
            lblKpiDispValor.setText(pctDisp + "%");
            lblKpiDispSub.setText(dispUnid + " / " + totUnid + " unidades listas");

            // 2. KPI Cumplimiento + Top Equipos
            int prestamosValidos = 0;
            int prestamosConRetraso = 0;
            Map<Integer, Integer> vecesPorRec = new HashMap<>();
            Map<Integer, Integer> unidPorRec = new HashMap<>();

            for (Prestamo p : todosPrestamos) {
                if ("CANCELADO".equals(p.getEstadoPrestamo())) {
                    continue;
                }
                prestamosValidos++;
                boolean fueraTiempo = "VENCIDO".equals(p.getEstadoPrestamo())
                        || (p.getFechaHoraDevolucionReal() != null
                        && p.getFechaHoraLimite() != null
                        && p.getFechaHoraDevolucionReal().isAfter(p.getFechaHoraLimite()));
                if (fueraTiempo) {
                    prestamosConRetraso++;
                }
                for (DetallePrestamo det : prestamoDAO.listarDetalle(p.getIdPrestamo())) {
                    vecesPorRec.merge(det.getIdRecurso(), 1, Integer::sum);
                    unidPorRec.merge(det.getIdRecurso(), det.getCantidadPrestada(), Integer::sum);
                }
            }
            int pctCumpl = prestamosValidos > 0
                    ? (int) Math.round(((prestamosValidos - prestamosConRetraso) * 100.0) / prestamosValidos)
                    : 100;
            lblKpiCumplValor.setText(pctCumpl + "%");
            lblKpiCumplSub.setText(prestamosValidos + " préstamo(s) · " + prestamosConRetraso + " vencido(s) o con retraso");

            List<TopEquipoRow> topList = new ArrayList<>();
            for (Map.Entry<Integer, Integer> e : vecesPorRec.entrySet()) {
                Recurso r = recursoPorId.get(e.getKey());
                if (r == null) continue;
                topList.add(new TopEquipoRow(
                        r.getNumeroInventario(),
                        r.getNombre(),
                        r.getCategoriaNombre(),
                        e.getValue(),
                        unidPorRec.getOrDefault(e.getKey(), 0),
                        r.getEstadoOperativo()
                ));
            }
            topList.sort(Comparator.comparingInt(TopEquipoRow::vecesPrestado).reversed()
                    .thenComparing(Comparator.comparingInt(TopEquipoRow::totalUnidades).reversed()));
            tblTopEquipos.setItems(FXCollections.observableArrayList(topList));

            // 3. KPI Costos e Incidencias
            BigDecimal costoTotal = BigDecimal.ZERO;
            int incAbiertas = 0;
            for (Incidencia inc : todasIncidencias) {
                if (inc.getMontoEstimado() != null) {
                    costoTotal = costoTotal.add(inc.getMontoEstimado());
                }
                if (!"RESUELTA".equals(inc.getEstadoIncidencia())) {
                    incAbiertas++;
                }
            }
            lblKpiCostosValor.setText("L " + costoTotal.setScale(2, RoundingMode.HALF_UP).toPlainString());
            lblKpiCostosSub.setText(incAbiertas + " abierta(s) de " + todasIncidencias.size());

            // 4. KPI Alertas vida útil / taller
            long enRiesgo = construirFilasVidaUtil(inventarioAud).stream()
                    .filter(v -> !"EN_ORDEN".equals(v.prioridad()))
                    .count();
            lblKpiVidaValor.setText(String.valueOf(enRiesgo));
            lblKpiVidaSub.setText("De " + inventarioAud.size() + " equipos verificados");

            // 5. Demanda y cumplimiento por carrera
            Map<Integer, String> carreraPorUsuario = new HashMap<>();
            Map<String, int[]> accPorCarrera = new LinkedHashMap<>();
            for (Carrera c : carreras) {
                accPorCarrera.put(c.getNombre(), new int[5]);
            }
            for (UsuarioSolicitante u : todosEstudiantes) {
                String car = (u.getCarreraNombre() == null || u.getCarreraNombre().isBlank())
                        ? "Sin carrera asignada"
                        : u.getCarreraNombre();
                carreraPorUsuario.put(u.getIdUsuario(), car);
                accPorCarrera.computeIfAbsent(car, k -> new int[5])[0]++;
            }
            for (Prestamo p : todosPrestamos) {
                if ("CANCELADO".equals(p.getEstadoPrestamo())) continue;
                String car = carreraPorUsuario.getOrDefault(
                        p.getIdSolicitante(),
                        p.getSolicitanteCarrera() == null ? "Sin carrera asignada" : p.getSolicitanteCarrera());
                int[] m = accPorCarrera.computeIfAbsent(car, k -> new int[5]);
                m[1]++;
                if ("ACTIVO".equals(p.getEstadoPrestamo())) m[2]++;
                if ("VENCIDO".equals(p.getEstadoPrestamo())) m[3]++;
            }
            for (Incidencia inc : todasIncidencias) {
                if (inc.getIdResponsableUsuario() == null) continue;
                String car = carreraPorUsuario.getOrDefault(inc.getIdResponsableUsuario(), "Sin carrera asignada");
                accPorCarrera.computeIfAbsent(car, k -> new int[5])[4]++;
            }
            List<CarreraStatRow> carRows = new ArrayList<>();
            for (Map.Entry<String, int[]> e : accPorCarrera.entrySet()) {
                int[] m = e.getValue();
                carRows.add(new CarreraStatRow(e.getKey(), m[0], m[1], m[2], m[3], m[4]));
            }
            carRows.sort(Comparator.comparingInt(CarreraStatRow::prestamos).reversed()
                    .thenComparing(Comparator.comparingInt(CarreraStatRow::estudiantes).reversed()));
            tblPorCarrera.setItems(FXCollections.observableArrayList(carRows));
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudieron calcular las métricas generales: " + ex.getMessage());
        }
    }

    @FXML
    private void cargarDisponibilidad() {
        try {
            int idCat = cmbDispCategoria.getValue() != null ? cmbDispCategoria.getValue().getIdCategoria() : 0;
            disponibilidadBase = reporteDAO.disponibilidadPorCustodio(idCat, SessionManager.getCustodioFilterId());
            filtrarDisponibilidadEnMemoria();
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    private void filtrarDisponibilidadEnMemoria() {
        String q = ValidationUtil.safeTrim(txtDispBuscar.getText());
        List<Recurso> filtrados = q.isEmpty()
                ? disponibilidadBase
                : disponibilidadBase.stream()
                .filter(r -> UiUtil.matchesSearchTokens(q,
                        r.getNumeroInventario(),
                        r.getNombre(),
                        r.getUbicacion(),
                        r.getCategoriaNombre(),
                        r.getCustodioArea()))
                .toList();
        tblDisponibilidad.setItems(FXCollections.observableArrayList(filtrados));
        int disp = filtrados.stream().mapToInt(Recurso::getCantidadDisponible).sum();
        int tot = filtrados.stream().mapToInt(Recurso::getCantidadTotal).sum();
        lblDispResumen.setText(filtrados.size() + " equipo(s) · " + disp + "/" + tot + " und. disponibles");
    }

    @FXML
    private void cargarQuienTiene() {
        try {
            List<ReportePrestamoActivo> lista = reporteDAO.prestamosActivosQuienTiene(
                    chkSoloVencidos.isSelected(), SessionManager.getCustodioFilterId());
            tblQuienTiene.setItems(FXCollections.observableArrayList(lista));
            long venc = lista.stream().filter(ReportePrestamoActivo::isEstaVencido).count();
            lblQtResumen.setText(lista.size() + " asignación(es) · " + venc + " vencida(s)");
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void cargarHistorialPrestamos() {
        try {
            String estado = cmbHistPrestEstado.getValue() == null ? "TODOS" : cmbHistPrestEstado.getValue();
            List<Prestamo> lista = prestamoDAO.listar("", estado, SessionManager.getCustodioFilterId());
            tblHistPrestamos.setItems(FXCollections.observableArrayList(lista));
            lblHistPrestResumen.setText(lista.size() + " préstamo(s)");
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void cargarIncidenciasReporte() {
        try {
            String estado = cmbIncReporteEstado.getValue() == null ? "TODOS" : cmbIncReporteEstado.getValue();
            List<Incidencia> lista = incidenciaDAO.listar(estado, "TODOS", SessionManager.getCustodioFilterId());
            tblIncReporte.setItems(FXCollections.observableArrayList(lista));
            BigDecimal total = lista.stream()
                    .map(Incidencia::getMontoEstimado)
                    .filter(m -> m != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            lblIncReporteResumen.setText(lista.size() + " incidencia(s) · Costo estimado: L "
                    + total.setScale(2, RoundingMode.HALF_UP).toPlainString());
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void cargarVidaUtil() {
        try {
            List<VidaUtilRow> todas = construirFilasVidaUtil(
                    reporteDAO.auditoriaInventario(SessionManager.getCustodioFilterId(), "TODOS"));
            boolean soloRiesgo = !FILTRO_VIDA_TODOS.equals(cmbVidaFiltro.getValue());
            List<VidaUtilRow> visibles = soloRiesgo
                    ? todas.stream().filter(v -> !"EN_ORDEN".equals(v.prioridad())).toList()
                    : todas;
            tblVidaUtil.setItems(FXCollections.observableArrayList(visibles));
            long criticas = todas.stream().filter(v -> "CRITICA".equals(v.prioridad())).count();
            long prev = todas.stream().filter(v -> "PREVENTIVA".equals(v.prioridad())).count();
            lblVidaResumen.setText(visibles.size() + " mostrados · " + criticas + " crítica(s), " + prev + " preventiva(s)");
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    private List<VidaUtilRow> construirFilasVidaUtil(List<ReporteAuditoriaItem> items) {
        List<VidaUtilRow> list = new ArrayList<>();
        for (ReporteAuditoriaItem it : items) {
            Integer uso = it.getMesesUsoActual();
            Integer vida = it.getVidaUtilMeses();
            int pct = (uso != null && vida != null && vida > 0)
                    ? (int) Math.round((uso * 100.0) / vida)
                    : -1;

            String op = it.getEstadoOperativo() == null ? "" : it.getEstadoOperativo();
            String fis = it.getEstadoFisico() == null ? "" : it.getEstadoFisico();

            String prioridad;
            if ("EN_REPARACION".equals(op) || "DADO_DE_BAJA".equals(op) || "DANADO".equals(fis) || pct >= 90) {
                prioridad = "CRITICA";
            } else if ("DESGASTE".equals(fis) || pct >= 70) {
                prioridad = "PREVENTIVA";
            } else {
                prioridad = "EN_ORDEN";
            }

            list.add(new VidaUtilRow(
                    prioridad,
                    it.getNumeroInventario(),
                    it.getNombre(),
                    it.getCategoriaNombre(),
                    it.getFechaAdquisicion(),
                    formatUsoVida(uso, vida),
                    pct < 0 ? "—" : pct + "%",
                    pct < 0 ? 0 : pct,
                    fis,
                    op,
                    it.getUbicacion() == null ? "—" : it.getUbicacion()
            ));
        }
        list.sort(Comparator.comparingInt((VidaUtilRow v) -> prioridadPeso(v.prioridad()))
                .thenComparing(Comparator.comparingInt(VidaUtilRow::porcentajeOrden).reversed()));
        return list;
    }

    private static int prioridadPeso(String p) {
        return switch (p) {
            case "CRITICA" -> 0;
            case "PREVENTIVA" -> 1;
            default -> 2;
        };
    }

    @FXML
    private void cargarAuditoria() {
        try {
            tblAuditoria.setItems(FXCollections.observableArrayList(
                    reporteDAO.auditoriaInventario(SessionManager.getCustodioFilterId(), cmbAudEstado.getValue())));
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void cargarHistorialAuditorias() {
        try {
            tblHistAuditorias.setItems(FXCollections.observableArrayList(reporteDAO.listarAuditorias()));
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void handleRegistrarLevantamiento() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Registrar Levantamiento Físico de Inventario");
        ButtonType btnRegistrar = new ButtonType("Registrar Acta", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnRegistrar, ButtonType.CANCEL);

        var actual = SessionManager.getCurrentCustodio();
        String nombreAuditor = actual == null
                ? "Administrador"
                : ("wilson".equalsIgnoreCase(actual.getUsuarioLogin()) ? "Administrador" : actual.getNombreCompleto());
        TextField txtAuditor = new TextField(nombreAuditor);
        UiUtil.applyPersonNameFilter(txtAuditor, 120);
        TextField txtComision = new TextField("Control Interno - UNAH Campus Choluteca");
        UiUtil.applyMaxLength(txtComision, 120);
        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observaciones del levantamiento físico...");
        txtObs.setPrefRowCount(3);
        UiUtil.applyMaxLength(txtObs, 500);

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

        grid.add(UiUtil.createField("Responsable / Auditor *", txtAuditor), 0, 0);
        grid.add(UiUtil.createField("Unidad / Comisión *", txtComision), 1, 0);
        grid.add(UiUtil.createField("Observaciones del acta", txtObs), 0, 1, 2, 1);

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("A", "Acta oficial de verificación física", grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(560);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog, "Registrar Levantamiento de Auditoría",
                "Genera un acta oficial de verificación física del inventario", btnRegistrar);

        UiUtil.installAutoClearError(txtAuditor, txtComision);
        UiUtil.attachValidation(dialog, btnRegistrar, () -> {
            UiUtil.clearFieldErrors(txtAuditor, txtComision);
            List<String> errs = new ArrayList<>();
            String errAuditor = ValidationUtil.validarNombrePersona(txtAuditor.getText(), "El nombre del responsable o auditor");
            if (errAuditor != null) {
                UiUtil.markFieldError(txtAuditor, true);
                errs.add(errAuditor);
            }
            if (ValidationUtil.isBlank(txtComision.getText())) {
                UiUtil.markFieldError(txtComision, true);
                errs.add("Indique la unidad o comisión.");
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnRegistrar) {
            try {
                String codigo = reporteDAO.registrarLevantamientoAuditoria(
                        txtAuditor.getText().trim(),
                        txtComision.getText().trim(),
                        SessionManager.getCurrentCustodio().getIdCustodio(),
                        ValidationUtil.safeTrim(txtObs.getText())
                );
                cargarHistorialAuditorias();
                AlertUtil.success("Auditoría Registrada",
                        "¡Acta de auditoría registrada exitosamente!",
                        "Código de acta: " + codigo + "\nEl levantamiento quedó documentado en el historial.");
            } catch (SQLException ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        }
    }

    // ==================== IMPRESIÓN, PDF Y EXCEL ====================

    @FXML private void exportarTopEquiposCsv() {
        exportarExcel("top_equipos_solicitados", "Equipos Más Solicitados del Laboratorio",
                "Ranking histórico de demanda · UNAH Campus Choluteca", headersTopEquipos(), rowsTopEquipos());
    }
    @FXML private void imprimirTopEquipos() {
        imprimirReporte("top_equipos_solicitados", "Equipos Más Solicitados del Laboratorio",
                "Ranking histórico de demanda · UNAH Campus Choluteca", headersTopEquipos(), rowsTopEquipos());
    }
    @FXML private void exportarTopEquiposPdf() {
        guardarReportePdf("top_equipos_solicitados", "Equipos Más Solicitados del Laboratorio",
                "Ranking histórico de demanda · UNAH Campus Choluteca", headersTopEquipos(), rowsTopEquipos());
    }
    private List<String> headersTopEquipos() {
        return List.of("No. Inventario", "Recurso / Equipo", "Categoría", "Veces Prestado", "Unidades Movidas", "Estado Actual");
    }
    private List<List<String>> rowsTopEquipos() {
        List<List<String>> rows = new ArrayList<>();
        for (TopEquipoRow r : tblTopEquipos.getItems()) {
            rows.add(List.of(r.numeroInventario(), r.nombre(), r.categoria(),
                    String.valueOf(r.vecesPrestado()), String.valueOf(r.totalUnidades()),
                    UiUtil.formatEnum(r.estadoOperativo())));
        }
        return rows;
    }

    @FXML private void exportarCarrerasCsv() {
        exportarExcel("demanda_por_carrera_unah", "Uso y Cumplimiento por Carrera Universitaria",
                "Consolidado estudiantil UNAH Campus Choluteca", headersCarreras(), rowsCarreras());
    }
    @FXML private void imprimirCarreras() {
        imprimirReporte("demanda_por_carrera_unah", "Uso y Cumplimiento por Carrera Universitaria",
                "Consolidado estudiantil UNAH Campus Choluteca", headersCarreras(), rowsCarreras());
    }
    @FXML private void exportarCarrerasPdf() {
        guardarReportePdf("demanda_por_carrera_unah", "Uso y Cumplimiento por Carrera Universitaria",
                "Consolidado estudiantil UNAH Campus Choluteca", headersCarreras(), rowsCarreras());
    }
    private List<String> headersCarreras() {
        return List.of("Carrera Universitaria", "Estudiantes", "Préstamos", "Activos", "Vencidos", "Incidencias");
    }
    private List<List<String>> rowsCarreras() {
        List<List<String>> rows = new ArrayList<>();
        for (CarreraStatRow c : tblPorCarrera.getItems()) {
            rows.add(List.of(c.carrera(), String.valueOf(c.estudiantes()), String.valueOf(c.prestamos()),
                    String.valueOf(c.activos()), String.valueOf(c.vencidos()), String.valueOf(c.incidencias())));
        }
        return rows;
    }

    @FXML private void exportarDisponibilidad() {
        exportarExcel("disponibilidad_laboratorio", "Disponibilidad de Recursos del Laboratorio",
                "Consulta en tiempo real · UNAH Campus Choluteca", headersDisponibilidad(), rowsDisponibilidad());
    }
    @FXML private void imprimirDisponibilidad() {
        imprimirReporte("disponibilidad_laboratorio", "Disponibilidad de Recursos del Laboratorio",
                "Consulta en tiempo real · UNAH Campus Choluteca", headersDisponibilidad(), rowsDisponibilidad());
    }
    @FXML private void exportarDisponibilidadPdf() {
        guardarReportePdf("disponibilidad_laboratorio", "Disponibilidad de Recursos del Laboratorio",
                "Consulta en tiempo real · UNAH Campus Choluteca", headersDisponibilidad(), rowsDisponibilidad());
    }
    private List<String> headersDisponibilidad() {
        return List.of("No. Inventario", "Recurso", "Categoría", "Ubicación / Área", "Disponible", "Total", "Estado Físico", "Estado Operativo");
    }
    private List<List<String>> rowsDisponibilidad() {
        List<List<String>> rows = new ArrayList<>();
        for (Recurso r : tblDisponibilidad.getItems()) {
            String ubic = r.getUbicacion() != null && !r.getUbicacion().isBlank() ? r.getUbicacion() : r.getCustodioArea();
            rows.add(List.of(r.getNumeroInventario(), r.getNombre(), r.getCategoriaNombre(),
                    ubic == null ? "" : ubic, String.valueOf(r.getCantidadDisponible()), String.valueOf(r.getCantidadTotal()),
                    UiUtil.formatEnum(r.getEstadoFisico()), UiUtil.formatEnum(r.getEstadoOperativo())));
        }
        return rows;
    }

    @FXML private void exportarQuienTiene() {
        exportarExcel("prestamos_activos_quien_tiene", "Control de Recursos Prestados a Estudiantes",
                chkSoloVencidos.isSelected() ? "Filtro: Solo préstamos vencidos" : "Préstamos activos y vencidos",
                headersQuienTiene(), rowsQuienTiene());
    }
    @FXML private void imprimirQuienTiene() {
        imprimirReporte("prestamos_activos_quien_tiene", "Control de Recursos Prestados a Estudiantes",
                chkSoloVencidos.isSelected() ? "Filtro: Solo préstamos vencidos" : "Préstamos activos y vencidos",
                headersQuienTiene(), rowsQuienTiene());
    }
    @FXML private void exportarQuienTienePdf() {
        guardarReportePdf("prestamos_activos_quien_tiene", "Control de Recursos Prestados a Estudiantes",
                chkSoloVencidos.isSelected() ? "Filtro: Solo préstamos vencidos" : "Préstamos activos y vencidos",
                headersQuienTiene(), rowsQuienTiene());
    }
    private List<String> headersQuienTiene() {
        return List.of("Código", "Estado", "No. Inventario", "Recurso", "Cant.", "Estudiante", "No. Cuenta UNAH", "Carrera", "Hora Límite", "Retraso");
    }
    private List<List<String>> rowsQuienTiene() {
        List<List<String>> rows = new ArrayList<>();
        for (ReportePrestamoActivo it : tblQuienTiene.getItems()) {
            rows.add(List.of(it.getCodigoPrestamo(), it.isEstaVencido() ? "VENCIDO" : "ACTIVO",
                    it.getNumeroInventario(), it.getRecursoNombre(), String.valueOf(it.getCantidadPrestada()),
                    it.getSolicitanteNombre(), it.getSolicitanteIdentificador(),
                    it.getSolicitanteCarrera() == null ? "" : it.getSolicitanteCarrera(),
                    DateTimeUtil.format(it.getFechaHoraLimite()), formatRetraso(it)));
        }
        return rows;
    }

    @FXML private void exportarHistPrestCsv() {
        exportarExcel("historial_prestamos_unah", "Historial Completo de Préstamos",
                "Estado: " + cmbHistPrestEstado.getValue() + " · UNAH Campus Choluteca", headersHistPrest(), rowsHistPrest());
    }
    @FXML private void imprimirHistPrest() {
        imprimirReporte("historial_prestamos_unah", "Historial Completo de Préstamos",
                "Estado: " + cmbHistPrestEstado.getValue() + " · UNAH Campus Choluteca", headersHistPrest(), rowsHistPrest());
    }
    @FXML private void exportarHistPrestPdf() {
        guardarReportePdf("historial_prestamos_unah", "Historial Completo de Préstamos",
                "Estado: " + cmbHistPrestEstado.getValue() + " · UNAH Campus Choluteca", headersHistPrest(), rowsHistPrest());
    }
    private List<String> headersHistPrest() {
        return List.of("Código", "Estado", "Estudiante", "No. Cuenta UNAH", "Salida", "Límite", "Devolución Real", "Ítems", "Propósito");
    }
    private List<List<String>> rowsHistPrest() {
        List<List<String>> rows = new ArrayList<>();
        for (Prestamo p : tblHistPrestamos.getItems()) {
            rows.add(List.of(p.getCodigoPrestamo(), UiUtil.formatEnum(p.getEstadoPrestamo()),
                    p.getSolicitanteNombre(), p.getSolicitanteIdentificador(),
                    DateTimeUtil.format(p.getFechaHoraSalida()), DateTimeUtil.format(p.getFechaHoraLimite()),
                    DateTimeUtil.format(p.getFechaHoraDevolucionReal()), String.valueOf(p.getTotalItems()),
                    p.getProposito() == null ? "" : p.getProposito()));
        }
        return rows;
    }

    @FXML private void exportarIncReporteCsv() {
        exportarExcel("incidencias_y_costos_unah", "Reporte de Incidencias y Costos Estimados",
                lblIncReporteResumen.getText(), headersIncReporte(), rowsIncReporte());
    }
    @FXML private void imprimirIncReporte() {
        imprimirReporte("incidencias_y_costos_unah", "Reporte de Incidencias y Costos Estimados",
                lblIncReporteResumen.getText(), headersIncReporte(), rowsIncReporte());
    }
    @FXML private void exportarIncReportePdf() {
        guardarReportePdf("incidencias_y_costos_unah", "Reporte de Incidencias y Costos Estimados",
                lblIncReporteResumen.getText(), headersIncReporte(), rowsIncReporte());
    }
    private List<String> headersIncReporte() {
        return List.of("No.", "Estado", "Tipo", "Severidad", "Recurso", "Responsable", "Resolución", "Monto (L)", "Fecha", "Detalle");
    }
    private List<List<String>> rowsIncReporte() {
        List<List<String>> rows = new ArrayList<>();
        for (Incidencia i : tblIncReporte.getItems()) {
            String resp = i.getResponsableNombre() == null
                    ? "Uso / Desgaste Interno"
                    : i.getResponsableIdentificador() + " · " + i.getResponsableNombre();
            rows.add(List.of(String.valueOf(i.getIdIncidencia()), UiUtil.formatEnum(i.getEstadoIncidencia()),
                    UiUtil.formatEnum(i.getTipoIncidencia()), UiUtil.formatEnum(i.getSeveridad()),
                    i.getNumeroInventario() + " · " + i.getRecursoNombre(), resp,
                    UiUtil.formatEnum(i.getResolucionRequerida()), formatMonto(i.getMontoEstimado()),
                    DateTimeUtil.format(i.getFechaReporte()), formatDescLimpia(i.getDescripcion())));
        }
        return rows;
    }

    @FXML private void exportarVidaCsv() {
        exportarExcel("alertas_vida_util_mantenimiento", "Control de Vida Útil y Mantenimiento Preventivo",
                lblVidaResumen.getText(), headersVida(), rowsVida());
    }
    @FXML private void imprimirVida() {
        imprimirReporte("alertas_vida_util_mantenimiento", "Control de Vida Útil y Mantenimiento Preventivo",
                lblVidaResumen.getText(), headersVida(), rowsVida());
    }
    @FXML private void exportarVidaPdf() {
        guardarReportePdf("alertas_vida_util_mantenimiento", "Control de Vida Útil y Mantenimiento Preventivo",
                lblVidaResumen.getText(), headersVida(), rowsVida());
    }
    private List<String> headersVida() {
        return List.of("Prioridad", "No. Inventario", "Equipo / Recurso", "Categoría", "Adquisición", "Uso / Vida", "Consumo (%)", "Estado Físico", "Estado Operativo", "Ubicación");
    }
    private List<List<String>> rowsVida() {
        List<List<String>> rows = new ArrayList<>();
        for (VidaUtilRow v : tblVidaUtil.getItems()) {
            rows.add(List.of(UiUtil.formatEnum(v.prioridad()), v.numeroInventario(), v.nombre(), v.categoria(),
                    DateTimeUtil.format(v.fechaAdquisicion()), v.usoTexto(), v.porcentajeTexto(),
                    UiUtil.formatEnum(v.estadoFisico()), UiUtil.formatEnum(v.estadoOperativo()), v.ubicacion()));
        }
        return rows;
    }

    @FXML private void exportarAuditoria() {
        exportarExcel("auditoria_inventario_unah_choluteca", "Auditoría y Levantamiento Físico de Inventario",
                "Verificación por número de inventario institucional · UNAH Choluteca", headersAuditoria(), rowsAuditoria());
    }
    @FXML private void imprimirAuditoria() {
        imprimirReporte("auditoria_inventario_unah_choluteca", "Auditoría y Levantamiento Físico de Inventario",
                "Verificación por número de inventario institucional · UNAH Choluteca", headersAuditoria(), rowsAuditoria());
    }
    @FXML private void exportarAuditoriaPdf() {
        guardarReportePdf("auditoria_inventario_unah_choluteca", "Auditoría y Levantamiento Físico de Inventario",
                "Verificación por número de inventario institucional · UNAH Choluteca", headersAuditoria(), rowsAuditoria());
    }
    private List<String> headersAuditoria() {
        return List.of("No. Inventario", "Bien", "Categoría", "Disponible", "Total", "Estado Físico", "Estado Operativo", "Fecha Adquisición", "Meses Uso", "Vida Útil (meses)", "Ubicación", "Observaciones");
    }
    private List<List<String>> rowsAuditoria() {
        List<List<String>> rows = new ArrayList<>();
        for (ReporteAuditoriaItem it : tblAuditoria.getItems()) {
            rows.add(List.of(it.getNumeroInventario(), it.getNombre(), it.getCategoriaNombre(),
                    String.valueOf(it.getCantidadDisponible()), String.valueOf(it.getCantidadTotal()),
                    UiUtil.formatEnum(it.getEstadoFisico()), UiUtil.formatEnum(it.getEstadoOperativo()),
                    DateTimeUtil.format(it.getFechaAdquisicion()),
                    it.getMesesUsoActual() == null ? "" : String.valueOf(it.getMesesUsoActual()),
                    it.getVidaUtilMeses() == null ? "" : String.valueOf(it.getVidaUtilMeses()),
                    it.getUbicacion() == null ? "" : it.getUbicacion(),
                    it.getObservacionesFisicas() == null ? "" : it.getObservacionesFisicas()));
        }
        return rows;
    }

    @FXML private void exportarActasCsv() {
        exportarExcel("actas_auditoria_unah", "Historial de Actas de Levantamiento Físico",
                "Bitácora de auditorías registradas · UNAH Choluteca", headersActas(), rowsActas());
    }
    @FXML private void imprimirActas() {
        imprimirReporte("actas_auditoria_unah", "Historial de Actas de Levantamiento Físico",
                "Bitácora de auditorías registradas · UNAH Choluteca", headersActas(), rowsActas());
    }
    @FXML private void exportarActasPdf() {
        guardarReportePdf("actas_auditoria_unah", "Historial de Actas de Levantamiento Físico",
                "Bitácora de auditorías registradas · UNAH Choluteca", headersActas(), rowsActas());
    }
    private List<String> headersActas() {
        return List.of("Código Acta", "Fecha / Hora", "Responsable / Auditor", "Unidad / Comisión", "Verificados", "Con Novedades", "Observaciones");
    }
    private List<List<String>> rowsActas() {
        List<List<String>> rows = new ArrayList<>();
        for (AuditoriaInventario a : tblHistAuditorias.getItems()) {
            rows.add(List.of(a.getCodigoAuditoria(), DateTimeUtil.format(a.getFechaAuditoria()),
                    a.getAuditorNombre(), a.getOrigenComision(),
                    String.valueOf(a.getTotalRecursosVerificados()), String.valueOf(a.getTotalConNovedades()),
                    a.getObservaciones() == null ? "" : a.getObservaciones()));
        }
        return rows;
    }

    private void imprimirReporte(String baseName, String titulo, String subtitulo,
                                 List<String> headers, List<List<String>> rows) {
        if (rows == null || rows.isEmpty()) {
            UiUtil.showToast("No hay registros para imprimir con el filtro actual.", UiUtil.ToastType.INFO);
            return;
        }
        try {
            String html = htmlService.renderReporteTabla(titulo, subtitulo, headers, rows);
            htmlService.imprimirDocumento(baseName, html);
            UiUtil.showToast("Reporte enviado a vista de impresión.", UiUtil.ToastType.SUCCESS);
        } catch (IOException ex) {
            AlertUtil.error("Error al imprimir reporte", ex.getMessage());
        }
    }

    private void guardarReportePdf(String baseName, String titulo, String subtitulo,
                                   List<String> headers, List<List<String>> rows) {
        if (rows == null || rows.isEmpty()) {
            UiUtil.showToast("No hay registros para exportar a PDF con el filtro actual.", UiUtil.ToastType.INFO);
            return;
        }
        try {
            String html = htmlService.renderReporteTabla(titulo, subtitulo, headers, rows);
            htmlService.guardarComoPdfAsync(
                    rootTabPane.getScene().getWindow(),
                    baseName + ".pdf",
                    html,
                    pdf -> {
                        UiUtil.showToast("PDF guardado: " + pdf.getFileName(), UiUtil.ToastType.SUCCESS);
                        try {
                            htmlService.abrirArchivo(pdf);
                        } catch (IOException openEx) {
                            UiUtil.showToast("PDF guardado, pero no se pudo abrir automáticamente: " + openEx.getMessage(),
                                    UiUtil.ToastType.WARNING);
                        }
                    },
                    err -> AlertUtil.error("Error al guardar PDF", err)
            );
        } catch (IOException ex) {
            AlertUtil.error("Error al guardar PDF", ex.getMessage());
        }
    }

    private void exportarExcel(String baseName, String titulo, String subtitulo,
                               List<String> headers, List<List<String>> rows) {
        if (rows == null || rows.isEmpty()) {
            UiUtil.showToast("No hay registros para exportar con el filtro actual.", UiUtil.ToastType.INFO);
            return;
        }
        try {
            File f = ExcelExporter.exportWithDialog(rootTabPane.getScene().getWindow(),
                    baseName, titulo, subtitulo, headers, rows);
            if (f != null) {
                UiUtil.showToast("Reporte exportado: " + f.getName(), UiUtil.ToastType.SUCCESS);
                try {
                    htmlService.abrirArchivo(f.toPath());
                } catch (IOException openEx) {
                    UiUtil.showToast("Archivo guardado, pero no se pudo abrir automáticamente: " + openEx.getMessage(),
                            UiUtil.ToastType.WARNING);
                }
            }
        } catch (IOException ex) {
            AlertUtil.error("Error de exportación", ex.getMessage());
        }
    }

    private static String formatUsoVida(Integer uso, Integer vida) {
        String u = uso == null ? "—" : uso + "m";
        String v = vida == null ? "—" : vida + "m";
        return u + " / " + v;
    }

    private static String formatRetraso(ReportePrestamoActivo it) {
        if (!it.isEstaVencido()) {
            return "Al día";
        }
        long mins = it.getMinutosRetraso();
        if (mins <= 0) {
            return "< 1 min";
        }
        if (mins < 60) {
            return mins + " min";
        }
        long horas = mins / 60;
        long rem = mins % 60;
        return rem == 0 ? horas + " h" : horas + " h " + rem + " m";
    }

    private static String formatMonto(BigDecimal monto) {
        return monto == null ? "—" : "L " + monto.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatDescLimpia(String raw) {
        String limpia = imagenService.limpiarDescripcionSinTag(raw);
        return imagenService.extraerRutaEvidencia(raw).isPresent()
                ? "[Con evidencia] " + limpia
                : limpia;
    }
}
