package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.model.DetallePrestamo;
import hn.unah.choluteca.lab.model.Prestamo;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.UiUtil;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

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

        return applyPlaceholders(template, Map.ofEntries(
                Map.entry("CODIGO_PRESTAMO", escapeHtml(prestamo.getCodigoPrestamo())),
                Map.entry("ESTADO_PRESTAMO", escapeHtml(UiUtil.formatEnum(prestamo.getEstadoPrestamo()))),
                Map.entry("SOLICITANTE_NOMBRE", escapeHtml(prestamo.getSolicitanteNombre())),
                Map.entry("SOLICITANTE_ID", escapeHtml(prestamo.getSolicitanteIdentificador())),
                Map.entry("SOLICITANTE_CARRERA", escapeHtml(orDash(prestamo.getSolicitanteCarrera()))),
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

    public Path imprimirDocumento(String baseName, String htmlContent) throws IOException {
        Path file = guardarHtml(OUTPUT_DIR, baseName, htmlContent);
        String printUri = file.toAbsolutePath().toUri().toString() + "#imprimir";
        abrirUriEnNavegador(printUri, file);
        return file;
    }

    public Optional<Path> guardarComoPdfConDialogo(Window owner, String defaultFileName, String htmlContent)
            throws IOException {
        String normalized = (defaultFileName == null || defaultFileName.isBlank()) ? "documento.pdf" : defaultFileName;
        if (!normalized.toLowerCase().endsWith(".pdf")) {
            normalized += ".pdf";
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar documento en PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documentos PDF (*.pdf)", "*.pdf"));
        chooser.setInitialFileName(normalized);
        File chosen = chooser.showSaveDialog(owner);
        if (chosen == null) {
            return Optional.empty();
        }
        Path targetPdf = chosen.toPath();
        if (!targetPdf.getFileName().toString().toLowerCase().endsWith(".pdf")) {
            targetPdf = targetPdf.resolveSibling(targetPdf.getFileName() + ".pdf");
        }
        generarPdfDesdeHtml(htmlContent, targetPdf);
        return Optional.of(targetPdf);
    }

    public void generarPdfDesdeHtml(String htmlContent, Path targetPdf) throws IOException {
        Path browser = localizarNavegadorChromium()
                .orElseThrow(() -> new IOException(
                        "No se encontró Microsoft Edge ni Google Chrome instalado para exportar el archivo PDF."));
        if (targetPdf.getParent() != null) {
            Files.createDirectories(targetPdf.getParent());
        }
        Path tempHtml = Files.createTempFile("wirecore_pdf_", ".html");
        Path tempProfile = Files.createTempDirectory("wirecore_pdf_prof_");
        Path tempLog = Files.createTempFile("wirecore_pdf_log_", ".txt");
        try {
            Files.writeString(tempHtml, htmlContent, StandardCharsets.UTF_8);
            ProcessBuilder pb = new ProcessBuilder(
                    browser.toAbsolutePath().toString(),
                    "--headless=new",
                    "--disable-gpu",
                    "--no-first-run",
                    "--no-default-browser-check",
                    "--user-data-dir=" + tempProfile.toAbsolutePath(),
                    "--no-pdf-header-footer",
                    "--print-to-pdf=" + targetPdf.toAbsolutePath(),
                    tempHtml.toAbsolutePath().toUri().toString()
            );
            pb.redirectErrorStream(true);
            pb.redirectOutput(tempLog.toFile());
            Process proc = pb.start();
            boolean finished;
            try {
                finished = proc.waitFor(25, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                proc.destroyForcibly();
                throw new IOException("La exportación a PDF fue interrumpida.", ex);
            }
            if (!finished) {
                proc.destroyForcibly();
                throw new IOException("La exportación a PDF excedió el tiempo de espera.");
            }
            if (proc.exitValue() != 0 || !Files.exists(targetPdf) || Files.size(targetPdf) == 0) {
                String output = Files.exists(tempLog) ? Files.readString(tempLog, StandardCharsets.UTF_8) : "";
                throw new IOException("No se pudo generar el archivo PDF"
                        + (output.isBlank() ? "." : ": " + output.trim()));
            }
        } finally {
            Files.deleteIfExists(tempHtml);
            Files.deleteIfExists(tempLog);
            deleteDirectoryQuietly(tempProfile);
        }
    }

    private static void deleteDirectoryQuietly(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }

    private Optional<Path> localizarNavegadorChromium() {
        List<String> candidates = List.of(
                "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe",
                "C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe",
                "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
                "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe"
        );
        for (String path : candidates) {
            Path p = Path.of(path);
            if (Files.isExecutable(p)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    public void abrirEnNavegador(Path htmlFile) throws IOException {
        if (htmlFile == null) {
            return;
        }
        abrirUriEnNavegador(htmlFile.toAbsolutePath().toUri().toString(), htmlFile);
    }

    private void abrirUriEnNavegador(String uriStr, Path fallbackFile) throws IOException {
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.BROWSE)) {
                try {
                    desktop.browse(URI.create(uriStr));
                    return;
                } catch (IOException ignored) {
                    // Fallback para entornos Windows donde Desktop.browse falla
                }
            }
        }
        String target = fallbackFile != null ? fallbackFile.toAbsolutePath().toString() : uriStr;
        new ProcessBuilder("cmd", "/c", "start", "", target).start();
    }

    public void abrirArchivo(Path file) throws IOException {
        if (file == null) {
            return;
        }
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.OPEN)) {
                try {
                    desktop.open(file.toFile());
                    return;
                } catch (IOException ignored) {
                    // Fallback Windows
                }
            }
        }
        new ProcessBuilder("cmd", "/c", "start", "", file.toAbsolutePath().toString()).start();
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
