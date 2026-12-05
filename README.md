# Wire Core — Sistema de Gestión de Préstamos de Laboratorio (UNAH Choluteca)

**Wire Core** es una aplicación de escritorio en **Java (JDK 25)** + **JavaFX 25** con paleta oficial institucional de la **UNAH** (`#002855` y `#FFC72C`), bajo arquitectura **Modelo–Vista–Controlador (MVC)** en capas, con persistencia en **MySQL 8.0** mediante **JDBC y procedimientos almacenados exclusivamente**, diseñada a partir del levantamiento de requerimientos del Laboratorio de Informática / Redes (UNAH Choluteca).

---

## 1. Stack Tecnológico

| Componente | Tecnología |
| --- | --- |
| Lenguaje | Java JDK 25 (`maven.compiler.release=25`) |
| Interfaz gráfica | JavaFX 25 (`javafx-controls`, `javafx-fxml`) |
| IDE / Construcción | Apache NetBeans / Maven (`javafx-maven-plugin`) |
| Arquitectura | Modelo–Vista–Controlador (MVC) + DAO + Service |
| Base de datos | MySQL 8.0 (`lab_unah_choluteca`, InnoDB, `utf8mb4`, **25 tablas en 3FN / BCNF**) |
| Persistencia | JDBC (`mysql-connector-j:9.2.0`) + **30 Procedimientos Almacenados** + **5 Vistas** + **3 Triggers** |

---

## 2. Reglas de Negocio Implementadas

1. **Estudiantes UNAH Choluteca (Exclusivo Estudiantes + Validaciones Honduras):**
   - Registro exclusivo para estudiantes identificados por su **Número de Cuenta UNAH** de **11 dígitos** (`202X2000XXX`) y teléfono estándar de **Honduras** de **8 dígitos** (`XXXX-XXXX`).
2. **Encargado Único del Sistema (`Ph.D. Wilson Villanueva`):**
   - Control centralizado de inventario, préstamos, devoluciones, incidencias y levantamientos físicos bajo una sola cuenta administradora (`wilson` / `Lab123!`).
3. **Inventario Mixto, Galería Normalizada y Vida Útil:**
   - Identificación única por **número de inventario institucional** y galería fotográfica normalizada en `recurso_imagenes` (con archivos locales por modelo/equipo en `imagenes_recursos/` gestionados por `ImagenRecursoService` con vista previa redondeada y visor lightbox).
   - Catálogo normalizado de fabricantes (`fabricantes`), ubicaciones físicas (`ubicaciones_fisicas`), estados (`estados_fisicos`, `estados_operativos`), accesorios reutilizables (`catalogo_accesorios`) y relación de kits (`kit_componentes`).
   - Bitácora automática en `historial_estado_recurso` y órdenes técnicas en `mantenimientos_recurso`.
4. **Préstamos Multi-Ítem, Bloqueo y Excepciones:**
   - Registro atómico transaccional en un solo llamado (`sp_prestamo_registrar_completo` con lista de ítems en JSON y bloqueo de fila `SELECT ... FOR UPDATE`).
   - Bloqueo automático si el solicitante tiene **préstamos vencidos** o **incidencias sin resolver** (con opción de excepción solo por Jefatura).
   - Validación de préstamos por horas y soporte de **excepción multi-día** con justificación obligatoria.
5. **Devolución Física e Incidencias:**
   - Muestra las observaciones previas registradas al momento de la entrega para evitar atribuir daños preexistentes al solicitante.
   - Detección automática de **retraso en devolución** y registro de daños físicos, fallas por desgaste o extravíos, con asignación de responsable y acción directa sobre el inventario (`EN_REPARACION`, `DADO_DE_BAJA`).
6. **Reportes y Auditorías:**
   - Consultas en tiempo real (*disponibilidad por tipo y custodio*, *¿quién tiene cada recurso?*, *auditoría física*), registro de actas de levantamiento (`auditorias_inventario`) y exportación a **CSV UTF-8**.

---

## 3. Instalación de la Base de Datos (MySQL 8.0)

1. Abra **MySQL Workbench** (o cliente `mysql`) y conéctese a su servidor local MySQL 8.0.
2. Abra y ejecute el script unificado:
   - `sql/00_instalar_todo.sql`
   *(También puede ejecutar en orden: `01_schema.sql`, `02_views_and_triggers.sql`, `03_stored_procedures.sql`, `04_seed_data.sql`).*
3. Verifique que la base `lab_unah_choluteca` se creó con sus **25 tablas normalizadas (3FN / BCNF)**, **5 vistas**, **3 triggers**, **30 procedimientos almacenados** y datos iniciales.

### Credencial de Acceso (Encargado Único)

| Usuario | Contraseña | Rol | Encargado |
| --- | --- | --- | --- |
| `wilson` | `Lab123!` | `JEFE_LABORATORIO` | Ph.D. Wilson Octavio Villanueva Castillo — Encargado Único del Laboratorio |

---

## 4. Configuración y Ejecución del Proyecto JavaFX

1. Ajuste sus credenciales MySQL desde el botón **"Configurar BD"** en la pantalla de Login (se guarda localmente en `db.properties`, excluido de Git) o edite la plantilla en `src/main/resources/db.properties`.
2. **Desde Apache NetBeans:**
   - `File -> Open Project...` y seleccione la carpeta `WireCore`.
   - Clic derecho sobre el proyecto -> **Run** (usa `nbactions.xml` -> `javafx:run`).
3. **Desde terminal con Maven:**
   ```bash
   mvn clean javafx:run
   ```

---

## 5. Estructura del Proyecto

```text
├── pom.xml
├── nbactions.xml
├── ejecutar_app.bat
├── .gitignore
├── sql/
│   ├── 00_instalar_todo.sql
│   ├── 01_schema.sql
│   ├── 02_views_and_triggers.sql
│   ├── 03_stored_procedures.sql
│   └── 04_seed_data.sql
└── src/main/
    ├── java/hn/unah/choluteca/lab/
    │   ├── MainApp.java / Launcher.java
    │   ├── config/      (DatabaseConfig, MailConfig, ConexionBD)
    │   ├── model/       (POJOs del dominio)
    │   ├── dao/         (8 DAOs usando exclusivamente CALL sp_*)
    │   ├── service/     (HtmlTemplateService, EmailService, NotificacionService, ImagenRecursoService)
    │   ├── controller/  (8 controladores JavaFX MVC)
    │   └── util/        (UiUtil, PasswordUtil, SessionManager, CsvExporter, AlertUtil, etc.)
    └── resources/
        ├── db.properties / mail.properties
        ├── css/styles.css
        ├── templates/   (comprobante_prestamo.html, reporte_tabla.html, correo_notificacion.html)
        └── fxml/        (Login, MainLayout, Dashboard, Usuarios, Inventario, Préstamos, Incidencias, Reportes)
```
