package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.model.DetallePrestamo;
import hn.unah.choluteca.lab.model.Prestamo;
import hn.unah.choluteca.lab.util.DateTimeUtil;
import hn.unah.choluteca.lab.util.UiUtil;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.Scene;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Servicio responsable de renderizar documentos HTML5 institucionales UNAH desde plantillas
 * y abrirlos en el navegador del sistema para visualización o impresión a PDF.
 */
public final class HtmlTemplateService {

    private static final Path OUTPUT_DIR = Path.of("reportes_html");
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{([A-Z0-9_]+)\\}\\}");

    public String renderComprobantePrestamo(Prestamo prestamo, List<DetallePrestamo> detalles) throws IOException {
        if (prestamo == null) {
            throw new IOException("No hay datos de préstamo para generar el comprobante.");
        }
        String template = loadTemplate("/templates/comprobante_prestamo.html");
        List<DetallePrestamo> safeDetalles = detalles == null ? Collections.emptyList() : detalles;

        StringBuilder filas = new StringBuilder();
        if (safeDetalles.isEmpty()) {
            filas.append("<tr><td colspan=\"6\" style=\"text-align:center;color:#64748B;font-style:italic;\">Sin recursos asociados.</td></tr>\n");
        } else {
            for (DetallePrestamo d : safeDetalles) {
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
        List<String> safeHeaders = headers == null ? Collections.emptyList() : headers;
        List<List<String>> safeRows = rows == null ? Collections.emptyList() : rows;

        StringBuilder ths = new StringBuilder();
        for (String h : safeHeaders) {
            ths.append("<th>").append(escapeHtml(h)).append("</th>");
        }

        StringBuilder trs = new StringBuilder();
        if (safeRows.isEmpty()) {
            int cols = Math.max(1, safeHeaders.size());
            trs.append("<tr><td colspan=\"").append(cols)
                    .append("\" style=\"text-align:center;color:#64748B;font-style:italic;\">No hay registros para mostrar.</td></tr>\n");
        } else {
            for (List<String> row : safeRows) {
                trs.append("<tr>");
                if (row != null) {
                    for (String cell : row) {
                        trs.append("<td>").append(escapeHtml(orDash(cell))).append("</td>");
                    }
                }
                trs.append("</tr>\n");
            }
        }

        return applyPlaceholders(template, Map.of(
                "TITULO_REPORTE", escapeHtml(titulo),
                "SUBTITULO_REPORTE", escapeHtml(subtitulo),
                "TOTAL_REGISTROS", String.valueOf(safeRows.size()),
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
        String printableHtml = injectAutoPrintScript(htmlContent);
        Path file = guardarHtml(OUTPUT_DIR, (baseName == null ? "documento" : baseName) + "_imprimir", printableHtml);
        abrirEnNavegador(file);
        return file;
    }

    private static String injectAutoPrintScript(String htmlContent) {
        if (htmlContent == null) {
            return "";
        }
        String script = "<script>window.addEventListener('load',function(){setTimeout(function(){window.print();},250);});</script>";
        int idx = htmlContent.lastIndexOf("</body>");
        if (idx >= 0) {
            return htmlContent.substring(0, idx) + script + "\n" + htmlContent.substring(idx);
        }
        return htmlContent + "\n" + script;
    }

    public Optional<Path> elegirRutaPdf(Window owner, String defaultFileName) {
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
        return Optional.of(targetPdf);
    }

    public void guardarComoPdfAsync(Window owner, String defaultFileName, String htmlContent,
                                    Consumer<Path> onSuccess, Consumer<String> onError) {
        Optional<Path> targetOpt = elegirRutaPdf(owner, defaultFileName);
        if (targetOpt.isEmpty()) {
            return;
        }
        Path targetPdf = targetOpt.get();
        Scene ownerScene = owner != null ? owner.getScene() : null;
        if (ownerScene != null) {
            ownerScene.setCursor(Cursor.WAIT);
        }
        UiUtil.showToast("Generando PDF...", UiUtil.ToastType.INFO);

        Thread worker = new Thread(() -> {
            try {
                generarPdfDesdeHtml(htmlContent, targetPdf);
                Platform.runLater(() -> {
                    if (ownerScene != null) {
                        ownerScene.setCursor(Cursor.DEFAULT);
                    }
                    if (onSuccess != null) {
                        onSuccess.accept(targetPdf);
                    }
                });
            } catch (Throwable ex) {
                String msg = ex.getMessage() != null && !ex.getMessage().isBlank()
                        ? ex.getMessage()
                        : ex.getClass().getSimpleName();
                Platform.runLater(() -> {
                    if (ownerScene != null) {
                        ownerScene.setCursor(Cursor.DEFAULT);
                    }
                    if (onError != null) {
                        onError.accept(msg);
                    }
                });
            }
        }, "wirecore-pdf-worker");
        worker.setDaemon(true);
        worker.start();
    }

    public Optional<Path> guardarComoPdfConDialogo(Window owner, String defaultFileName, String htmlContent)
            throws IOException {
        Optional<Path> targetOpt = elegirRutaPdf(owner, defaultFileName);
        if (targetOpt.isEmpty()) {
            return Optional.empty();
        }
        Path targetPdf = targetOpt.get();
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
        if (Files.exists(targetPdf)) {
            try {
                Files.delete(targetPdf);
            } catch (IOException ex) {
                throw new IOException("El archivo PDF de destino está abierto en otro programa. Ciérrelo o elija otro nombre.", ex);
            }
        }
        Path tempHtml = Files.createTempFile("wirecore_pdf_", ".html");
        Path tempProfile = Files.createTempDirectory("wirecore_pdf_prof_");
        Path tempLog = Files.createTempFile("wirecore_pdf_log_", ".txt");
        Process proc = null;
        try {
            Files.writeString(tempHtml, htmlContent, StandardCharsets.UTF_8);
            ProcessBuilder pb = new ProcessBuilder(
                    browser.toAbsolutePath().toString(),
                    "--headless=new",
                    "--disable-gpu",
                    "--disable-crash-reporter",
                    "--disable-extensions",
                    "--disable-background-networking",
                    "--disable-sync",
                    "--log-level=3",
                    "--no-first-run",
                    "--no-default-browser-check",
                    "--user-data-dir=" + tempProfile.toAbsolutePath(),
                    "--no-pdf-header-footer",
                    "--print-to-pdf=" + targetPdf.toAbsolutePath(),
                    tempHtml.toAbsolutePath().toUri().toString()
            );
            pb.redirectErrorStream(true);
            pb.redirectOutput(tempLog.toFile());
            proc = pb.start();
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
                String output = readFileQuietly(tempLog);
                throw new IOException("No se pudo generar el archivo PDF"
                        + (output.isBlank() ? "." : ": " + output.trim()));
            }
        } finally {
            if (proc != null) {
                try {
                    proc.descendants().forEach(ProcessHandle::destroyForcibly);
                } catch (Exception ignored) {
                }
            }
            deleteFileQuietly(tempHtml);
            deleteFileQuietly(tempLog);
            deleteDirectoryQuietly(tempProfile);
        }
    }

    private static String readFileQuietly(Path file) {
        if (file == null || !Files.exists(file)) {
            return "";
        }
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            return "";
        }
    }

    private static void deleteFileQuietly(Path file) {
        if (file == null) {
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
            try {
                file.toFile().deleteOnExit();
            } catch (Exception ignored2) {
            }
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
        List<String> candidates = new ArrayList<>();
        String pf86 = System.getenv("ProgramFiles(x86)");
        String pf = System.getenv("ProgramFiles");
        String local = System.getenv("LOCALAPPDATA");
        if (pf86 != null && !pf86.isBlank()) {
            candidates.add(pf86 + "\\Microsoft\\Edge\\Application\\msedge.exe");
            candidates.add(pf86 + "\\Google\\Chrome\\Application\\chrome.exe");
        }
        if (pf != null && !pf.isBlank()) {
            candidates.add(pf + "\\Microsoft\\Edge\\Application\\msedge.exe");
            candidates.add(pf + "\\Google\\Chrome\\Application\\chrome.exe");
        }
        if (local != null && !local.isBlank()) {
            candidates.add(local + "\\Microsoft\\Edge\\Application\\msedge.exe");
            candidates.add(local + "\\Google\\Chrome\\Application\\chrome.exe");
        }
        candidates.add("C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe");
        candidates.add("C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe");
        candidates.add("C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
        candidates.add("C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe");

        for (String path : candidates) {
            try {
                Path p = Path.of(path);
                if (Files.isExecutable(p)) {
                    return Optional.of(p);
                }
            } catch (Exception ignored) {
            }
        }
        return Optional.empty();
    }

    public void abrirEnNavegador(Path htmlFile) throws IOException {
        if (htmlFile == null) {
            return;
        }
        if (!Files.exists(htmlFile)) {
            throw new IOException("No se encontró el archivo HTML generado: " + htmlFile.getFileName());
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
                } catch (Exception ignored) {
                    // Fallback para entornos Windows donde Desktop.browse falla
                }
            }
        }
        String target = fallbackFile != null ? fallbackFile.toAbsolutePath().toString() : uriStr;
        new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", target).start();
    }

    public void abrirArchivo(Path file) throws IOException {
        if (file == null || !Files.exists(file)) {
            throw new IOException("El archivo no existe o fue movido.");
        }
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.OPEN)) {
                try {
                    desktop.open(file.toFile());
                    return;
                } catch (Exception ignored) {
                    // Fallback Windows
                }
            }
        }
        new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", file.toAbsolutePath().toString()).start();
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
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            String replacement = values.containsKey(key) && values.get(key) != null ? values.get(key) : "";
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
