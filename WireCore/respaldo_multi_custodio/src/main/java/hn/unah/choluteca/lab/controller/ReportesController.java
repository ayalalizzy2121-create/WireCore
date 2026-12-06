package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.dao.CatalogoDAO;
import hn.unah.choluteca.lab.dao.CustodioDAO;
import hn.unah.choluteca.lab.dao.ReporteDAO;
import hn.unah.choluteca.lab.model.AuditoriaInventario;
import hn.unah.choluteca.lab.model.CategoriaRecurso;
import hn.unah.choluteca.lab.model.Custodio;
import hn.unah.choluteca.lab.model.Recurso;
import hn.unah.choluteca.lab.model.ReporteAuditoriaItem;
import hn.unah.choluteca.lab.model.ReportePrestamoActivo;
import hn.unah.choluteca.lab.service.HtmlTemplateService;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.CsvExporter;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.SessionManager;
import hn.unah.choluteca.lab.util.UiUtil;
import hn.unah.choluteca.lab.util.ValidationUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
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
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReportesController {

    // Tab 1: Disponibilidad
    @FXML private ComboBox<CategoriaRecurso> cmbDispCategoria;
    @FXML private ComboBox<Custodio> cmbDispCustodio;
    @FXML private TableView<Recurso> tblDisponibilidad;
    @FXML private TableColumn<Recurso, String> colDispInv;
    @FXML private TableColumn<Recurso, String> colDispNombre;
    @FXML private TableColumn<Recurso, String> colDispCat;
    @FXML private TableColumn<Recurso, String> colDispCustodio;
    @FXML private TableColumn<Recurso, String> colDispArea;
    @FXML private TableColumn<Recurso, String> colDispStock;
    @FXML private TableColumn<Recurso, String> colDispEstado;

    // Tab 2: Quién tiene cada recurso
    @FXML private CheckBox chkSoloVencidos;
    @FXML private ComboBox<Custodio> cmbQuienCustodio;
    @FXML private TableView<ReportePrestamoActivo> tblQuienTiene;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtCodigo;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtEstado;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtInv;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtRecurso;
    @FXML private TableColumn<ReportePrestamoActivo, Integer> colQtCant;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtSolicitante;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtIdSolicitante;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtDocente;
    @FXML private TableColumn<ReportePrestamoActivo, String> colQtLimite;

    // Tab 3: Auditoría de inventario
    @FXML private ComboBox<Custodio> cmbAudCustodio;
    @FXML private ComboBox<String> cmbAudEstado;
    @FXML private TableView<ReporteAuditoriaItem> tblAuditoria;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudInv;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudNombre;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudCat;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudCustodio;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudCant;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudFisico;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudOperativo;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudUso;
    @FXML private TableColumn<ReporteAuditoriaItem, String> colAudUbicacion;

    // Tab 4: Historial de Auditorías
    @FXML private TableView<AuditoriaInventario> tblHistAuditorias;
    @FXML private TableColumn<AuditoriaInventario, String> colHaCodigo;
    @FXML private TableColumn<AuditoriaInventario, String> colHaFecha;
    @FXML private TableColumn<AuditoriaInventario, String> colHaAuditor;
    @FXML private TableColumn<AuditoriaInventario, String> colHaComision;
    @FXML private TableColumn<AuditoriaInventario, String> colHaCustodio;
    @FXML private TableColumn<AuditoriaInventario, Integer> colHaTotal;
    @FXML private TableColumn<AuditoriaInventario, Integer> colHaNovedades;
    @FXML private TableColumn<AuditoriaInventario, String> colHaObs;

    private final ReporteDAO reporteDAO = new ReporteDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final CustodioDAO custodioDAO = new CustodioDAO();
    private final HtmlTemplateService htmlService = new HtmlTemplateService();

    @FXML
    public void initialize() {
        cargarFiltros();
        configurarTablas();
        configurarListeners();
        cargarDisponibilidad();
        cargarQuienTiene();
        cargarAuditoria();
        cargarHistorialAuditorias();
    }

    private void cargarFiltros() {
        cmbAudEstado.setItems(FXCollections.observableArrayList(
                "TODOS", "DISPONIBLE", "PRESTADO", "EN_REPARACION", "DADO_DE_BAJA"));
        cmbAudEstado.setValue("TODOS");

        try {
            CategoriaRecurso todasCat = new CategoriaRecurso(0, "Todas las categorías");
            cmbDispCategoria.getItems().add(todasCat);
            cmbDispCategoria.getItems().addAll(catalogoDAO.listarCategorias());
            cmbDispCategoria.setValue(todasCat);

            Custodio todosCus = new Custodio(0, "Todos los custodios");
            List<Custodio> custodios = custodioDAO.listar().stream()
                    .filter(c -> !"AUDITOR".equals(c.getRol()))
                    .toList();

            for (ComboBox<Custodio> cmb : List.of(cmbDispCustodio, cmbQuienCustodio, cmbAudCustodio)) {
                cmb.getItems().add(todosCus);
                cmb.getItems().addAll(custodios);
                cmb.setValue(todosCus);
            }
        } catch (SQLException ex) {
            AlertUtil.error("Error", "No se pudieron cargar los filtros: " + ex.getMessage());
        }
    }

    private void configurarListeners() {
        cmbDispCategoria.valueProperty().addListener((o, ov, nv) -> cargarDisponibilidad());
        cmbDispCustodio.valueProperty().addListener((o, ov, nv) -> cargarDisponibilidad());

        chkSoloVencidos.selectedProperty().addListener((o, ov, nv) -> cargarQuienTiene());
        cmbQuienCustodio.valueProperty().addListener((o, ov, nv) -> cargarQuienTiene());

        cmbAudCustodio.valueProperty().addListener((o, ov, nv) -> cargarAuditoria());
        cmbAudEstado.valueProperty().addListener((o, ov, nv) -> cargarAuditoria());
    }

    private void configurarTablas() {
        UiUtil.setEmptyPlaceholder(tblDisponibilidad, "No hay recursos registrados bajo este criterio.");
        UiUtil.setEmptyPlaceholder(tblQuienTiene, "No hay préstamos activos o vencidos con este filtro.");
        UiUtil.setEmptyPlaceholder(tblAuditoria, "No hay bienes para auditar con este filtro.");
        UiUtil.setEmptyPlaceholder(tblHistAuditorias, "Aún no se han registrado actas de auditoría.");

        colDispInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colDispNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colDispCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoriaNombre()));
        colDispCustodio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustodioNombre()));
        colDispArea.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustodioArea()));
        colDispStock.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCantidadDisponible() + " / " + d.getValue().getCantidadTotal()));
        colDispEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoOperativo()));
        colDispEstado.setCellFactory(UiUtil.createBadgeColumnCell());

        colQtCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoPrestamo()));
        colQtEstado.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isEstaVencido() ? "VENCIDO" : "ACTIVO"));
        colQtEstado.setCellFactory(UiUtil.createBadgeColumnCell());
        colQtInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colQtRecurso.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRecursoNombre()));
        colQtCant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidadPrestada()));
        colQtSolicitante.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSolicitanteNombre() + " (" + UiUtil.formatEnum(d.getValue().getSolicitanteTipo()) + ")"));
        colQtIdSolicitante.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSolicitanteIdentificador()));
        colQtDocente.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDocenteResponsableNombre() == null ? "—" : d.getValue().getDocenteResponsableNombre()));
        colQtLimite.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaHoraLimite())));

        colAudInv.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroInventario()));
        colAudNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colAudCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoriaNombre()));
        colAudCustodio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustodioNombre()));
        colAudCant.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCantidadDisponible() + " / " + d.getValue().getCantidadTotal()));
        colAudFisico.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoFisico()));
        colAudFisico.setCellFactory(UiUtil.createBadgeColumnCell());
        colAudOperativo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoOperativo()));
        colAudOperativo.setCellFactory(UiUtil.createBadgeColumnCell());
        colAudUso.setCellValueFactory(d -> {
            String u = d.getValue().getMesesUsoActual() == null ? "—" : d.getValue().getMesesUsoActual() + "m";
            String v = d.getValue().getVidaUtilMeses() == null ? "—" : d.getValue().getVidaUtilMeses() + "m";
            return new SimpleStringProperty(u + " / " + v);
        });
        colAudUbicacion.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getUbicacion() == null ? "—" : d.getValue().getUbicacion()));

        colHaCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoAuditoria()));
        colHaFecha.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaAuditoria())));
        colHaAuditor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAuditorNombre()));
        colHaComision.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrigenComision()));
        colHaCustodio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustodioNombre()));
        colHaTotal.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getTotalRecursosVerificados()));
        colHaNovedades.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getTotalConNovedades()));
        colHaObs.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservaciones() == null ? "—" : d.getValue().getObservaciones()));
    }

    @FXML
    private void cargarDisponibilidad() {
        try {
            int idCat = cmbDispCategoria.getValue() != null ? cmbDispCategoria.getValue().getIdCategoria() : 0;
            int idCus = cmbDispCustodio.getValue() != null ? cmbDispCustodio.getValue().getIdCustodio() : 0;
            tblDisponibilidad.setItems(FXCollections.observableArrayList(
                    reporteDAO.disponibilidadPorCustodio(idCat, idCus)));
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void cargarQuienTiene() {
        try {
            int idCus = cmbQuienCustodio.getValue() != null ? cmbQuienCustodio.getValue().getIdCustodio() : 0;
            tblQuienTiene.setItems(FXCollections.observableArrayList(
                    reporteDAO.prestamosActivosQuienTiene(chkSoloVencidos.isSelected(), idCus)));
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    @FXML
    private void cargarAuditoria() {
        try {
            int idCus = cmbAudCustodio.getValue() != null ? cmbAudCustodio.getValue().getIdCustodio() : 0;
            tblAuditoria.setItems(FXCollections.observableArrayList(
                    reporteDAO.auditoriaInventario(idCus, cmbAudEstado.getValue())));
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
        dialog.setTitle("Registrar Levantamiento Físico de Auditoría");
        ButtonType btnRegistrar = new ButtonType("Registrar Acta", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnRegistrar, ButtonType.CANCEL);

        TextField txtAuditor = new TextField(SessionManager.getCurrentCustodio().getNombreCompleto());
        TextField txtComision = new TextField("Comisión Bienes Nacionales - Tegucigalpa / Local");
        ComboBox<Custodio> cmbAlcance = new ComboBox<>(FXCollections.observableArrayList(cmbAudCustodio.getItems()));
        cmbAlcance.setMaxWidth(Double.MAX_VALUE);
        cmbAlcance.setValue(cmbAudCustodio.getValue());
        TextArea txtObs = new TextArea();
        txtObs.setPromptText("Observaciones del levantamiento físico...");
        txtObs.setPrefRowCount(3);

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

        grid.add(UiUtil.createField("Nombre Auditor *", txtAuditor), 0, 0);
        grid.add(UiUtil.createField("Comisión / Origen *", txtComision), 1, 0);
        grid.add(UiUtil.createField("Alcance por Custodio", cmbAlcance), 0, 1, 2, 1);
        grid.add(UiUtil.createField("Observaciones del acta", txtObs), 0, 2, 2, 1);

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("A", "Acta oficial de verificación física", grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(560);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog, "Registrar Levantamiento de Auditoría",
                "Genera un acta de verificación física en la base de datos", btnRegistrar);

        UiUtil.attachValidation(dialog, btnRegistrar, () -> {
            if (ValidationUtil.isBlank(txtAuditor.getText()) || ValidationUtil.isBlank(txtComision.getText())) {
                return "Indique el nombre del auditor y el origen de la comisión.";
            }
            return null;
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnRegistrar) {
            try {
                Integer idCus = cmbAlcance.getValue() != null ? cmbAlcance.getValue().getIdCustodio() : 0;
                String codigo = reporteDAO.registrarLevantamientoAuditoria(
                        txtAuditor.getText().trim(),
                        txtComision.getText().trim(),
                        idCus,
                        ValidationUtil.safeTrim(txtObs.getText())
                );
                cargarHistorialAuditorias();
                UiUtil.showToast("Acta de auditoría registrada: " + codigo, UiUtil.ToastType.SUCCESS);
            } catch (SQLException ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        }
    }

    @FXML
    private void exportarDisponibilidad() {
        exportarCsv("disponibilidad_laboratorio.csv", headersDisponibilidad(), rowsDisponibilidad());
    }

    @FXML
    private void exportarDisponibilidadHtml() {
        abrirReporteHtml("disponibilidad_laboratorio",
                "Disponibilidad de Recursos por Tipo y Custodio",
                "Consulta en tiempo real · Laboratorio UNAH Choluteca",
                headersDisponibilidad(), rowsDisponibilidad());
    }

    private List<String> headersDisponibilidad() {
        return List.of("No. Inventario", "Recurso", "Categoría", "Custodio", "Área", "Disponible", "Total", "Estado Físico", "Estado Operativo", "Ubicación");
    }

    private List<List<String>> rowsDisponibilidad() {
        List<List<String>> rows = new ArrayList<>();
        for (Recurso r : tblDisponibilidad.getItems()) {
            rows.add(List.of(
                    r.getNumeroInventario(), r.getNombre(), r.getCategoriaNombre(), r.getCustodioNombre(),
                    r.getCustodioArea(), String.valueOf(r.getCantidadDisponible()), String.valueOf(r.getCantidadTotal()),
                    UiUtil.formatEnum(r.getEstadoFisico()), UiUtil.formatEnum(r.getEstadoOperativo()),
                    r.getUbicacion() == null ? "" : r.getUbicacion()
            ));
        }
        return rows;
    }

    @FXML
    private void exportarQuienTiene() {
        exportarCsv("prestamos_activos_quien_tiene.csv", headersQuienTiene(), rowsQuienTiene());
    }

    @FXML
    private void exportarQuienTieneHtml() {
        abrirReporteHtml("prestamos_activos_quien_tiene",
                "Control de Recursos Prestados (¿Quién tiene cada recurso?)",
                chkSoloVencidos.isSelected() ? "Filtro: Solo préstamos vencidos" : "Préstamos activos y vencidos",
                headersQuienTiene(), rowsQuienTiene());
    }

    private List<String> headersQuienTiene() {
        return List.of("Código", "Estado", "No. Inventario", "Recurso", "Cant.", "Solicitante", "Identificador", "Docente Responsable", "Hora Límite", "Custodio");
    }

    private List<List<String>> rowsQuienTiene() {
        List<List<String>> rows = new ArrayList<>();
        for (ReportePrestamoActivo it : tblQuienTiene.getItems()) {
            rows.add(List.of(
                    it.getCodigoPrestamo(),
                    it.isEstaVencido() ? "VENCIDO" : "ACTIVO",
                    it.getNumeroInventario(),
                    it.getRecursoNombre(),
                    String.valueOf(it.getCantidadPrestada()),
                    it.getSolicitanteNombre(),
                    it.getSolicitanteIdentificador(),
                    it.getDocenteResponsableNombre() == null ? "" : it.getDocenteResponsableNombre(),
                    DateTimeUtil.format(it.getFechaHoraLimite()),
                    it.getCustodioRecursoNombre()
            ));
        }
        return rows;
    }

    @FXML
    private void exportarAuditoria() {
        exportarCsv("auditoria_inventario_unah_choluteca.csv", headersAuditoria(), rowsAuditoria());
    }

    @FXML
    private void exportarAuditoriaHtml() {
        abrirReporteHtml("auditoria_inventario_unah_choluteca",
                "Auditoría y Levantamiento Físico de Inventario",
                "Verificación por número de inventario institucional · UNAH Choluteca",
                headersAuditoria(), rowsAuditoria());
    }

    private List<String> headersAuditoria() {
        return List.of("No. Inventario", "Bien", "Categoría", "Custodio", "Disponible", "Total", "Estado Físico", "Estado Operativo", "Fecha Adquisición", "Meses Uso", "Vida Útil (meses)", "Ubicación", "Observaciones");
    }

    private List<List<String>> rowsAuditoria() {
        List<List<String>> rows = new ArrayList<>();
        for (ReporteAuditoriaItem it : tblAuditoria.getItems()) {
            rows.add(List.of(
                    it.getNumeroInventario(),
                    it.getNombre(),
                    it.getCategoriaNombre(),
                    it.getCustodioNombre(),
                    String.valueOf(it.getCantidadDisponible()),
                    String.valueOf(it.getCantidadTotal()),
                    UiUtil.formatEnum(it.getEstadoFisico()),
                    UiUtil.formatEnum(it.getEstadoOperativo()),
                    DateTimeUtil.format(it.getFechaAdquisicion()),
                    it.getMesesUsoActual() == null ? "" : String.valueOf(it.getMesesUsoActual()),
                    it.getVidaUtilMeses() == null ? "" : String.valueOf(it.getVidaUtilMeses()),
                    it.getUbicacion() == null ? "" : it.getUbicacion(),
                    it.getObservacionesFisicas() == null ? "" : it.getObservacionesFisicas()
            ));
        }
        return rows;
    }

    private void abrirReporteHtml(String baseName, String titulo, String subtitulo,
                                  List<String> headers, List<List<String>> rows) {
        try {
            String html = htmlService.renderReporteTabla(titulo, subtitulo, headers, rows);
            htmlService.guardarYAbrirEnNavegador(baseName, html);
            UiUtil.showToast("Reporte HTML abierto en el navegador.", UiUtil.ToastType.SUCCESS);
        } catch (IOException ex) {
            AlertUtil.error("Error al generar reporte HTML", ex.getMessage());
        }
    }

    private void exportarCsv(String defaultName, List<String> headers, List<List<String>> rows) {
        try {
            File f = CsvExporter.exportWithDialog(tblDisponibilidad.getScene().getWindow(), defaultName, headers, rows);
            if (f != null) {
                UiUtil.showToast("CSV exportado: " + f.getName(), UiUtil.ToastType.SUCCESS);
            }
        } catch (IOException ex) {
            AlertUtil.error("Error de exportación", ex.getMessage());
        }
    }
}
