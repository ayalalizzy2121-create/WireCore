package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.model.DetallePrestamo;
import hn.unah.choluteca.lab.model.Prestamo;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.UiUtil;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Servicio responsable de renderizar documentos HTML5 institucionales UNAH desde plantillas
 * y abrirlos en el navegador del sistema para visualización o impresión a PDF.
 */
public final class HtmlTemplateService {

    private static final Path OUTPUT_DIR = Path.of("reportes_html");

    public String renderComprobantePrestamo(Prestamo prestamo, List<DetallePrestamo> detalles) throws IOException {
        String template = loadTemplate("/templates/comprobante_prestamo.html");

        StringBuilder filas = new StringBuilder();
        for (DetallePrestamo d : detalles) {
            filas.append("<tr>")
                    .append("<td><strong>").append(escapeHtml(d.getNumeroInventario())).append("</strong></td>")
                    .append("<td>").append(escapeHtml(d.getRecursoNombre())).append("</td>")
                    .append("<td>").append(escapeHtml(d.getCustodioRecursoNombre())).append("</td>")
                    .append("<td>").append(d.getCantidadPrestada()).append("</td>")
                    .append("<td>").append(escapeHtml(UiUtil.formatEnum(d.getEstadoFisicoEntrega()))).append("</td>")
                    .append("<td>").append(escapeHtml(orDash(d.getObservacionesEntrega()))).append("</td>")
                    .append("<td>").append(d.isDevuelto()
                            ? escapeHtml(UiUtil.formatEnum(d.getEstadoFisicoDevolucion()))
                            : "Pendiente").append("</td>")
                    .append("</tr>\n");
        }

        String excepcionHtml = "";
        if (prestamo.isEsExcepcionMultidia()) {
            excepcionHtml = "<div class=\"notice-gold\"><strong>Excepción multi-día autorizada:</strong> "
                    + escapeHtml(orDash(prestamo.getJustificacionExcepcion())) + "</div>";
        }

        String docenteResp = prestamo.getDocenteResponsableNombre() != null
                ? prestamo.getDocenteResponsableNombre()
                : "No requerido";
        String docenteFirma = prestamo.getDocenteResponsableNombre() != null
                ? prestamo.getDocenteResponsableNombre()
                : "N/A";

        return applyPlaceholders(template, Map.ofEntries(
                Map.entry("CODIGO_PRESTAMO", escapeHtml(prestamo.getCodigoPrestamo())),
                Map.entry("ESTADO_PRESTAMO", escapeHtml(UiUtil.formatEnum(prestamo.getEstadoPrestamo()))),
                Map.entry("SOLICITANTE_NOMBRE", escapeHtml(prestamo.getSolicitanteNombre())),
                Map.entry("SOLICITANTE_ID", escapeHtml(prestamo.getSolicitanteIdentificador())),
                Map.entry("SOLICITANTE_TIPO", escapeHtml(UiUtil.formatEnum(prestamo.getSolicitanteTipo()))),
                Map.entry("SOLICITANTE_CARRERA", escapeHtml(orDash(prestamo.getSolicitanteCarrera()))),
                Map.entry("DOCENTE_RESPONSABLE", escapeHtml(docenteResp)),
                Map.entry("DOCENTE_FIRMA", escapeHtml(docenteFirma)),
                Map.entry("CUSTODIO_AUTORIZA", escapeHtml(prestamo.getCustodioAutorizaNombre())),
                Map.entry("FECHA_SALIDA", escapeHtml(DateTimeUtil.format(prestamo.getFechaHoraSalida()))),
                Map.entry("FECHA_LIMITE", escapeHtml(DateTimeUtil.format(prestamo.getFechaHoraLimite()))),
                Map.entry("PROPOSITO", escapeHtml(orDash(prestamo.getProposito()))),
                Map.entry("BLOQUE_EXCEPCION", excepcionHtml),
                Map.entry("FILAS_DETALLE", filas.toString()),
                Map.entry("FECHA_GENERACION", escapeHtml(DateTimeUtil.format(LocalDateTime.now())))
        ));
    }

    public String renderReporteTabla(String titulo, String subtitulo,
                                     List<String> headers, List<List<String>> rows) throws IOException {
        String template = loadTemplate("/templates/reporte_tabla.html");

        StringBuilder ths = new StringBuilder();
        for (String h : headers) {
            ths.append("<th>").append(escapeHtml(h)).append("</th>");
        }

        StringBuilder trs = new StringBuilder();
        for (List<String> row : rows) {
            trs.append("<tr>");
            for (String cell : row) {
                trs.append("<td>").append(escapeHtml(orDash(cell))).append("</td>");
            }
            trs.append("</tr>\n");
        }

        return applyPlaceholders(template, Map.of(
                "TITULO_REPORTE", escapeHtml(titulo),
                "SUBTITULO_REPORTE", escapeHtml(subtitulo),
                "TOTAL_REGISTROS", String.valueOf(rows.size()),
                "CABECERAS", ths.toString(),
                "FILAS", trs.toString(),
                "FECHA_GENERACION", escapeHtml(DateTimeUtil.format(LocalDateTime.now()))
        ));
    }

    public String renderCorreoNotificacion(String badgeTipo, String badgeColor, String titulo,
                                           String destinatarioNombre, String mensajePrincipal,
                                           String alertaHtml, String tablaDetalleHtml) throws IOException {
        String template = loadTemplate("/templates/correo_notificacion.html");
        return applyPlaceholders(template, Map.of(
                "BADGE_TIPO", escapeHtml(badgeTipo),
                "BADGE_COLOR", escapeHtml(badgeColor),
                "TITULO", escapeHtml(titulo),
                "DESTINATARIO_NOMBRE", escapeHtml(destinatarioNombre),
                "MENSAJE_PRINCIPAL", escapeHtml(mensajePrincipal),
                "ALERTA_HTML", alertaHtml == null ? "" : alertaHtml,
                "TABLA_DETALLE_HTML", tablaDetalleHtml == null ? "" : tablaDetalleHtml,
                "FECHA_GENERACION", escapeHtml(DateTimeUtil.format(LocalDateTime.now()))
        ));
    }

    public Path guardarHtml(Path directory, String fileName, String htmlContent) throws IOException {
        Files.createDirectories(directory);
        String sanitized = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (!sanitized.toLowerCase().endsWith(".html")) {
            sanitized += ".html";
        }
        Path target = directory.resolve(sanitized);
        Files.writeString(target, htmlContent, StandardCharsets.UTF_8);
        return target;
    }

    public Path guardarYAbrirEnNavegador(String baseName, String htmlContent) throws IOException {
        Path file = guardarHtml(OUTPUT_DIR, baseName, htmlContent);
        abrirEnNavegador(file);
        return file;
    }

    public void abrirEnNavegador(Path htmlFile) throws IOException {
        if (htmlFile == null) {
            return;
        }
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.BROWSE)) {
                try {
                    desktop.browse(htmlFile.toAbsolutePath().toUri());
                    return;
                } catch (IOException ignored) {
                    // Fallback para entornos Windows donde Desktop.browse falla
                }
            }
        }
        new ProcessBuilder("cmd", "/c", "start", "", htmlFile.toAbsolutePath().toString()).start();
    }

    public static String escapeHtml(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String orDash(String value) {
        return (value == null || value.isBlank()) ? "—" : value;
    }

    private String loadTemplate(String resourcePath) throws IOException {
        try (InputStream in = HtmlTemplateService.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Plantilla HTML no encontrada en recursos: " + resourcePath);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String applyPlaceholders(String template, Map<String, String> values) {
        String result = template;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue() == null ? "" : entry.getValue());
        }
        return result;
    }
}
