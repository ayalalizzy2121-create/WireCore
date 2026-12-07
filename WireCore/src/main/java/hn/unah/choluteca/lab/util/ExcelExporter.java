package hn.unah.choluteca.lab.util;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Exporta reportes tabulares a libros nativos de Microsoft Excel (.xlsx / OOXML)
 * con diseño institucional WireCore · UNAH Choluteca, filtros automáticos, encabezados
 * inmovilizados, anchos de columna calculados y fila de totales dinámica.
 * También mantiene exportación a CSV UTF-8 con BOM como formato secundario.
 */
public final class ExcelExporter {

    private static final DateTimeFormatter DISPLAY_TS = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Pattern INTEGER_PATTERN = Pattern.compile("^-?\\d{1,9}$");
    private static final Pattern CURRENCY_PATTERN = Pattern.compile("^L\\s*([\\d,]+(?:\\.\\d+)?)$");

    private static final int STYLE_BRAND_BANNER = 1;
    private static final int STYLE_TITLE_BANNER = 2;
    private static final int STYLE_ACCENT_BAR = 3;
    private static final int STYLE_META_BAR = 4;
    private static final int STYLE_HEADER = 5;
    private static final int STYLE_TEXT_EVEN = 6;
    private static final int STYLE_TEXT_ODD = 7;
    private static final int STYLE_CENTER_EVEN = 8;
    private static final int STYLE_CENTER_ODD = 9;
    private static final int STYLE_INT_EVEN = 10;
    private static final int STYLE_INT_ODD = 11;
    private static final int STYLE_CURRENCY_EVEN = 12;
    private static final int STYLE_CURRENCY_ODD = 13;
    private static final int STYLE_STATUS_DANGER = 14;
    private static final int STYLE_STATUS_WARNING = 15;
    private static final int STYLE_STATUS_SUCCESS = 16;
    private static final int STYLE_TOTAL_TEXT = 17;
    private static final int STYLE_TOTAL_INT = 18;
    private static final int STYLE_TOTAL_CURRENCY = 19;

    private ExcelExporter() {
    }

    public static File exportWithDialog(Window owner,
                                        String defaultBaseName,
                                        String titulo,
                                        String subtitulo,
                                        List<String> headers,
                                        List<List<String>> rows) throws IOException {
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        String baseName = stripExtension(defaultBaseName == null || defaultBaseName.isBlank()
                ? "reporte"
                : defaultBaseName.trim());

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exportar reporte a Excel / CSV");
        chooser.setInitialFileName(baseName + ".xlsx");

        FileChooser.ExtensionFilter xlsxFilter = new FileChooser.ExtensionFilter("Libro de Excel (*.xlsx)", "*.xlsx");
        FileChooser.ExtensionFilter csvFilter = new FileChooser.ExtensionFilter("Archivo CSV (*.csv)", "*.csv");
        chooser.getExtensionFilters().addAll(xlsxFilter, csvFilter);
        chooser.setSelectedExtensionFilter(xlsxFilter);

        File file = chooser.showSaveDialog(owner);
        if (file == null) {
            return null;
        }

        String rawName = file.getName().toLowerCase(Locale.ROOT);
        boolean exportCsv = rawName.endsWith(".csv")
                || (chooser.getSelectedExtensionFilter() == csvFilter && !rawName.endsWith(".xlsx"));

        Path targetPath = file.toPath();
        if (exportCsv) {
            if (!rawName.endsWith(".csv")) {
                targetPath = targetPath.resolveSibling(targetPath.getFileName() + ".csv");
            }
            CsvExporter.writeCsv(targetPath, headers, rows);
        } else {
            if (!rawName.endsWith(".xlsx")) {
                targetPath = targetPath.resolveSibling(targetPath.getFileName() + ".xlsx");
            }
            writeXlsx(targetPath, titulo, subtitulo, headers, rows);
        }
        return targetPath.toFile();
    }

    public static void writeXlsx(Path targetPath,
                                 String titulo,
                                 String subtitulo,
                                 List<String> headers,
                                 List<List<String>> rows) throws IOException {
        if (targetPath.getParent() != null) {
            Files.createDirectories(targetPath.getParent());
        }

        List<String> safeHeaders = headers == null ? Collections.emptyList() : headers;
        List<List<String>> safeRows = rows == null ? Collections.emptyList() : rows;

        int maxCols = safeHeaders.size();
        for (List<String> row : safeRows) {
            if (row != null && row.size() > maxCols) {
                maxCols = row.size();
            }
        }
        int colCount = Math.max(1, maxCols);

        List<String> paddedHeaders = new ArrayList<>(colCount);
        for (int c = 0; c < colCount; c++) {
            paddedHeaders.add(c < safeHeaders.size() && safeHeaders.get(c) != null ? safeHeaders.get(c) : "");
        }

        String safeTitle = (titulo == null || titulo.isBlank()) ? "Reporte WireCore" : titulo.trim();
        String safeSubtitle = (subtitulo == null || subtitulo.isBlank())
                ? "UNAH Campus Choluteca · Laboratorio de Informática y Redes"
                : subtitulo.trim();

        String sheetName = sanitizeSheetName(safeTitle);
        String nowIso = Instant.now().toString();
        String generatedDisplay = LocalDateTime.now().format(DISPLAY_TS);

        try (OutputStream fos = Files.newOutputStream(targetPath);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {
            writeZipEntry(zos, "[Content_Types].xml", buildContentTypesXml());
            writeZipEntry(zos, "_rels/.rels", buildRootRelsXml());
            writeZipEntry(zos, "docProps/core.xml", buildCorePropsXml(safeTitle, nowIso));
            writeZipEntry(zos, "docProps/app.xml", buildAppPropsXml());
            writeZipEntry(zos, "xl/workbook.xml", buildWorkbookXml(sheetName));
            writeZipEntry(zos, "xl/_rels/workbook.xml.rels", buildWorkbookRelsXml());
            writeZipEntry(zos, "xl/styles.xml", buildStylesXml());
            writeZipEntry(zos, "xl/worksheets/sheet1.xml",
                    buildSheetXml(safeTitle, safeSubtitle, generatedDisplay, colCount, paddedHeaders, safeRows));
        }
    }

    private static void writeZipEntry(ZipOutputStream zos, String entryName, String content) throws IOException {
        ZipEntry entry = new ZipEntry(entryName);
        zos.putNextEntry(entry);
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private static String stripExtension(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".xlsx")) {
            return name.substring(0, name.length() - 5);
        }
        if (lower.endsWith(".csv")) {
            return name.substring(0, name.length() - 4);
        }
        return name;
    }

    private static String sanitizeSheetName(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Reporte";
        }
        String clean = raw.replaceAll("[\\\\/?*\\[\\]:]", " ").replaceAll("\\s+", " ").trim();
        if (clean.isEmpty()) {
            return "Reporte";
        }
        return clean.length() > 31 ? clean.substring(0, 31).trim() : clean;
    }

    private static String buildContentTypesXml() {
        return """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
                  <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
                  <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>
                </Types>
                """;
    }

    private static String buildRootRelsXml() {
        return """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
                  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
                  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
                </Relationships>
                """;
    }

    private static String buildCorePropsXml(String title, String nowIso) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<cp:coreProperties xmlns:cp=\"http://schemas.openxmlformats.org/package/2006/metadata/core-properties\""
                + " xmlns:dc=\"http://purl.org/dc/elements/1.1/\""
                + " xmlns:dcterms=\"http://purl.org/dc/terms/\""
                + " xmlns:dcmitype=\"http://purl.org/dc/dcmitype/\""
                + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\n"
                + "  <dc:title>" + xmlEscape(title) + "</dc:title>\n"
                + "  <dc:creator>WireCore - UNAH Choluteca</dc:creator>\n"
                + "  <cp:lastModifiedBy>WireCore - UNAH Choluteca</cp:lastModifiedBy>\n"
                + "  <dcterms:created xsi:type=\"dcterms:W3CDTF\">" + xmlEscape(nowIso) + "</dcterms:created>\n"
                + "  <dcterms:modified xsi:type=\"dcterms:W3CDTF\">" + xmlEscape(nowIso) + "</dcterms:modified>\n"
                + "</cp:coreProperties>\n";
    }

    private static String buildAppPropsXml() {
        return """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties" xmlns:vt="http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes">
                  <Application>WireCore UNAH Choluteca</Application>
                  <Company>UNAH Campus Choluteca</Company>
                </Properties>
                """;
    }

    private static String buildWorkbookXml(String sheetName) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
                + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">\n"
                + "  <sheets>\n"
                + "    <sheet name=\"" + xmlEscape(sheetName) + "\" sheetId=\"1\" r:id=\"rId1\"/>\n"
                + "  </sheets>\n"
                + "</workbook>\n";
    }

    private static String buildWorkbookRelsXml() {
        return """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
                  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
                </Relationships>
                """;
    }

    private static String buildStylesXml() {
        return """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <numFmts count="3">
                    <numFmt numFmtId="164" formatCode="#,##0"/>
                    <numFmt numFmtId="165" formatCode="&quot;L &quot;#,##0.00"/>
                    <numFmt numFmtId="166" formatCode="#,##0.00"/>
                  </numFmts>
                  <fonts count="9">
                    <font><sz val="10"/><color rgb="FF1E293B"/><name val="Calibri"/><family val="2"/></font>
                    <font><b/><sz val="13"/><color rgb="FFFFFFFF"/><name val="Calibri"/><family val="2"/></font>
                    <font><b/><sz val="11.5"/><color rgb="FFFFCC00"/><name val="Calibri"/><family val="2"/></font>
                    <font><sz val="9.5"/><color rgb="FF334155"/><name val="Calibri"/><family val="2"/></font>
                    <font><b/><sz val="10.5"/><color rgb="FFFFFFFF"/><name val="Calibri"/><family val="2"/></font>
                    <font><b/><sz val="10"/><color rgb="FF0F172A"/><name val="Calibri"/><family val="2"/></font>
                    <font><b/><sz val="10"/><color rgb="FF991B1B"/><name val="Calibri"/><family val="2"/></font>
                    <font><b/><sz val="10"/><color rgb="FF92400E"/><name val="Calibri"/><family val="2"/></font>
                    <font><b/><sz val="10"/><color rgb="FF166534"/><name val="Calibri"/><family val="2"/></font>
                  </fonts>
                  <fills count="11">
                    <fill><patternFill patternType="none"/></fill>
                    <fill><patternFill patternType="gray125"/></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FF003366"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFFFCC00"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFEFF6FF"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFFFFFFF"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFF8FAFC"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFE2E8F0"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFFEE2E2"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFFEF3C7"/></patternFill></fill>
                    <fill><patternFill patternType="solid"><fgColor rgb="FFDCFCE7"/></patternFill></fill>
                  </fills>
                  <borders count="5">
                    <border><left/><right/><top/><bottom/><diagonal/></border>
                    <border>
                      <left style="thin"><color rgb="FFCBD5E1"/></left>
                      <right style="thin"><color rgb="FFCBD5E1"/></right>
                      <top style="thin"><color rgb="FFCBD5E1"/></top>
                      <bottom style="thin"><color rgb="FFCBD5E1"/></bottom>
                      <diagonal/>
                    </border>
                    <border>
                      <left style="thin"><color rgb="FF1E3A5F"/></left>
                      <right style="thin"><color rgb="FF1E3A5F"/></right>
                      <top style="thin"><color rgb="FF1E3A5F"/></top>
                      <bottom style="thin"><color rgb="FF1E3A5F"/></bottom>
                      <diagonal/>
                    </border>
                    <border>
                      <left/><right/><top/>
                      <bottom style="thin"><color rgb="FFBFDBFE"/></bottom>
                      <diagonal/>
                    </border>
                    <border>
                      <left style="thin"><color rgb="FFCBD5E1"/></left>
                      <right style="thin"><color rgb="FFCBD5E1"/></right>
                      <top style="medium"><color rgb="FF003366"/></top>
                      <bottom style="medium"><color rgb="FF003366"/></bottom>
                      <diagonal/>
                    </border>
                  </borders>
                  <cellStyleXfs count="1">
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
                  </cellStyleXfs>
                  <cellXfs count="20">
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
                    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1" applyAlignment="1"><alignment horizontal="left" vertical="center" indent="1"/></xf>
                    <xf numFmtId="0" fontId="2" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1" applyAlignment="1"><alignment horizontal="left" vertical="center" indent="1"/></xf>
                    <xf numFmtId="0" fontId="0" fillId="3" borderId="0" xfId="0" applyFill="1"/>
                    <xf numFmtId="0" fontId="3" fillId="4" borderId="3" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="left" vertical="center" indent="1"/></xf>
                    <xf numFmtId="0" fontId="4" fillId="2" borderId="2" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="0" fontId="0" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="left" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="0" fontId="0" fillId="6" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="left" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="0" fontId="0" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="0" fontId="0" fillId="6" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="164" fontId="0" fillId="5" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center"/></xf>
                    <xf numFmtId="164" fontId="0" fillId="6" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center"/></xf>
                    <xf numFmtId="165" fontId="0" fillId="5" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center"/></xf>
                    <xf numFmtId="165" fontId="0" fillId="6" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center"/></xf>
                    <xf numFmtId="0" fontId="6" fillId="8" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="0" fontId="7" fillId="9" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="0" fontId="8" fillId="10" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
                    <xf numFmtId="0" fontId="5" fillId="7" borderId="4" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="left" vertical="center"/></xf>
                    <xf numFmtId="164" fontId="5" fillId="7" borderId="4" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center"/></xf>
                    <xf numFmtId="165" fontId="5" fillId="7" borderId="4" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="right" vertical="center"/></xf>
                  </cellXfs>
                  <cellStyles count="1">
                    <cellStyle name="Normal" xfId="0" builtinId="0"/>
                  </cellStyles>
                </styleSheet>
                """;
    }

    private static String buildSheetXml(String title,
                                        String subtitle,
                                        String generatedDisplay,
                                        int colCount,
                                        List<String> headers,
                                        List<List<String>> rows) {
        int dataStartRow = 7;
        int dataEndRow = dataStartRow + rows.size() - 1;
        int totalsRow = rows.isEmpty() ? 7 : dataEndRow + 1;
        String lastCol = colName(colCount);

        double[] colWidths = computeColumnWidths(colCount, headers, rows);

        boolean[] summableCols = new boolean[colCount];
        boolean[] currencyCols = new boolean[colCount];
        long[] intSums = new long[colCount];
        BigDecimal[] decSums = new BigDecimal[colCount];

        for (int c = 0; c < colCount; c++) {
            String hLower = headers.get(c).toLowerCase(Locale.ROOT);
            summableCols[c] = isSummableHeader(hLower);
            currencyCols[c] = hLower.contains("monto");
            decSums[c] = BigDecimal.ZERO;
        }

        StringBuilder sb = new StringBuilder(16384);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">\n");
        sb.append("  <sheetPr><pageSetUpPr fitToPage=\"1\"/></sheetPr>\n");
        sb.append("  <dimension ref=\"A1:").append(lastCol).append(totalsRow).append("\"/>\n");
        sb.append("  <sheetViews>\n");
        sb.append("    <sheetView workbookViewId=\"0\" showGridLines=\"1\">\n");
        sb.append("      <pane ySplit=\"6\" topLeftCell=\"A7\" activePane=\"bottomLeft\" state=\"frozen\"/>\n");
        sb.append("    </sheetView>\n");
        sb.append("  </sheetViews>\n");
        sb.append("  <sheetFormatPr defaultRowHeight=\"20\"/>\n");

        sb.append("  <cols>\n");
        for (int c = 0; c < colCount; c++) {
            sb.append("    <col min=\"").append(c + 1).append("\" max=\"").append(c + 1)
                    .append("\" width=\"").append(String.format(Locale.ROOT, "%.2f", colWidths[c]))
                    .append("\" customWidth=\"1\"/>\n");
        }
        sb.append("  </cols>\n");

        sb.append("  <sheetData>\n");

        // Row 1: Institutional brand banner
        appendMergedBannerRow(sb, 1, 28, colCount, STYLE_BRAND_BANNER,
                "WIRECORE · UNAH CAMPUS CHOLUTECA — LABORATORIO DE INFORMÁTICA Y REDES");

        // Row 2: Report title
        appendMergedBannerRow(sb, 2, 24, colCount, STYLE_TITLE_BANNER, title);

        // Row 3: Gold accent bar
        appendMergedBannerRow(sb, 3, 6, colCount, STYLE_ACCENT_BAR, null);

        // Row 4: Subtitle + timestamp + record count
        String meta = subtitle + "   |   Generado: " + generatedDisplay + "   |   Registros: " + rows.size();
        appendMergedBannerRow(sb, 4, 20, colCount, STYLE_META_BAR, meta);

        // Row 5: Blank spacer
        sb.append("    <row r=\"5\" ht=\"8\" customHeight=\"1\"/>\n");

        // Row 6: Table headers
        sb.append("    <row r=\"6\" ht=\"26\" customHeight=\"1\">\n");
        for (int c = 0; c < colCount; c++) {
            appendInlineStringCell(sb, colName(c + 1) + "6", STYLE_HEADER, headers.get(c));
        }
        sb.append("    </row>\n");

        // Rows 7..6+N: Data rows
        for (int r = 0; r < rows.size(); r++) {
            int excelRow = dataStartRow + r;
            boolean odd = (r % 2) == 1;
            List<String> rowValues = rows.get(r) == null ? Collections.emptyList() : rows.get(r);
            int rowHeight = estimateRowHeight(rowValues, colWidths);

            sb.append("    <row r=\"").append(excelRow).append("\" ht=\"").append(rowHeight).append("\" customHeight=\"1\">\n");
            for (int c = 0; c < colCount; c++) {
                String ref = colName(c + 1) + excelRow;
                String header = headers.get(c);
                String val = c < rowValues.size() && rowValues.get(c) != null ? rowValues.get(c) : "";
                String trimmed = val.trim();

                Matcher currencyMatcher = CURRENCY_PATTERN.matcher(trimmed);
                if (currencyMatcher.matches()) {
                    String numericClean = currencyMatcher.group(1).replace(",", "");
                    BigDecimal bd = new BigDecimal(numericClean);
                    if (summableCols[c]) {
                        currencyCols[c] = true;
                        decSums[c] = decSums[c].add(bd);
                    }
                    appendNumericCell(sb, ref, odd ? STYLE_CURRENCY_ODD : STYLE_CURRENCY_EVEN, bd.toPlainString());
                    continue;
                }

                if (!isProtectedIdentifierHeader(header) && INTEGER_PATTERN.matcher(trimmed).matches()) {
                    long parsed = Long.parseLong(trimmed);
                    if (summableCols[c]) {
                        intSums[c] += parsed;
                    }
                    appendNumericCell(sb, ref, odd ? STYLE_INT_ODD : STYLE_INT_EVEN, trimmed);
                    continue;
                }

                int statusStyle = resolveStatusStyle(header, trimmed);
                if (statusStyle != -1) {
                    appendInlineStringCell(sb, ref, statusStyle, trimmed);
                    continue;
                }

                int textStyle = isCenteredHeader(header)
                        ? (odd ? STYLE_CENTER_ODD : STYLE_CENTER_EVEN)
                        : (odd ? STYLE_TEXT_ODD : STYLE_TEXT_EVEN);
                appendInlineStringCell(sb, ref, textStyle, val);
            }
            sb.append("    </row>\n");
        }

        // Totals / Summary row
        sb.append("    <row r=\"").append(totalsRow).append("\" ht=\"23\" customHeight=\"1\">\n");
        for (int c = 0; c < colCount; c++) {
            String col = colName(c + 1);
            String ref = col + totalsRow;
            if (c == 0) {
                appendInlineStringCell(sb, ref, STYLE_TOTAL_TEXT,
                        "TOTAL / RESUMEN (" + rows.size() + " registros)");
            } else if (summableCols[c] && !rows.isEmpty()) {
                String range = col + dataStartRow + ":" + col + dataEndRow;
                if (currencyCols[c]) {
                    appendFormulaCell(sb, ref, STYLE_TOTAL_CURRENCY,
                            "SUBTOTAL(9," + range + ")", decSums[c].toPlainString());
                } else {
                    appendFormulaCell(sb, ref, STYLE_TOTAL_INT,
                            "SUBTOTAL(9," + range + ")", String.valueOf(intSums[c]));
                }
            } else {
                appendEmptyCell(sb, ref, STYLE_TOTAL_TEXT);
            }
        }
        sb.append("    </row>\n");
        sb.append("  </sheetData>\n");

        // AutoFilter on header + data rows only (excluding totals row)
        if (!rows.isEmpty()) {
            sb.append("  <autoFilter ref=\"A6:").append(lastCol).append(dataEndRow).append("\"/>\n");
        }

        if (colCount > 1) {
            sb.append("  <mergeCells count=\"4\">\n");
            for (int r = 1; r <= 4; r++) {
                sb.append("    <mergeCell ref=\"A").append(r).append(":").append(lastCol).append(r).append("\"/>\n");
            }
            sb.append("  </mergeCells>\n");
        }

        sb.append("  <pageMargins left=\"0.5\" right=\"0.5\" top=\"0.6\" bottom=\"0.6\" header=\"0.3\" footer=\"0.3\"/>\n");
        sb.append("  <pageSetup orientation=\"landscape\" fitToWidth=\"1\" fitToHeight=\"0\" paperSize=\"1\"/>\n");
        sb.append("</worksheet>\n");
        return sb.toString();
    }

    private static void appendMergedBannerRow(StringBuilder sb,
                                              int rowNum,
                                              int height,
                                              int colCount,
                                              int styleId,
                                              String firstCellText) {
        sb.append("    <row r=\"").append(rowNum).append("\" ht=\"").append(height).append("\" customHeight=\"1\">\n");
        for (int c = 0; c < colCount; c++) {
            String ref = colName(c + 1) + rowNum;
            if (c == 0 && firstCellText != null) {
                appendInlineStringCell(sb, ref, styleId, firstCellText);
            } else {
                appendEmptyCell(sb, ref, styleId);
            }
        }
        sb.append("    </row>\n");
    }

    private static void appendInlineStringCell(StringBuilder sb, String ref, int styleId, String value) {
        String safe = sanitizeXmlChars(value == null ? "" : value);
        sb.append("      <c r=\"").append(ref).append("\" s=\"").append(styleId).append("\" t=\"inlineStr\">")
                .append("<is><t xml:space=\"preserve\">").append(xmlEscape(safe)).append("</t></is></c>\n");
    }

    private static void appendNumericCell(StringBuilder sb, String ref, int styleId, String value) {
        sb.append("      <c r=\"").append(ref).append("\" s=\"").append(styleId).append("\" t=\"n\">")
                .append("<v>").append(xmlEscape(value)).append("</v></c>\n");
    }

    private static void appendFormulaCell(StringBuilder sb, String ref, int styleId, String formula, String cachedValue) {
        sb.append("      <c r=\"").append(ref).append("\" s=\"").append(styleId).append("\">")
                .append("<f>").append(xmlEscape(formula)).append("</f>")
                .append("<v>").append(xmlEscape(cachedValue)).append("</v></c>\n");
    }

    private static void appendEmptyCell(StringBuilder sb, String ref, int styleId) {
        sb.append("      <c r=\"").append(ref).append("\" s=\"").append(styleId).append("\"/>\n");
    }

    private static double[] computeColumnWidths(int colCount, List<String> headers, List<List<String>> rows) {
        double[] widths = new double[colCount];
        for (int c = 0; c < colCount; c++) {
            String h = headers.get(c);
            int maxLen = h.length() + 4; // extra room for AutoFilter dropdown arrow
            for (List<String> row : rows) {
                if (row != null && c < row.size() && row.get(c) != null) {
                    String cell = row.get(c);
                    for (String line : cell.split("\\R")) {
                        if (line.length() > maxLen) {
                            maxLen = line.length();
                        }
                    }
                }
            }
            if (c == 0 && maxLen < 24) {
                maxLen = 24; // room for TOTAL / RESUMEN label when appropriate
            }
            double width = Math.max(11.0, Math.min(48.0, maxLen + 3.5));
            widths[c] = width;
        }
        return widths;
    }

    private static int estimateRowHeight(List<String> rowValues, double[] colWidths) {
        int maxLines = 1;
        for (int c = 0; c < rowValues.size() && c < colWidths.length; c++) {
            String val = rowValues.get(c);
            if (val == null || val.isEmpty()) {
                continue;
            }
            int colCap = Math.max(10, (int) Math.floor(colWidths[c]) - 2);
            int lines = 0;
            for (String paragraph : val.split("\\R", -1)) {
                lines += Math.max(1, (int) Math.ceil((double) paragraph.length() / colCap));
            }
            if (lines > maxLines) {
                maxLines = lines;
            }
        }
        int cappedLines = Math.min(4, maxLines);
        return cappedLines <= 1 ? 21 : 10 + (cappedLines * 14);
    }

    private static boolean isProtectedIdentifierHeader(String header) {
        if (header == null) {
            return false;
        }
        String h = header.toLowerCase(Locale.ROOT);
        return h.contains("inventario") || h.contains("cuenta") || h.contains("código") || h.contains("codigo")
                || h.contains("acta") || h.contains("teléfono") || h.contains("telefono") || h.equals("no.");
    }

    private static boolean isSummableHeader(String hLower) {
        return hLower.contains("veces prestado")
                || hLower.contains("unidades movidas")
                || hLower.equals("estudiantes")
                || hLower.equals("préstamos")
                || hLower.equals("prestamos")
                || hLower.equals("activos")
                || hLower.equals("vencidos")
                || hLower.equals("incidencias")
                || hLower.equals("disponible")
                || hLower.equals("total")
                || hLower.startsWith("cant.")
                || hLower.equals("cantidad")
                || hLower.equals("ítems")
                || hLower.equals("items")
                || hLower.equals("verificados")
                || hLower.equals("con novedades")
                || hLower.contains("monto");
    }

    private static boolean isCenteredHeader(String header) {
        if (header == null) {
            return false;
        }
        String h = header.toLowerCase(Locale.ROOT);
        return h.contains("código") || h.contains("codigo")
                || h.contains("cuenta")
                || h.contains("inventario")
                || h.contains("prioridad")
                || h.contains("severidad")
                || h.contains("estado")
                || h.contains("adquisición") || h.contains("adquisicion")
                || h.contains("fecha")
                || h.contains("salida")
                || h.contains("límite") || h.contains("limite")
                || h.contains("devolución") || h.contains("devolucion")
                || h.contains("uso / vida")
                || h.contains("consumo")
                || h.contains("retraso")
                || h.equals("no.");
    }

    private static int resolveStatusStyle(String header, String value) {
        if (header == null || value == null || value.isBlank()) {
            return -1;
        }
        String h = header.toLowerCase(Locale.ROOT);
        String v = value.toLowerCase(Locale.ROOT);

        if (h.contains("retraso")) {
            if (v.contains("al día") || v.contains("al dia")) {
                return STYLE_STATUS_SUCCESS;
            }
            return v.equals("—") ? -1 : STYLE_STATUS_DANGER;
        }

        if (h.contains("prioridad") || h.contains("severidad")) {
            if (v.contains("crític") || v.contains("critic") || v.contains("alta")) {
                return STYLE_STATUS_DANGER;
            }
            if (v.contains("moderad") || v.contains("media") || v.contains("atenci")
                    || v.contains("próxim") || v.contains("proxim")) {
                return STYLE_STATUS_WARNING;
            }
            if (v.contains("baja") || v.contains("normal")) {
                return STYLE_STATUS_SUCCESS;
            }
            return -1;
        }

        if (h.contains("estado")) {
            // Check negative/danger keywords before positive ones (e.g. "Devuelto con daño", "No disponible")
            if (v.contains("no disponible") || v.contains("vencid") || v.contains("malo")
                    || v.contains("dañad") || v.contains("danad") || v.contains("daño") || v.contains("dano")
                    || v.contains("extraviad") || v.contains("perdid") || v.contains("baja")
                    || v.contains("deshabilit") || v.contains("crític") || v.contains("critic")) {
                return STYLE_STATUS_DANGER;
            }
            if (v.contains("pendiente") || v.contains("reparaci") || v.contains("mantenimiento")
                    || v.contains("regular") || v.contains("préstamo") || v.contains("prestamo")
                    || v.contains("en uso") || v.contains("en curso")) {
                return STYLE_STATUS_WARNING;
            }
            if (v.contains("disponible") || v.contains("activo") || v.contains("devuelto")
                    || v.contains("resuelt") || v.contains("cerrad") || v.contains("bueno")
                    || v.contains("óptim") || v.contains("optim") || v.contains("excelente")) {
                return STYLE_STATUS_SUCCESS;
            }
        }
        return -1;
    }

    private static String colName(int colIndex1Based) {
        StringBuilder sb = new StringBuilder();
        int n = colIndex1Based;
        while (n > 0) {
            n--;
            sb.append((char) ('A' + (n % 26)));
            n /= 26;
        }
        return sb.reverse().toString();
    }

    private static String sanitizeXmlChars(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); ) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == 0x9 || cp == 0xA || cp == 0xD
                    || (cp >= 0x20 && cp <= 0xD7FF)
                    || (cp >= 0xE000 && cp <= 0xFFFD)
                    || (cp >= 0x10000 && cp <= 0x10FFFF)) {
                out.appendCodePoint(cp);
            }
        }
        return out.toString();
    }

    private static String xmlEscape(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(raw.length() + 8);
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            switch (ch) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&apos;");
                default -> out.append(ch);
            }
        }
        return out.toString();
    }
}
