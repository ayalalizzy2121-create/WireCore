package hn.unah.choluteca.lab.controller;

import hn.unah.choluteca.lab.dao.IncidenciaDAO;
import hn.unah.choluteca.lab.dao.RecursoDAO;
import hn.unah.choluteca.lab.dao.UsuarioDAO;
import hn.unah.choluteca.lab.model.Incidencia;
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
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class IncidenciasController {

    @FXML private ComboBox<String> cmbEstadoFiltro;
    @FXML private ComboBox<String> cmbTipoFiltro;
    @FXML private Button btnLimpiar;
    @FXML private Button btnVerEvidencia;
    @FXML private Button btnNotificarCorreo;
    @FXML private Button btnNuevaIncidencia;
    @FXML private Button btnResolverIncidencia;
    @FXML private Label lblResumenIncidencias;

    @FXML private TableView<Incidencia> tblIncidencias;
    @FXML private TableColumn<Incidencia, Integer> colId;
    @FXML private TableColumn<Incidencia, String> colEstado;
    @FXML private TableColumn<Incidencia, String> colTipo;
    @FXML private TableColumn<Incidencia, String> colSeveridad;
    @FXML private TableColumn<Incidencia, String> colRecurso;
    @FXML private TableColumn<Incidencia, String> colResponsable;
    @FXML private TableColumn<Incidencia, String> colResolucion;
    @FXML private TableColumn<Incidencia, String> colMonto;
    @FXML private TableColumn<Incidencia, String> colFecha;
    @FXML private TableColumn<Incidencia, String> colDescripcion;

    private final IncidenciaDAO incidenciaDAO = new IncidenciaDAO();
    private final RecursoDAO recursoDAO = new RecursoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final NotificacionService notificacionService = new NotificacionService();
    private final ImagenRecursoService imagenService = new ImagenRecursoService();
    private boolean suprimiendoFiltros = false;

    @FXML
    public void initialize() {
        cmbEstadoFiltro.setItems(FXCollections.observableArrayList("TODOS", "ABIERTA", "EN_SEGUIMIENTO", "RESUELTA"));
        UiUtil.applyEnumDisplay(cmbEstadoFiltro);
        cmbEstadoFiltro.setValue("TODOS");

        cmbTipoFiltro.setItems(FXCollections.observableArrayList(
                "TODOS", "RETRASO_DEVOLUCION", "DANO_FISICO", "FALLA_DESGASTE", "EXTRAVIO_PERDIDA"));
        UiUtil.applyEnumDisplay(cmbTipoFiltro);
        cmbTipoFiltro.setValue("TODOS");

        boolean puedeOperar = SessionManager.canOperateLoansAndInventory();
        btnNuevaIncidencia.setDisable(!puedeOperar);
        btnResolverIncidencia.setDisable(true);
        btnNotificarCorreo.setDisable(true);
        btnVerEvidencia.setDisable(true);
        configurarIconosAcciones();

        configurarTabla();

        tblIncidencias.getSelectionModel().selectedItemProperty()
                .addListener((o, ov, sel) -> actualizarEstadoBotones(sel, puedeOperar));
        cmbEstadoFiltro.valueProperty().addListener((o, ov, nv) -> {
            if (!suprimiendoFiltros) {
                cargarIncidencias();
            }
        });
        cmbTipoFiltro.valueProperty().addListener((o, ov, nv) -> {
            if (!suprimiendoFiltros) {
                cargarIncidencias();
            }
        });

        cargarIncidencias();
    }

    private void configurarIconosAcciones() {
        btnLimpiar.setGraphic(UiUtil.createButtonIcon(
                "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z",
                0.56, "btn-icon"));
        btnLimpiar.setGraphicTextGap(6);

        btnNuevaIncidencia.setGraphic(UiUtil.createButtonIcon(
                "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
                0.58, "btn-icon"));
        btnNuevaIncidencia.setGraphicTextGap(7);

        btnResolverIncidencia.setGraphic(UiUtil.createButtonIcon(
                "M19 3h-4.18C14.4 1.84 13.3 1 12 1c-1.3 0-2.4.84-2.82 2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm-2 14l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z",
                0.60, "btn-icon"));
        btnResolverIncidencia.setGraphicTextGap(7);

        btnVerEvidencia.setGraphic(UiUtil.createButtonIcon(
                "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z",
                0.60, "btn-icon"));
        btnVerEvidencia.setGraphicTextGap(7);

        btnNotificarCorreo.setGraphic(UiUtil.createButtonIcon(
                "M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z",
                0.60, "btn-icon"));
        btnNotificarCorreo.setGraphicTextGap(7);
    }

    private void actualizarEstadoBotones(Incidencia sel, boolean puedeOperar) {
        btnVerEvidencia.setDisable(sel == null);
        btnResolverIncidencia.setDisable(!puedeOperar || sel == null);
        boolean puedeNotificar = puedeOperar
                && sel != null
                && sel.getIdResponsableUsuario() != null
                && !ValidationUtil.isBlank(sel.getResponsableCorreo());
        btnNotificarCorreo.setDisable(!puedeNotificar);
    }

    private void configurarTabla() {
        UiUtil.setEmptyPlaceholder(tblIncidencias, "No hay incidencias registradas para el filtro seleccionado.");

        colId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getIdIncidencia()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoIncidencia()));
        colEstado.setCellFactory(UiUtil.createBadgeColumnCell());
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoIncidencia()));
        colTipo.setCellFactory(UiUtil.createBadgeColumnCell());
        colSeveridad.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSeveridad()));
        colSeveridad.setCellFactory(UiUtil.createBadgeColumnCell());
        colRecurso.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getNumeroInventario() + " · " + d.getValue().getRecursoNombre()));
        colResponsable.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getResponsableNombre() == null
                        ? "Uso / Desgaste Interno"
                        : d.getValue().getResponsableIdentificador() + " · " + d.getValue().getResponsableNombre()));
        colResolucion.setCellValueFactory(d -> new SimpleStringProperty(UiUtil.formatEnum(d.getValue().getResolucionRequerida())));
        colMonto.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMontoEstimado() == null ? "—" : d.getValue().getMontoEstimado().toPlainString()));
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(DateTimeUtil.format(d.getValue().getFechaReporte())));
        colDescripcion.setCellValueFactory(d -> {
            String raw = d.getValue().getDescripcion();
            String limpia = imagenService.limpiarDescripcionSinTag(raw);
            return new SimpleStringProperty(
                    imagenService.extraerRutaEvidencia(raw).isPresent()
                            ? "[Con evidencia] " + limpia
                            : limpia
            );
        });

        tblIncidencias.setRowFactory(tv -> {
            TableRow<Incidencia> row = new TableRow<>();
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && !row.isEmpty() && SessionManager.canOperateLoansAndInventory()) {
                    handleResolverIncidencia();
                }
            });
            return row;
        });
    }

    @FXML
    private void handleLimpiar() {
        suprimiendoFiltros = true;
        try {
            cmbEstadoFiltro.setValue("TODOS");
            cmbTipoFiltro.setValue("TODOS");
        } finally {
            suprimiendoFiltros = false;
        }
        cargarIncidencias();
    }

    @FXML
    private void cargarIncidencias() {
        Incidencia prevSel = tblIncidencias.getSelectionModel().getSelectedItem();
        Integer prevId = prevSel != null ? prevSel.getIdIncidencia() : null;
        try {
            List<Incidencia> list = incidenciaDAO.listar(
                    cmbEstadoFiltro.getValue(),
                    cmbTipoFiltro.getValue(),
                    SessionManager.getCustodioFilterId()
            );
            tblIncidencias.setItems(FXCollections.observableArrayList(list));
            if (prevId != null) {
                list.stream()
                        .filter(i -> i.getIdIncidencia() == prevId)
                        .findFirst()
                        .ifPresentOrElse(
                                i -> tblIncidencias.getSelectionModel().select(i),
                                () -> tblIncidencias.getSelectionModel().clearSelection());
            } else {
                tblIncidencias.getSelectionModel().clearSelection();
            }
            lblResumenIncidencias.setText(list.size() + " incidencia(s)");
            actualizarEstadoBotones(tblIncidencias.getSelectionModel().getSelectedItem(),
                    SessionManager.canOperateLoansAndInventory());
        } catch (SQLException ex) {
            AlertUtil.error("Error de consulta", "No se pudieron cargar las incidencias: " + ex.getMessage());
        }
    }

    @FXML
    private void handleNuevaIncidencia() {
        List<Recurso> recursos;
        List<UsuarioSolicitante> usuarios;
        try {
            recursos = recursoDAO.listar("", 0, SessionManager.getCustodioFilterId(), "TODOS", true);
            usuarios = usuarioDAO.listar("", "ESTUDIANTE", true);
        } catch (SQLException ex) {
            AlertUtil.error("Error", ex.getMessage());
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Registrar Incidencia Manual");
        ButtonType btnGuardar = new ButtonType("Registrar Incidencia", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        ComboBox<Recurso> cmbRecurso = new ComboBox<>(FXCollections.observableArrayList(recursos));
        cmbRecurso.setMaxWidth(Double.MAX_VALUE);
        UiUtil.StudentSearchSelector selectorResp = UiUtil.createStudentSearchSelector(
                usuarios, "Buscar estudiante por No. Cuenta o nombre...");
        ComboBox<UsuarioSolicitante> cmbResp = selectorResp.comboBox();
        CheckBox chkSinResponsable = new CheckBox("Sin responsable individual (desgaste natural / falla técnica)");
        chkSinResponsable.selectedProperty().addListener((o, ov, nv) -> {
            selectorResp.searchField().setDisable(nv);
            cmbResp.setDisable(nv);
            if (nv) {
                selectorResp.searchField().clear();
                cmbResp.setValue(null);
            }
        });

        ComboBox<String> cmbTipo = new ComboBox<>(FXCollections.observableArrayList(
                "FALLA_DESGASTE", "DANO_FISICO", "EXTRAVIO_PERDIDA", "RETRASO_DEVOLUCION"));
        UiUtil.applyEnumDisplay(cmbTipo);
        cmbTipo.setMaxWidth(Double.MAX_VALUE);
        cmbTipo.setValue("FALLA_DESGASTE");
        ComboBox<String> cmbSev = new ComboBox<>(FXCollections.observableArrayList("LEVE", "MODERADA", "GRAVE"));
        UiUtil.applyEnumDisplay(cmbSev);
        cmbSev.setMaxWidth(Double.MAX_VALUE);
        cmbSev.setValue("MODERADA");
        ComboBox<String> cmbAccion = new ComboBox<>(FXCollections.observableArrayList(
                "NINGUNA", "ENVIAR_REPARACION", "DAR_DE_BAJA"));
        UiUtil.applyEnumDisplay(cmbAccion);
        cmbAccion.setMaxWidth(Double.MAX_VALUE);
        cmbAccion.setValue("ENVIAR_REPARACION");
        ComboBox<String> cmbResol = new ComboBox<>(FXCollections.observableArrayList(
                "REPARACION_INTERNA", "REPOSICION", "PAGO", "NINGUNA"));
        UiUtil.applyEnumDisplay(cmbResol);
        cmbResol.setMaxWidth(Double.MAX_VALUE);
        cmbResol.setValue("REPARACION_INTERNA");
        TextField txtMonto = new TextField();
        txtMonto.setPromptText("Opcional (L)");
        UiUtil.applyDecimalLimit(txtMonto, 7, 2);
        TextArea txtDesc = new TextArea();
        txtDesc.setPromptText("Describa el daño, falla por desgaste o extravío...");
        txtDesc.setPrefRowCount(3);
        UiUtil.applyMaxLength(txtDesc, 420);

        ImagenRecursoService.EvidencePicker evidencePicker = imagenService.createEvidencePicker(dialog);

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

        grid.add(UiUtil.createField("Recurso afectado *", cmbRecurso), 0, 0, 2, 1);
        grid.add(UiUtil.createField("Estudiante responsable (buscar por No. Cuenta)", selectorResp.container()), 0, 1, 2, 1);
        grid.add(chkSinResponsable, 0, 2, 2, 1);
        grid.add(UiUtil.createField("Tipo de incidencia", cmbTipo), 0, 3);
        grid.add(UiUtil.createField("Severidad", cmbSev), 1, 3);
        grid.add(UiUtil.createField("Acción en inventario", cmbAccion), 0, 4);
        grid.add(UiUtil.createField("Resolución requerida", cmbResol), 1, 4);
        grid.add(UiUtil.createField("Monto estimado (L)", txtMonto), 0, 5);
        grid.add(UiUtil.createField("Descripción detallada *", txtDesc), 0, 6, 2, 1);
        grid.add(evidencePicker.container(), 0, 7, 2, 1);

        CheckBox chkNotificar = new CheckBox("Notificar por correo al responsable (si aplica)");
        chkNotificar.setSelected(false);
        chkNotificar.setDisable(true);
        Runnable syncNotificar = () -> {
            UsuarioSolicitante resp = cmbResp.getValue();
            boolean tieneCorreo = !chkSinResponsable.isSelected()
                    && resp != null
                    && !ValidationUtil.isBlank(resp.getCorreo());
            chkNotificar.setDisable(!tieneCorreo);
            if (!tieneCorreo) {
                chkNotificar.setSelected(false);
            } else if (!chkNotificar.isSelected() && chkNotificar.isDisabled()) {
                chkNotificar.setSelected(true);
            }
        };
        chkSinResponsable.selectedProperty().addListener((o, ov, nv) -> syncNotificar.run());
        cmbResp.valueProperty().addListener((o, ov, nv) -> {
            boolean hab = !chkSinResponsable.isSelected() && nv != null && !ValidationUtil.isBlank(nv.getCorreo());
            chkNotificar.setDisable(!hab);
            chkNotificar.setSelected(hab);
        });
        grid.add(chkNotificar, 0, 8, 2, 1);

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12,
                UiUtil.createSectionCard("!", "Datos de la incidencia", grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(590);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog, "Registrar Incidencia Manual",
                "Reporte de daño, falla por desgaste de vida útil o extravío", btnGuardar);

        UiUtil.installAutoClearError(cmbRecurso, txtDesc, txtMonto);
        UiUtil.attachValidation(dialog, btnGuardar, () -> {
            UiUtil.clearFieldErrors(cmbRecurso, txtDesc, txtMonto);
            List<String> errs = new java.util.ArrayList<>();
            if (cmbRecurso.getValue() == null) {
                UiUtil.markFieldError(cmbRecurso, true);
                errs.add("Seleccione el recurso afectado.");
            }
            if (ValidationUtil.isBlank(txtDesc.getText())) {
                UiUtil.markFieldError(txtDesc, true);
                errs.add("Ingrese una descripción detallada de la incidencia.");
            }
            try {
                BigDecimal monto = ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText());
                if ("PAGO".equals(cmbResol.getValue()) && (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)) {
                    UiUtil.markFieldError(txtMonto, true);
                    errs.add("Para la resolución 'Pago / cobro' ingrese un monto estimado mayor que cero.");
                }
            } catch (IllegalArgumentException ex) {
                UiUtil.markFieldError(txtMonto, true);
                errs.add(ex.getMessage());
            }
            return UiUtil.formatValidationErrors(errs);
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnGuardar) {
            String rutaEvGuardada = null;
            try {
                BigDecimal monto = ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText());
                Integer idResp = (!chkSinResponsable.isSelected() && cmbResp.getValue() != null)
                        ? cmbResp.getValue().getIdUsuario() : null;

                String descFinal = txtDesc.getText().trim();
                File archivoEv = evidencePicker.getSelectedFile();
                if (archivoEv != null) {
                    try {
                        rutaEvGuardada = imagenService.guardarEvidenciaLocal(
                                archivoEv, cmbRecurso.getValue().getNumeroInventario());
                        descFinal = imagenService.adjuntarRutaEvidencia(descFinal, rutaEvGuardada);
                    } catch (IOException ioEx) {
                        AlertUtil.error("Error al guardar evidencia", ioEx.getMessage());
                        return;
                    }
                }

                int idNueva = incidenciaDAO.registrarManual(
                        cmbRecurso.getValue().getIdRecurso(),
                        idResp,
                        SessionManager.getCurrentCustodio().getIdCustodio(),
                        cmbTipo.getValue(),
                        cmbSev.getValue(),
                        descFinal,
                        cmbAccion.getValue(),
                        cmbResol.getValue(),
                        monto
                );
                cargarIncidencias();
                AlertUtil.success("Incidencia Registrada",
                        "¡Incidencia #" + idNueva + " registrada exitosamente!",
                        "Recurso: " + cmbRecurso.getValue().getNumeroInventario() + " — " + cmbRecurso.getValue().getNombre()
                                + "\nTipo: " + UiUtil.formatEnum(cmbTipo.getValue())
                                + " · Severidad: " + UiUtil.formatEnum(cmbSev.getValue()) + ".");
                if (chkNotificar.isSelected() && idResp != null) {
                    try {
                        incidenciaDAO.listar("TODOS", "TODOS", SessionManager.getCustodioFilterId()).stream()
                                .filter(i -> i.getIdIncidencia() == idNueva)
                                .findFirst()
                                .ifPresent(this::enviarNotificacionIncidencia);
                    } catch (SQLException notifEx) {
                        UiUtil.showToast("Incidencia registrada, pero no se pudo preparar el correo: " + notifEx.getMessage(),
                                UiUtil.ToastType.WARNING);
                    }
                }
            } catch (SQLException ex) {
                imagenService.eliminarArchivoSilencioso(rutaEvGuardada);
                AlertUtil.error("Error", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleVerEvidencia() {
        Incidencia sel = tblIncidencias.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione una incidencia de la tabla para ver su evidencia.");
            return;
        }
        Optional<String> optEv = imagenService.extraerRutaEvidencia(sel.getDescripcion());
        if (optEv.isEmpty()) {
            AlertUtil.info("Sin evidencia fotográfica", "Esta incidencia no tiene una fotografía de evidencia adjunta.");
            return;
        }
        String rutaRef = null;
        try {
            rutaRef = recursoDAO.listar(sel.getNumeroInventario(), 0, 0, "TODOS", false).stream()
                    .filter(r -> r.getIdRecurso() == sel.getIdRecurso())
                    .map(Recurso::getImagenRuta)
                    .findFirst().orElse(null);
        } catch (SQLException ignored) {
        }
        imagenService.mostrarVisorComparativo(
                "Evidencia de Incidencia #" + sel.getIdIncidencia(),
                sel.getNumeroInventario() + " — " + sel.getRecursoNombre(),
                rutaRef,
                optEv.get(),
                sel.getDescripcion()
        );
    }

    @FXML
    private void handleNotificarCorreo() {
        if (!SessionManager.canOperateLoansAndInventory()) {
            return;
        }
        Incidencia sel = tblIncidencias.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione una incidencia de la tabla para notificar por correo.");
            return;
        }
        if (sel.getIdResponsableUsuario() == null) {
            AlertUtil.warning("Sin responsable individual",
                    "Esta incidencia corresponde a uso o desgaste interno sin estudiante responsable asignado.");
            return;
        }
        if (ValidationUtil.isBlank(sel.getResponsableCorreo())) {
            AlertUtil.warning("Correo no registrado",
                    "El estudiante responsable no tiene un correo electrónico registrado.");
            return;
        }
        enviarNotificacionIncidencia(sel);
    }

    private void enviarNotificacionIncidencia(Incidencia inc) {
        UiUtil.showToast("Generando notificación de incidencia #" + inc.getIdIncidencia() + "...", UiUtil.ToastType.INFO);
        notificacionService.notificarIncidencia(inc, res -> {
            if (res.esExitoso()) {
                UiUtil.showToast(res.mensaje(), UiUtil.ToastType.SUCCESS);
                if (!res.enviadoPorSmtp() && res.archivoVistaPrevia() != null) {
                    try {
                        notificacionService.getHtmlService().abrirEnNavegador(res.archivoVistaPrevia());
                    } catch (IOException openEx) {
                        UiUtil.showToast("Vista previa generada, pero no se pudo abrir automáticamente: " + openEx.getMessage(),
                                UiUtil.ToastType.WARNING);
                    }
                }
            } else {
                AlertUtil.warning("Error al notificar incidencia", res.error());
            }
        });
    }

    @FXML
    private void handleResolverIncidencia() {
        Incidencia sel = tblIncidencias.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.warning("Selección requerida", "Seleccione una incidencia de la tabla.");
            return;
        }
        if (!SessionManager.canManageCustodio(sel.getIdCustodioRecurso())) {
            AlertUtil.warning("Custodia descentralizada",
                    "Solo el custodio del recurso o Jefatura puede actualizar o resolver esta incidencia.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Seguimiento / Resolución de Incidencia #" + sel.getIdIncidencia());
        ButtonType btnAplicar = new ButtonType("Guardar Resolución", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAplicar, ButtonType.CANCEL);

        ComboBox<String> cmbEstado = new ComboBox<>(FXCollections.observableArrayList(
                "ABIERTA", "EN_SEGUIMIENTO", "RESUELTA"));
        UiUtil.applyEnumDisplay(cmbEstado);
        cmbEstado.setMaxWidth(Double.MAX_VALUE);
        cmbEstado.setValue("RESUELTA");

        ComboBox<String> cmbResol = new ComboBox<>(FXCollections.observableArrayList(
                "REPOSICION", "PAGO", "REPARACION_INTERNA", "NINGUNA"));
        UiUtil.applyEnumDisplay(cmbResol);
        cmbResol.setMaxWidth(Double.MAX_VALUE);
        cmbResol.setValue(sel.getResolucionRequerida());

        TextField txtMonto = new TextField(sel.getMontoEstimado() == null ? "" : sel.getMontoEstimado().toPlainString());
        UiUtil.applyDecimalLimit(txtMonto, 7, 2);
        TextArea txtObs = new TextArea(sel.getObservacionesResolucion() == null ? "" : sel.getObservacionesResolucion());
        txtObs.setPromptText("Documente reposición, comprobante de pago o reparación realizada...");
        txtObs.setPrefRowCount(3);
        UiUtil.applyMaxLength(txtObs, 500);
        CheckBox chkRestaurar = new CheckBox("Reincorporar recurso como Disponible (si estaba en reparación)");
        Runnable syncRestaurar = () -> {
            boolean esResuelta = "RESUELTA".equals(cmbEstado.getValue());
            chkRestaurar.setDisable(!esResuelta);
            if (!esResuelta) {
                chkRestaurar.setSelected(false);
            }
        };
        syncRestaurar.run();
        cmbEstado.valueProperty().addListener((o, ov, nv) -> syncRestaurar.run());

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

        grid.add(UiUtil.createField("Nuevo Estado", cmbEstado), 0, 0);
        grid.add(UiUtil.createField("Resolución aplicada", cmbResol), 1, 0);
        grid.add(UiUtil.createField("Monto (L)", txtMonto), 0, 1);
        grid.add(UiUtil.createField("Observaciones de resolución", txtObs), 0, 2, 2, 1);
        grid.add(chkRestaurar, 0, 3, 2, 1);

        Label lblErr = UiUtil.createInlineErrorLabel();
        VBox box = new VBox(12);

        Optional<String> optEv = imagenService.extraerRutaEvidencia(sel.getDescripcion());
        if (optEv.isPresent()) {
            StackPane boxEvMini = new StackPane();
            boxEvMini.getStyleClass().add("image-preview-frame");
            Image imgEv = imagenService.cargarImagen(optEv.get(), 78, 58).orElse(null);
            imagenService.renderPreviewEnMarco(boxEvMini, imgEv, 78, 58, "Evid.", false);

            Label lblEvDesc = new Label(imagenService.limpiarDescripcionSinTag(sel.getDescripcion()));
            lblEvDesc.getStyleClass().add("form-hint");
            lblEvDesc.setWrapText(true);
            HBox.setHgrow(lblEvDesc, Priority.ALWAYS);

            Button btnVerComp = new Button("Ver comparativa");
            UiUtil.styleInlineButton(btnVerComp, "btn-ghost");
            btnVerComp.setOnAction(ev -> {
                String rutaRef = null;
                try {
                    rutaRef = recursoDAO.listar(sel.getNumeroInventario(), 0, 0, "TODOS", false).stream()
                            .filter(r -> r.getIdRecurso() == sel.getIdRecurso())
                            .map(Recurso::getImagenRuta)
                            .findFirst().orElse(null);
                } catch (SQLException ignored) {
                }
                imagenService.mostrarVisorComparativo(
                        "Evidencia de Incidencia #" + sel.getIdIncidencia(),
                        sel.getNumeroInventario() + " — " + sel.getRecursoNombre(),
                        rutaRef, optEv.get(), sel.getDescripcion());
            });

            HBox rowEv = new HBox(10, boxEvMini, lblEvDesc, btnVerComp);
            rowEv.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            VBox cardEv = UiUtil.createSectionCard("F", "Evidencia fotográfica adjunta", rowEv);
            box.getChildren().add(cardEv);
        }

        box.getChildren().addAll(
                UiUtil.createSectionCard("R", "Resolución y reincorporación de recurso", grid),
                lblErr
        );
        box.setPadding(new Insets(14));
        box.setPrefWidth(580);
        dialog.getDialogPane().setContent(box);

        UiUtil.styleDialog(dialog, "Seguimiento / Resolución #" + sel.getIdIncidencia(),
                sel.getNumeroInventario() + " — " + sel.getRecursoNombre(), btnAplicar);

        UiUtil.installAutoClearError(txtMonto);
        UiUtil.attachValidation(dialog, btnAplicar, () -> {
            UiUtil.clearFieldErrors(txtMonto);
            try {
                BigDecimal monto = ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText());
                if ("PAGO".equals(cmbResol.getValue()) && "RESUELTA".equals(cmbEstado.getValue())
                        && (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0)) {
                    UiUtil.markFieldError(txtMonto, true);
                    return "Para resolver con 'Pago / cobro' ingrese un monto mayor que cero.";
                }
            } catch (IllegalArgumentException ex) {
                UiUtil.markFieldError(txtMonto, true);
                return ex.getMessage();
            }
            return null;
        }, lblErr);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == btnAplicar) {
            try {
                BigDecimal monto = ValidationUtil.parseOptionalNonNegativeDecimal(txtMonto.getText());
                incidenciaDAO.resolver(
                        sel.getIdIncidencia(),
                        SessionManager.getCurrentCustodio().getIdCustodio(),
                        cmbEstado.getValue(),
                        cmbResol.getValue(),
                        monto,
                        ValidationUtil.safeTrim(txtObs.getText()),
                        chkRestaurar.isSelected()
                );
                cargarIncidencias();
                AlertUtil.success("Incidencia Actualizada",
                        "¡Seguimiento guardado exitosamente!",
                        "Incidencia #" + sel.getIdIncidencia() + " (" + sel.getNumeroInventario() + ")"
                                + "\nEstado actual: " + UiUtil.formatEnum(cmbEstado.getValue()) + ".");
            } catch (SQLException ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        }
    }
}
