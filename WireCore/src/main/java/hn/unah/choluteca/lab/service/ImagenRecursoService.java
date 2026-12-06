package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.model.Recurso;
import hn.unah.choluteca.lab.util.AlertUtil;
import hn.unah.choluteca.lab.util.UiUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Gestiona almacenamiento local, miniaturas redondeadas con proporción preservada
 * y visor lightbox elegante para las fotografías de los dispositivos del laboratorio.
 */
public final class ImagenRecursoService {

    private static final Path IMAGES_DIR = Path.of("imagenes_recursos");
    private static final Path EVIDENCIAS_DIR = IMAGES_DIR.resolve("evidencias");
    private static final String EVIDENCIA_TAG_START = "[EVIDENCIA:";
    private static final int MAX_DESC_LENGTH = 500;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "bmp");
    private static final long MAX_BYTES = 10L * 1024L * 1024L;
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final AtomicInteger SEQ = new AtomicInteger(0);

    public File seleccionarImagenArchivo(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar fotografía");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Imágenes (*.png, *.jpg, *.jpeg, *.gif, *.bmp)",
                "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"
        ));
        return chooser.showOpenDialog(owner);
    }

    public String guardarCopiaLocal(File source, String numeroInventario) throws IOException {
        String ext = validarArchivoImagen(source);
        Files.createDirectories(IMAGES_DIR);
        String cleanCode = (numeroInventario == null || numeroInventario.isBlank() ? "recurso" : numeroInventario)
                .replaceAll("[^a-zA-Z0-9_-]", "_");
        String targetName = cleanCode + "_" + LocalDateTime.now().format(FILE_TS)
                + "_" + (SEQ.incrementAndGet() % 1000) + "." + ext;
        Path target = IMAGES_DIR.resolve(targetName);
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return IMAGES_DIR.getFileName().toString() + "/" + targetName;
    }

    public String guardarEvidenciaLocal(File source, String codigoReferencia) throws IOException {
        String ext = validarArchivoImagen(source);
        Files.createDirectories(EVIDENCIAS_DIR);
        String cleanCode = (codigoReferencia == null || codigoReferencia.isBlank() ? "evidencia" : codigoReferencia)
                .replaceAll("[^a-zA-Z0-9_-]", "_");
        String targetName = "EV_" + cleanCode + "_" + LocalDateTime.now().format(FILE_TS)
                + "_" + (SEQ.incrementAndGet() % 1000) + "." + ext;
        Path target = EVIDENCIAS_DIR.resolve(targetName);
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return IMAGES_DIR.getFileName().toString() + "/" + EVIDENCIAS_DIR.getFileName().toString() + "/" + targetName;
    }

    public void eliminarArchivoSilencioso(String rutaRelativa) {
        if (rutaRelativa == null || rutaRelativa.isBlank()) {
            return;
        }
        try {
            Path root = IMAGES_DIR.toAbsolutePath().normalize();
            Path candidate = root.getParent() != null
                    ? root.getParent().resolve(rutaRelativa.trim()).normalize()
                    : Path.of(rutaRelativa.trim()).toAbsolutePath().normalize();
            if (candidate.startsWith(root) && Files.isRegularFile(candidate)) {
                Files.deleteIfExists(candidate);
            }
        } catch (Exception ignored) {
        }
    }

    public record EvidencePicker(VBox container, Supplier<File> selectedFileSupplier) {
        public File getSelectedFile() {
            return selectedFileSupplier.get();
        }
    }

    public EvidencePicker createEvidencePicker(Dialog<?> ownerDialog) {
        final File[] selected = {null};

        StackPane boxPreview = new StackPane();
        boxPreview.getStyleClass().add("image-preview-frame");
        renderPreviewEnMarco(boxPreview, null, 96, 68, "Sin foto", false);

        Label lblTitulo = new Label("Evidencia fotográfica del estado devuelto / daño (opcional)");
        lblTitulo.getStyleClass().add("form-label");

        Label lblNombre = new Label("Ninguna fotografía adjunta (máx. 10 MB · PNG, JPG, GIF o BMP).");
        lblNombre.getStyleClass().add("form-hint");
        lblNombre.setWrapText(true);

        Button btnAdjuntar = new Button("Adjuntar foto");
        UiUtil.styleInlineButton(btnAdjuntar, "btn-secondary");

        Button btnQuitar = new Button("Quitar");
        UiUtil.styleInlineButton(btnQuitar, "btn-ghost");
        btnQuitar.setDisable(true);

        btnAdjuntar.setOnAction(e -> {
            Window owner = ownerDialog != null && ownerDialog.getDialogPane().getScene() != null
                    ? ownerDialog.getDialogPane().getScene().getWindow()
                    : null;
            File archivo = seleccionarImagenArchivo(owner);
            if (archivo == null) {
                return;
            }
            try {
                validarArchivoImagen(archivo);
                Optional<Image> imgOpt = cargarImagenArchivo(archivo, 96, 68);
                if (imgOpt.isEmpty()) {
                    AlertUtil.warning("Imagen no legible",
                            "No se pudo decodificar la imagen seleccionada. Pruebe con PNG, JPG o BMP válido.");
                    return;
                }
                selected[0] = archivo;
                renderPreviewEnMarco(boxPreview, imgOpt.get(), 96, 68, "Vista", false);
                lblNombre.setText("Adjunta: " + archivo.getName());
                btnQuitar.setDisable(false);
                if (ownerDialog != null) {
                    UiUtil.resizeDialogToScene(ownerDialog);
                }
            } catch (IOException ex) {
                AlertUtil.warning("Archivo no válido", ex.getMessage());
            }
        });

        btnQuitar.setOnAction(e -> {
            selected[0] = null;
            renderPreviewEnMarco(boxPreview, null, 96, 68, "Sin foto", false);
            lblNombre.setText("Ninguna fotografía adjunta (máx. 10 MB · PNG, JPG, GIF o BMP).");
            btnQuitar.setDisable(true);
        });

        HBox acciones = new HBox(8, btnAdjuntar, btnQuitar);
        VBox metaCol = new VBox(5, lblTitulo, lblNombre, acciones);
        HBox.setHgrow(metaCol, Priority.ALWAYS);

        HBox row = new HBox(12, boxPreview, metaCol);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox container = new VBox(row);
        container.getStyleClass().add("form-card");
        container.setPadding(new Insets(10, 12, 10, 12));
        return new EvidencePicker(container, () -> selected[0]);
    }

    public String adjuntarRutaEvidencia(String descripcion, String rutaEvidencia) {
        String base = descripcion == null ? "" : descripcion.trim();
        if (rutaEvidencia == null || rutaEvidencia.isBlank()) {
            return base;
        }
        String tag = EVIDENCIA_TAG_START + rutaEvidencia.trim() + "]";
        if (base.isEmpty()) {
            return tag;
        }
        int maxBase = MAX_DESC_LENGTH - tag.length() - 1;
        if (maxBase <= 0) {
            return tag.substring(0, Math.min(tag.length(), MAX_DESC_LENGTH));
        }
        if (base.length() > maxBase) {
            base = base.substring(0, maxBase).trim();
        }
        return base + " " + tag;
    }

    public Optional<String> extraerRutaEvidencia(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return Optional.empty();
        }
        int start = descripcion.lastIndexOf(EVIDENCIA_TAG_START);
        if (start < 0) {
            return Optional.empty();
        }
        int end = descripcion.indexOf(']', start + EVIDENCIA_TAG_START.length());
        if (end < 0) {
            return Optional.empty();
        }
        String ruta = descripcion.substring(start + EVIDENCIA_TAG_START.length(), end).trim();
        return ruta.isEmpty() ? Optional.empty() : Optional.of(ruta);
    }

    public String limpiarDescripcionSinTag(String descripcion) {
        if (descripcion == null) {
            return "";
        }
        int start = descripcion.lastIndexOf(EVIDENCIA_TAG_START);
        if (start < 0) {
            return descripcion.trim();
        }
        int end = descripcion.indexOf(']', start + EVIDENCIA_TAG_START.length());
        if (end < 0) {
            return descripcion.trim();
        }
        String antes = descripcion.substring(0, start).trim();
        String despues = descripcion.substring(end + 1).trim();
        if (antes.isEmpty()) {
            return despues;
        }
        return despues.isEmpty() ? antes : (antes + " " + despues);
    }

    public void mostrarVisorComparativo(String titulo, String subtitulo,
                                        String rutaReferencia, String rutaEvidencia, String nota) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(titulo);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        StackPane boxRef = new StackPane();
        boxRef.getStyleClass().add("image-preview-frame");
        Image imgRef = cargarImagen(rutaReferencia, 320, 230).orElse(null);
        renderPreviewEnMarco(boxRef, imgRef, 320, 230, "Sin foto de referencia en catálogo", false);

        Label lblRef = new Label("Fotografía de referencia (Catálogo)");
        lblRef.getStyleClass().add("form-label");
        VBox colRef = new VBox(8, lblRef, boxRef);
        colRef.getStyleClass().add("form-card");
        colRef.setPadding(new Insets(12));

        StackPane boxEv = new StackPane();
        boxEv.getStyleClass().add("image-preview-frame");
        Image imgEv = cargarImagen(rutaEvidencia, 320, 230).orElse(null);
        renderPreviewEnMarco(boxEv, imgEv, 320, 230, "Archivo de evidencia no disponible", false);

        Label lblEv = new Label("Evidencia registrada (Devolución / Incidencia)");
        lblEv.getStyleClass().add("form-label");
        VBox colEv = new VBox(8, lblEv, boxEv);
        colEv.getStyleClass().add("form-card");
        colEv.setPadding(new Insets(12));

        HBox comparativa = new HBox(14, colRef, colEv);
        comparativa.setAlignment(Pos.CENTER);

        String notaLimpia = limpiarDescripcionSinTag(nota);
        Label lblNota = new Label(notaLimpia.isBlank() ? "Sin descripción adicional." : notaLimpia);
        lblNota.getStyleClass().add("form-hint");
        lblNota.setWrapText(true);
        VBox notaBar = new VBox(4, new Label("Detalle documentado:"), lblNota);
        notaBar.getStyleClass().add("lightbox-caption-bar");

        VBox body = new VBox(12, comparativa, notaBar);
        body.setPadding(new Insets(14));
        dialog.getDialogPane().setContent(body);

        UiUtil.styleDialog(dialog, titulo, subtitulo, null);
        dialog.showAndWait();
    }

    public String validarArchivoImagen(File source) throws IOException {
        if (source == null || !source.isFile()) {
            throw new IOException("El archivo de imagen seleccionado no existe.");
        }
        if (source.length() > MAX_BYTES) {
            throw new IOException("La imagen supera el tamaño máximo permitido (10 MB).");
        }
        String ext = extractExtension(source.getName());
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IOException("Formato de imagen no soportado. Use PNG, JPG, JPEG, GIF o BMP.");
        }
        return ext;
    }

    public Optional<Image> cargarImagen(String ruta, double maxW, double maxH) {
        if (ruta == null || ruta.isBlank()) {
            return Optional.empty();
        }
        try {
            Path path = Path.of(ruta.trim()).normalize();
            Path root = IMAGES_DIR.toAbsolutePath().normalize();
            Path abs = path.toAbsolutePath().normalize();
            if (!abs.startsWith(root)) {
                return Optional.empty();
            }
            return cargarDesdePath(abs, maxW, maxH);
        } catch (InvalidPathException ex) {
            return Optional.empty();
        }
    }

    public Optional<Image> cargarImagenArchivo(File file, double maxW, double maxH) {
        if (file == null) {
            return Optional.empty();
        }
        return cargarDesdePath(file.toPath(), maxW, maxH);
    }

    public void renderPreviewEnMarco(StackPane container, Image imagen, double width, double height,
                                     String placeholderTexto, boolean mostrarPillAmpliar) {
        container.getChildren().clear();
        container.setMinSize(width, height);
        container.setPrefSize(width, height);
        container.setMaxSize(Double.MAX_VALUE, height);

        if (imagen == null || imagen.isError()) {
            SVGPath cam = UiUtil.createSvgIcon(
                    "M9 2L7.17 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2h-3.17L15 2H9zm3 15c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5z",
                    width < 90 ? 0.75 : 1.05,
                    "image-placeholder-icon"
            );
            if (placeholderTexto == null || placeholderTexto.isBlank()) {
                container.getChildren().add(cam);
            } else {
                Label lbl = new Label(placeholderTexto);
                lbl.getStyleClass().add("image-placeholder-text");
                lbl.setWrapText(true);
                VBox box = new VBox(6, cam, lbl);
                box.setAlignment(Pos.CENTER);
                box.setPadding(new Insets(8));
                container.getChildren().add(box);
            }
            return;
        }

        double innerW = Math.max(24, width - 8);
        double innerH = Math.max(24, height - 8);

        ImageView view = new ImageView(imagen);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setFitWidth(innerW);
        view.setFitHeight(innerH);

        // Clip con esquinas suavizadas adaptado al tamaño real renderizado
        double[] dims = computeFittedSize(imagen.getWidth(), imagen.getHeight(), innerW, innerH);
        Rectangle clip = new Rectangle(dims[0], dims[1]);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        view.setClip(clip);

        container.getChildren().add(view);

        if (mostrarPillAmpliar) {
            Label pill = new Label("Clic para ampliar");
            pill.getStyleClass().add("image-hover-pill");
            StackPane.setAlignment(pill, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(pill, new Insets(0, 8, 8, 0));
            container.getChildren().add(pill);
        }
    }

    public void mostrarVisorElegante(Recurso recurso) {
        if (recurso == null) {
            return;
        }
        Optional<Image> opt = cargarImagen(recurso.getImagenRuta(), 700, 440);
        if (opt.isEmpty()) {
            return;
        }

        Image img = opt.get();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Vista de Recurso — " + recurso.getNumeroInventario());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        ImageView view = new ImageView(img);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setFitWidth(660);
        view.setFitHeight(400);

        double[] dims = computeFittedSize(img.getWidth(), img.getHeight(), 660, 400);
        Rectangle clip = new Rectangle(dims[0], dims[1]);
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        view.setClip(clip);

        StackPane stage = new StackPane(view);
        stage.getStyleClass().add("lightbox-stage");
        stage.setPrefSize(684, 424);

        Label lblInv = new Label(recurso.getNumeroInventario());
        lblInv.getStyleClass().addAll("badge", "badge-info");

        Label lblEstado = new Label(UiUtil.formatEnum(recurso.getEstadoOperativo()));
        lblEstado.getStyleClass().addAll("badge",
                "DISPONIBLE".equals(recurso.getEstadoOperativo()) ? "badge-success" : "badge-warning");

        Label lblMeta = new Label(
                "Categoría: " + recurso.getCategoriaNombre()
                        + "  ·  Estado físico: " + UiUtil.formatEnum(recurso.getEstadoFisico())
                        + "  ·  Ubicación: " + (recurso.getUbicacion() == null ? "Sin especificar" : recurso.getUbicacion())
                        + "  ·  Custodio: " + recurso.getCustodioNombre()
        );
        lblMeta.getStyleClass().add("form-hint");
        lblMeta.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox badges = new HBox(8, lblInv, lblEstado, spacer);
        badges.setAlignment(Pos.CENTER_LEFT);

        VBox caption = new VBox(6, badges, lblMeta);
        caption.getStyleClass().add("lightbox-caption-bar");

        VBox body = new VBox(12, stage, caption);
        body.setPadding(new Insets(14));
        dialog.getDialogPane().setContent(body);

        UiUtil.styleDialog(dialog, recurso.getNombre(),
                "Fotografía institucional de referencia · " + recurso.getNumeroInventario(), null);
        dialog.showAndWait();
    }

    private Optional<Image> cargarDesdePath(Path path, double maxW, double maxH) {
        if (path == null || !Files.isRegularFile(path)) {
            return Optional.empty();
        }
        try (InputStream in = Files.newInputStream(path)) {
            Image img = new Image(in, maxW, maxH, true, true);
            return img.isError() ? Optional.empty() : Optional.of(img);
        } catch (IOException ex) {
            return Optional.empty();
        }
    }

    private static double[] computeFittedSize(double imgW, double imgH, double maxW, double maxH) {
        if (imgW <= 0 || imgH <= 0) {
            return new double[]{maxW, maxH};
        }
        double scale = Math.min(maxW / imgW, maxH / imgH);
        if (scale > 1.0) {
            scale = 1.0;
        }
        return new double[]{Math.max(16, imgW * scale), Math.max(16, imgH * scale)};
    }

    private static String extractExtension(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase();
    }
}
