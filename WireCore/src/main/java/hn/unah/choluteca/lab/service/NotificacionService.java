package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.model.DetallePrestamo;
import hn.unah.choluteca.lab.model.Incidencia;
import hn.unah.choluteca.lab.model.Prestamo;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.UiUtil;
import javafx.application.Platform;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Orquestador de notificaciones de dominio (préstamos, recordatorios de vencimiento e incidencias)
 * que construye correos HTML5 y los despacha en segundo plano regresando al hilo JavaFX.
 */
public final class NotificacionService {

    private final HtmlTemplateService htmlService;
    private final EmailService emailService;
    private final ImagenRecursoService imagenService;

    public NotificacionService() {
        this.htmlService = new HtmlTemplateService();
        this.emailService = new EmailService(this.htmlService);
        this.imagenService = new ImagenRecursoService();
    }

    public HtmlTemplateService getHtmlService() {
        return htmlService;
    }

    public void notificarNuevoPrestamo(Prestamo prestamo, List<DetallePrestamo> detalles,
                                       Consumer<EmailService.EmailResult> uiCallback) {
        if (prestamo == null) {
            return;
        }
        String subject = "[WireCore UNAH] Comprobante de Préstamo " + prestamo.getCodigoPrestamo();
        String mensaje = "Se ha autorizado un préstamo de recursos del Laboratorio de Informática y Redes "
                + "con fecha límite de entrega el " + DateTimeUtil.format(prestamo.getFechaHoraLimite()) + ".";
        String tabla = buildTablaRecursosEmail(detalles);

        String alerta = prestamo.getDocenteResponsableNombre() != null
                ? buildAlertBox("#FFFBEB", "#FFC72C", "#78350F",
                "Respaldo docente asignado: " + HtmlTemplateService.escapeHtml(prestamo.getDocenteResponsableNombre()))
                : "";

        dispatchMail(
                prestamo.getSolicitanteCorreo(),
                prestamo.getDocenteResponsableCorreo(),
                subject,
                "PRÉSTAMO ACTIVO", "#00529B",
                "Comprobante de Préstamo " + prestamo.getCodigoPrestamo(),
                prestamo.getSolicitanteNombre(),
                mensaje, alerta, tabla,
                "prestamo_" + prestamo.getCodigoPrestamo(),
                uiCallback
        );
    }

    public void notificarRecordatorioPrestamo(Prestamo prestamo, List<DetallePrestamo> detalles,
                                              Consumer<EmailService.EmailResult> uiCallback) {
        if (prestamo == null) {
            return;
        }
        boolean vencido = "VENCIDO".equals(prestamo.getEstadoPrestamo());
        String subject = (vencido ? "[URGENTE · VENCIDO] " : "[Recordatorio] ")
                + "Devolución de préstamo " + prestamo.getCodigoPrestamo();
        String mensaje = vencido
                ? "El préstamo " + prestamo.getCodigoPrestamo() + " superó la fecha y hora límite de devolución ("
                + DateTimeUtil.format(prestamo.getFechaHoraLimite()) + "). Por favor devuelva el equipo de inmediato."
                : "Le recordamos que su préstamo " + prestamo.getCodigoPrestamo() + " vence el "
                + DateTimeUtil.format(prestamo.getFechaHoraLimite()) + ".";

        String alerta = vencido
                ? buildAlertBox("#FEF2F2", "#EF4444", "#991B1B",
                "BLOQUEO ACTIVO: Mientras este préstamo siga vencido no podrá solicitar nuevos recursos en el laboratorio.")
                : "";

        dispatchMail(
                prestamo.getSolicitanteCorreo(),
                prestamo.getDocenteResponsableCorreo(),
                subject,
                vencido ? "PRÉSTAMO VENCIDO" : "RECORDATORIO",
                vencido ? "#DC2626" : "#B45309",
                "Aviso de Devolución · " + prestamo.getCodigoPrestamo(),
                prestamo.getSolicitanteNombre(),
                mensaje, alerta, buildTablaRecursosEmail(detalles),
                "recordatorio_" + prestamo.getCodigoPrestamo(),
                uiCallback
        );
    }

    public void notificarIncidencia(Incidencia inc, Consumer<EmailService.EmailResult> uiCallback) {
        if (inc == null) {
            return;
        }
        String subject = "[WireCore UNAH] Incidencia #" + inc.getIdIncidencia()
                + " — " + inc.getNumeroInventario();
        String destinatario = inc.getResponsableNombre() != null
                ? inc.getResponsableNombre()
                : "Responsable / Custodio";
        String mensaje = "Se registró una incidencia de tipo '" + UiUtil.formatEnum(inc.getTipoIncidencia())
                + "' sobre el recurso " + inc.getNumeroInventario() + " — " + inc.getRecursoNombre() + ".";

        boolean abierta = !"RESUELTA".equals(inc.getEstadoIncidencia());
        boolean conEstudiante = inc.getIdResponsableUsuario() != null;
        String alerta;
        if (abierta && conEstudiante) {
            alerta = buildAlertBox("#FEF2F2", "#EF4444", "#991B1B",
                    "BLOQUEO ACTIVO: Nuevos préstamos quedan bloqueados hasta resolver esta incidencia ("
                            + HtmlTemplateService.escapeHtml(UiUtil.formatEnum(inc.getResolucionRequerida())) + ").");
        } else if (abierta) {
            alerta = buildAlertBox("#FFFBEB", "#FFC72C", "#78350F",
                    "SEGUIMIENTO TÉCNICO: Incidencia abierta en revisión ("
                            + HtmlTemplateService.escapeHtml(UiUtil.formatEnum(inc.getResolucionRequerida())) + ").");
        } else {
            alerta = buildAlertBox("#ECFDF5", "#10B981", "#065F46",
                    "Incidencia marcada como resuelta.");
        }

        String descLimpia = imagenService.limpiarDescripcionSinTag(inc.getDescripcion());
        String monto = inc.getMontoEstimado() == null ? "—" : "L " + inc.getMontoEstimado().toPlainString();
        String tabla = "<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\" "
                + "style=\"border-collapse:collapse;border:1px solid #E2E8F0;margin-top:10px;font-size:13px;\">"
                + "<tr><td style=\"padding:8px;background:#F8FAFC;font-weight:bold;border-bottom:1px solid #E2E8F0;\">Severidad</td>"
                + "<td style=\"padding:8px;border-bottom:1px solid #E2E8F0;\">" + HtmlTemplateService.escapeHtml(UiUtil.formatEnum(inc.getSeveridad())) + "</td></tr>"
                + "<tr><td style=\"padding:8px;background:#F8FAFC;font-weight:bold;border-bottom:1px solid #E2E8F0;\">Resolución</td>"
                + "<td style=\"padding:8px;border-bottom:1px solid #E2E8F0;\">" + HtmlTemplateService.escapeHtml(UiUtil.formatEnum(inc.getResolucionRequerida())) + " (" + HtmlTemplateService.escapeHtml(monto) + ")</td></tr>"
                + "<tr><td style=\"padding:8px;background:#F8FAFC;font-weight:bold;\">Descripción</td>"
                + "<td style=\"padding:8px;\">" + HtmlTemplateService.escapeHtml(descLimpia) + "</td></tr>"
                + "</table>";

        dispatchMail(
                inc.getResponsableCorreo(),
                null,
                subject,
                UiUtil.formatEnum(inc.getEstadoIncidencia()).toUpperCase(),
                abierta ? "#DC2626" : "#059669",
                "Notificación de Incidencia #" + inc.getIdIncidencia(),
                destinatario,
                mensaje, alerta, tabla,
                "incidencia_" + inc.getIdIncidencia(),
                uiCallback
        );
    }

    public void enviarCorreoPrueba(String destino, Consumer<EmailService.EmailResult> uiCallback) {
        String alerta = buildAlertBox("#FFFBEB", "#FFC72C", "#78350F",
                "Prueba de conexión SMTP ejecutada correctamente desde WireCore · UNAH Choluteca.");
        dispatchMail(
                destino, null,
                "[WireCore UNAH] Correo de prueba SMTP",
                "PRUEBA SMTP", "#002855",
                "Verificación de Correo Electrónico",
                "Administrador / Custodio",
                "Si estás leyendo este mensaje, el servidor SMTP de WireCore está listo para enviar comprobantes y alertas reales.",
                alerta, "",
                "prueba_smtp",
                uiCallback
        );
    }

    private void dispatchMail(String to, String cc, String subject, String badge, String badgeColor,
                              String titulo, String destinatarioNombre, String mensajePrincipal,
                              String alertaHtml, String tablaHtml, String prefix,
                              Consumer<EmailService.EmailResult> uiCallback) {
        try {
            String html = htmlService.renderCorreoNotificacion(
                    badge, badgeColor, titulo, destinatarioNombre, mensajePrincipal, alertaHtml, tablaHtml);
            emailService.enviarHtmlAsync(to, cc, subject, html, prefix, result -> {
                if (uiCallback != null) {
                    Platform.runLater(() -> uiCallback.accept(result));
                }
            });
        } catch (IOException ex) {
            if (uiCallback != null) {
                Platform.runLater(() -> uiCallback.accept(
                        new EmailService.EmailResult(false, null, null, ex.getMessage())));
            }
        }
    }

    private String buildTablaRecursosEmail(List<DetallePrestamo> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\" ")
                .append("style=\"border-collapse:collapse;border:1px solid #E2E8F0;margin-top:12px;font-size:12.5px;\">")
                .append("<thead><tr style=\"background:#F1F5F9;color:#002855;\">")
                .append("<th style=\"padding:8px;text-align:left;border-bottom:1px solid #E2E8F0;\">Inventario</th>")
                .append("<th style=\"padding:8px;text-align:left;border-bottom:1px solid #E2E8F0;\">Recurso</th>")
                .append("<th style=\"padding:8px;text-align:left;border-bottom:1px solid #E2E8F0;\">Cant.</th>")
                .append("<th style=\"padding:8px;text-align:left;border-bottom:1px solid #E2E8F0;\">Estado</th>")
                .append("</tr></thead><tbody>");
        for (DetallePrestamo d : detalles) {
            sb.append("<tr>")
                    .append("<td style=\"padding:7px 8px;border-bottom:1px solid #E2E8F0;\"><strong>")
                    .append(HtmlTemplateService.escapeHtml(d.getNumeroInventario())).append("</strong></td>")
                    .append("<td style=\"padding:7px 8px;border-bottom:1px solid #E2E8F0;\">")
                    .append(HtmlTemplateService.escapeHtml(d.getRecursoNombre())).append("</td>")
                    .append("<td style=\"padding:7px 8px;border-bottom:1px solid #E2E8F0;\">")
                    .append(d.getCantidadPrestada()).append("</td>")
                    .append("<td style=\"padding:7px 8px;border-bottom:1px solid #E2E8F0;\">")
                    .append(HtmlTemplateService.escapeHtml(UiUtil.formatEnum(d.getEstadoFisicoEntrega()))).append("</td>")
                    .append("</tr>");
        }
        sb.append("</tbody></table>");
        return sb.toString();
    }

    private String buildAlertBox(String bg, String borderColor, String textColor, String text) {
        return "<div style=\"background:" + bg + ";border:1px solid " + borderColor
                + ";border-left:4px solid " + borderColor + ";border-radius:7px;padding:10px 12px;"
                + "margin:12px 0;color:" + textColor + ";font-size:13px;\">" + text + "</div>";
    }
}
