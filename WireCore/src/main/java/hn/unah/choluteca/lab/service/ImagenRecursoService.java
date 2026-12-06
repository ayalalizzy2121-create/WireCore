package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.model.Recurso;
import hn.unah.choluteca.lab.util.UiUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Set;

/**
 * Gestiona almacenamiento local, miniaturas redondeadas con proporción preservada
 * y visor lightbox elegante para las fotografías de los dispositivos del laboratorio.
 */
public final class ImagenRecursoService {

    private static final Path IMAGES_DIR = Path.of("imagenes_recursos");
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "webp");
    private static final long MAX_BYTES = 10L * 1024L * 1024L;
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public File seleccionarImagenArchivo(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar fotografía del recurso");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Imágenes (*.png, *.jpg, *.jpeg, *.gif, *.webp)",
                "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp"
        ));
        return chooser.showOpenDialog(owner);
    }

    public String guardarCopiaLocal(File source, String numeroInventario) throws IOException {
        if (source == null || !source.isFile()) {
            throw new IOException("El archivo de imagen seleccionado no existe.");
        }
        if (source.length() > MAX_BYTES) {
            throw new IOException("La imagen supera el tamaño máximo permitido (10 MB).");
        }

        String ext = extractExtension(source.getName());
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IOException("Formato de imagen no soportado. Use PNG, JPG, JPEG, GIF o WEBP.");
        }

        Files.createDirectories(IMAGES_DIR);
        String cleanCode = (numeroInventario == null || numeroInventario.isBlank() ? "recurso" : numeroInventario)
                .replaceAll("[^a-zA-Z0-9_-]", "_");
        String targetName = cleanCode + "_" + LocalDateTime.now().format(FILE_TS) + "." + ext;
        Path target = IMAGES_DIR.resolve(targetName);
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return IMAGES_DIR.getFileName().toString() + "/" + targetName;
    }

    public Optional<Image> cargarImagen(String ruta, double maxW, double maxH) {
        if (ruta == null || ruta.isBlank()) {
            return Optional.empty();
        }
        Path path = Path.of(ruta.trim());
        return cargarDesdePath(path, maxW, maxH);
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
