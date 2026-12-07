package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.dao.ReporteDAO;
import hn.unah.choluteca.lab.model.Custodio;
import hn.unah.choluteca.lab.model.DashboardResumen;
import hn.unah.choluteca.lab.model.ReporteAuditoriaItem;
import hn.unah.choluteca.lab.model.ReportePrestamoActivo;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.SessionManager;
import hn.unah.choluteca.lab.util.UiUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardController {

    @FXML private StackPane heroBannerContainer;
    @FXML private Label lblSaludo;
    @FXML private Label lblResumenHero;
    @FXML private Button btnRapidoPrestamo;
    @FXML private Button btnRapidoUsuario;
    @FXML private Button btnRefrescar;
    @FXML private Label lblTotalActivos;

    @FXML private Label lblDisponibles;
    @FXML private Label lblPrestados;
    @FXML private Label lblReparacion;
    @FXML private Label lblPrestamosActivos;
    @FXML private Label lblPrestamosVencidos;
    @FXML private Label lblIncidenciasAbiertas;

    @FXML private StackPane icoDisponibles;
    @FXML private StackPane icoPrestados;
    @FXML private StackPane icoReparacion;
    @FXML private StackPane icoActivos;
    @FXML private StackPane icoVencidos;
    @FXML private StackPane icoIncidencias;

    @FXML private PieChart chartEstadoInventario;
    @FXML private BarChart<String, Number> chartStockCategoria;
    @FXML private CategoryAxis axisCategorias;
    @FXML private NumberAxis axisUnidades;

    @FXML private TableView<ReportePrestamoActivo> tblActivos;
    @FXML private TableColumn<ReportePrestamoActivo, String> colCodigo;
    @FXML private TableColumn<ReportePrestamoActivo, String> colEstado;
    @FXML private TableColumn<ReportePrestamoActivo, String> colInventario;
    @FXML private TableColumn<ReportePrestamoActivo, String> colRecurso;
    @FXML private TableColumn<ReportePrestamoActivo, Integer> colCant;
    @FXML private TableColumn<ReportePrestamoActivo, String> colSolicitante;
    @FXML private TableColumn<ReportePrestamoActivo, String> colLimite;

    private final ReporteDAO reporteDAO = new ReporteDAO();

    @FXML
    public void initialize() {
        UiUtil.installSunWatermark(heroBannerContainer, true, Pos.CENTER_LEFT, 165, 0.17, 12, -2, 0);
        Custodio actual = SessionManager.getCurrentCustodio();
        if (actual != null) {
            lblSaludo.setText("wilson".equalsIgnoreCase(actual.getUsuarioLogin())
                    ? "Bienvenido, Administrador"
                    : "Bienvenido, " + actual.getNombreCompleto());
        }

        boolean puedeOperar = SessionManager.canOperateLoansAndInventory();
        btnRapidoPrestamo.setDisable(!puedeOperar);
        btnRapidoUsuario.setDisable(!puedeOperar);

        configurarIconosHero();
        configurarIconosKpi();
        configurarTabla();
        cargarDatos();
    }

    private void configurarIconosHero() {
        btnRapidoPrestamo.setGraphic(UiUtil.createButtonIcon(
                "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4z",
                0.58, "btn-icon"));
        btnRapidoPrestamo.setGraphicTextGap(7);

        btnRapidoUsuario.setGraphic(UiUtil.createButtonIcon(
                "M15 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm-9-2V7H4v3H1v2h3v3h2v-3h3v-2H6zm9 4c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z",
                0.56, "btn-icon"));
        btnRapidoUsuario.setGraphicTextGap(7);

        btnRefrescar.setGraphic(UiUtil.createButtonIcon(
                "M17.65 6.35A7.958 7.958 0 0 0 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z",
                0.56, "btn-icon"));
        btnRefrescar.setGraphicTextGap(7);
    }

    private void configurarIconosKpi() {
        icoDisponibles.getChildren().setAll(UiUtil.createIconBadge(
                "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
                "kpi-icon-green", "kpi-svg-green"));
        icoPrestados.getChildren().setAll(UiUtil.createIconBadge(
                "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4z",
                "kpi-icon-navy", "kpi-svg-navy"));
        icoReparacion.getChildren().setAll(UiUtil.createIconBadge(
                "M22.7 19l-9.1-9.1c.9-2.3.4-5-1.5-6.9-2-2-5-2.4-7.4-1.3L9 6 6 9 1.6 4.7C.4 7.1.9 10.1 2.9 12.1c1.9 1.9 4.6 2.4 6.9 1.5l9.1 9.1c.4.4 1 .4 1.4 0l2.3-2.3c.5-.4.5-1.1.1-1.4z",
                "kpi-icon-gold", "kpi-svg-gold"));
        icoActivos.getChildren().setAll(UiUtil.createIconBadge(
                "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z",
                "kpi-icon-navy", "kpi-svg-navy"));
        icoVencidos.getChildren().setAll(UiUtil.createIconBadge(
                "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
                "kpi-icon-red", "kpi-svg-red"));
        icoIncidencias.getChildren().setAll(UiUtil.createIconBadge(
                "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z",
                "kpi-icon-red", "kpi-svg-red"));
    }

    private void configurarTabla() {
        UiUtil.setEmptyPlaceholder(tblActivos, "No hay préstamos activos o vencidos en este momento.");

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrestamo()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isEstaVencido() ? "VENCIDO" : "ACTIVO"));
        colEstado.setCellFactory(UiUtil.createBadgeColumnCell());
        colInventario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colRecurso.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRecursoNombre()));
        colCant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidadPrestada()));
        colSolicitante.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSolicitanteIdentificador() + " · " + d.getValue().getSolicitanteNombre()));
        colLimite.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraLimite())));

        tblActivos.setRowFactory(tv -> {
            TableRow<ReportePrestamoActivo> row = new TableRow<>() {
                @Override
                protected void updateItem(ReportePrestamoActivo item, boolean empty) {
                    super.updateItem(item, empty);
                    getStyleClass().remove("row-overdue");
                    if (!empty && item != null && item.isEstaVencido()) {
                        getStyleClass().add("row-overdue");
                    }
                }
            };
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && !row.isEmpty()) {
                    MainLayoutController main = MainLayoutController.getActiveInstance();
                    if (main != null) {
                        main.irAPrestamo(row.getItem().getCodigoPrestamo());
                    }
                }
            });
            return row;
        });
    }

    @FXML
    private void handleRefrescar() {
        cargarDatos();
        UiUtil.showToast("Panel actualizado en tiempo real.", UiUtil.ToastType.INFO);
    }

    private void cargarDatos() {
        int scopeCustodio = SessionManager.getCustodioFilterId();
        try {
            DashboardResumen r = reporteDAO.obtenerResumenDashboard(scopeCustodio);
            lblDisponibles.setText(String.valueOf(r.getRecursosDisponibles()));
            lblPrestados.setText(String.valueOf(r.getRecursosPrestados()));
            lblReparacion.setText(String.valueOf(r.getRecursosReparacion()));
            lblPrestamosActivos.setText(String.valueOf(r.getPrestamosActivos()));
            lblPrestamosVencidos.setText(String.valueOf(r.getPrestamosVencidos()));
            lblIncidenciasAbiertas.setText(String.valueOf(r.getIncidenciasAbiertas()));
            lblResumenHero.setText("Resumen en vivo: " + r.getRecursosDisponibles() + " recurso(s) disponible(s) · "
                    + r.getPrestamosVencidos() + " préstamo(s) vencido(s) · "
                    + r.getIncidenciasAbiertas() + " incidencia(s) abierta(s)");

            List<ReportePrestamoActivo> activos = reporteDAO.prestamosActivosQuienTiene(false, scopeCustodio);
            tblActivos.setItems(FXCollections.observableArrayList(activos));
            lblTotalActivos.setText(activos.size() + " ítem(s) en préstamo");

            List<ReporteAuditoriaItem> inventario = reporteDAO.auditoriaInventario(scopeCustodio, "TODOS");
            actualizarGraficos(inventario);
        } catch (SQLException ex) {
            AlertUtil.error("Error de consulta", "No se pudo cargar el panel principal: " + ex.getMessage());
        }
    }

    private void actualizarGraficos(List<ReporteAuditoriaItem> inventario) {
        Map<String, Integer> porEstado = new LinkedHashMap<>();
        porEstado.put("DISPONIBLE", 0);
        porEstado.put("PRESTADO", 0);
        porEstado.put("EN_REPARACION", 0);
        porEstado.put("DADO_DE_BAJA", 0);

        Map<String, int[]> porCategoria = new LinkedHashMap<>();

        for (ReporteAuditoriaItem item : inventario) {
            porEstado.merge(item.getEstadoOperativo(), 1, Integer::sum);

            String cat = item.getCategoriaNombre();
            int[] counts = porCategoria.computeIfAbsent(cat, k -> new int[2]);
            counts[0] += item.getCantidadDisponible();
            counts[1] += Math.max(0, item.getCantidadTotal() - item.getCantidadDisponible());
        }

        // PieChart
        chartEstadoInventario.getData().clear();
        int totalRegistros = inventario.size();
        for (Map.Entry<String, Integer> e : porEstado.entrySet()) {
            if (e.getValue() > 0) {
                String label = UiUtil.formatEnum(e.getKey()) + " (" + e.getValue() + ")";
                PieChart.Data slice = new PieChart.Data(label, e.getValue());
                chartEstadoInventario.getData().add(slice);
                String tip = UiUtil.formatEnum(e.getKey()) + ": " + e.getValue() + " de " + totalRegistros + " recurso(s)";
                if (slice.getNode() != null) {
                    UiUtil.installChartTooltip(slice.getNode(), tip);
                }
                slice.nodeProperty().addListener((o, ov, nv) -> {
                    if (nv != null) UiUtil.installChartTooltip(nv, tip);
                });
            }
        }

        // BarChart
        chartStockCategoria.getData().clear();
        XYChart.Series<String, Number> sDisp = new XYChart.Series<>();
        sDisp.setName("Disponibles");
        XYChart.Series<String, Number> sNoDisp = new XYChart.Series<>();
        sNoDisp.setName("Prestados / Mant.");

        for (Map.Entry<String, int[]> e : porCategoria.entrySet()) {
            String catCorta = acortarCategoria(e.getKey());
            int disp = e.getValue()[0];
            int noDisp = e.getValue()[1];

            XYChart.Data<String, Number> d1 = new XYChart.Data<>(catCorta, disp);
            XYChart.Data<String, Number> d2 = new XYChart.Data<>(catCorta, noDisp);
            sDisp.getData().add(d1);
            sNoDisp.getData().add(d2);

            String tip1 = e.getKey() + "\nDisponibles: " + disp + " unidad(es)";
            String tip2 = e.getKey() + "\nEn préstamo / mantenimiento: " + noDisp + " unidad(es)";
            d1.nodeProperty().addListener((o, ov, nv) -> {
                if (nv != null) UiUtil.installChartTooltip(nv, tip1);
            });
            d2.nodeProperty().addListener((o, ov, nv) -> {
                if (nv != null) UiUtil.installChartTooltip(nv, tip2);
            });
        }
        chartStockCategoria.getData().setAll(List.of(sDisp, sNoDisp));
    }

    private String acortarCategoria(String nombre) {
        if (nombre == null) return "";
        if (nombre.contains("Redes")) return "Redes";
        if (nombre.contains("Herramientas")) return "Kits Herram.";
        if (nombre.contains("IoT")) return "IoT/Sensores";
        if (nombre.contains("Computadoras")) return "PC/Servidores";
        if (nombre.contains("Pantallas")) return "Pantallas/TV";
        if (nombre.contains("Mobiliario")) return "Mobiliario";
        return nombre.length() > 14 ? nombre.substring(0, 14) : nombre;
    }

    @FXML
    private void irNuevoPrestamo() {
        MainLayoutController main = MainLayoutController.getActiveInstance();
        if (main != null) main.irANuevoPrestamo();
    }

    @FXML
    private void irNuevoUsuario() {
        MainLayoutController main = MainLayoutController.getActiveInstance();
        if (main != null) main.irANuevoUsuario();
    }

    @FXML
    private void irPrestamos() {
        MainLayoutController main = MainLayoutController.getActiveInstance();
        if (main != null) main.showPrestamos();
    }

    @FXML
    private void irInventario() {
        MainLayoutController main = MainLayoutController.getActiveInstance();
        if (main != null) main.showInventario();
    }

    @FXML
    private void irIncidencias() {
        MainLayoutController main = MainLayoutController.getActiveInstance();
        if (main != null) main.showIncidencias();
    }

    @FXML
    private void irVencidos() {
        MainLayoutController main = MainLayoutController.getActiveInstance();
        if (main != null) main.irAPrestamosVencidos();
    }
}
