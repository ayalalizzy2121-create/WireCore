package hn.unah.choluteca.lab.util;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Exporta datos tabulares a CSV UTF-8 con BOM para apertura limpia en Microsoft Excel.
 */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static File exportWithDialog(Window owner, String defaultFileName, List<String> headers, List<List<String>> rows)
            throws IOException {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exportar reporte a CSV");
        chooser.setInitialFileName(defaultFileName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo CSV (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(owner);
        if (file == null) {
            return null;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            // BOM UTF-8 para evitar problemas de tildes/ñ en Excel
            writer.write('\uFEFF');
            writer.write(formatRow(headers));
            writer.newLine();
            for (List<String> row : rows) {
                writer.write(formatRow(row));
                writer.newLine();
            }
        }
        return file;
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
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}
