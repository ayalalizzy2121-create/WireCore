package hn.unah.choluteca.lab.util;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

/**
 * Exporta datos tabulares a CSV UTF-8 con BOM para apertura limpia en Microsoft Excel.
 */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static File exportWithDialog(Window owner, String defaultFileName, List<String> headers, List<List<String>> rows)
            throws IOException {
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        String normalizedName = (defaultFileName == null || defaultFileName.isBlank())
                ? "reporte.csv"
                : defaultFileName.trim();
        if (!normalizedName.toLowerCase().endsWith(".csv")) {
            normalizedName += ".csv";
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exportar reporte a CSV");
        chooser.setInitialFileName(normalizedName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo CSV (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(owner);
        if (file == null) {
            return null;
        }

        Path targetPath = file.toPath();
        if (!targetPath.getFileName().toString().toLowerCase().endsWith(".csv")) {
            targetPath = targetPath.resolveSibling(targetPath.getFileName() + ".csv");
        }

        writeCsv(targetPath, headers, rows);
        return targetPath.toFile();
    }

    public static void writeCsv(Path targetPath, List<String> headers, List<List<String>> rows) throws IOException {
        if (targetPath.getParent() != null) {
            Files.createDirectories(targetPath.getParent());
        }
        List<String> safeHeaders = headers == null ? Collections.emptyList() : headers;
        try (BufferedWriter writer = Files.newBufferedWriter(targetPath, StandardCharsets.UTF_8)) {
            // BOM UTF-8 para evitar problemas de tildes/ñ en Excel
            writer.write('\uFEFF');
            if (!safeHeaders.isEmpty()) {
                writer.write(formatRow(safeHeaders));
                writer.newLine();
            }
            if (rows != null) {
                for (List<String> row : rows) {
                    writer.write(formatRow(row == null ? Collections.emptyList() : row));
                    writer.newLine();
                }
            }
        }
    }

    private static String formatRow(List<String> cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(cells.get(i)));
        }
        return sb.toString();
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String safe = value;
        if (!safe.isEmpty()) {
            char first = safe.charAt(0);
            boolean isFormulaPrefix = first == '=' || first == '@' || first == '\t' || first == '\r'
                    || ((first == '+' || first == '-') && !safe.matches("^[+-]?\\d+(\\.\\d+)?$"));
            if (isFormulaPrefix) {
                safe = "'" + safe;
            }
        }
        boolean needsQuotes = safe.contains(",") || safe.contains("\"") || safe.contains("\n") || safe.contains("\r");
        String escaped = safe.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}
