# Wire Core — Sistema de Gestión de Préstamos de Laboratorio (UNAH Choluteca)

**Wire Core** es una aplicación de escritorio en **Java (JDK 25)** + **JavaFX 25** con paleta oficial institucional de la **UNAH** (`#002855` y `#FFC72C`), bajo arquitectura **Modelo–Vista–Controlador (MVC)**, persistencia en **MySQL 8.0** mediante **JDBC y procedimientos almacenados exclusivamente**, diseñada a partir del levantamiento de requerimientos del Laboratorio de Informática / Redes (UNAH Choluteca).

---

## 1. Stack Tecnológico

| Componente | Tecnología |
| --- | --- |
| Lenguaje | Java JDK 25 (`maven.compiler.release=25`) |
| Interfaz gráfica | JavaFX 25 (`javafx-controls`, `javafx-fxml`) |
| IDE / Construcción | Apache NetBeans 31 / Maven (`javafx-maven-plugin`) |
| Arquitectura | Modelo–Vista–Controlador (MVC) |
| Base de datos | MySQL 8.0 (`lab_unah_choluteca`, InnoDB, `utf8mb4`, **25 tablas en 3FN / BCNF**) |
| Persistencia | JDBC (`mysql-connector-j:9.2.0`) + **30 Procedimientos Almacenados** + **5 Vistas** + **3 Triggers** |

---

## 2. Reglas de Negocio Implementadas

1. **Usuarios Internos y Respaldo Docente:**
   - Estudiantes identificados por **Número de Cuenta UNAH** y docentes por **Código de Empleado**. No se admiten personas externas.
   - Si solicita un **estudiante de otra carrera** (distinta de Ingeniería en Sistemas), el procedimiento `sp_prestamo_registrar_completo` exige obligatoriamente asignar un **Docente Responsable** activo.
2. **Custodia Descentralizada:**
   - Cada recurso pertenece a un custodio autorizado (`Ing. Dorian`, `Ph.D. Wilson Villanueva`, `Lic. Víctor`).
   - Los custodios solo pueden aprobar entregas, devoluciones, editar fichas o resolver incidencias de sus propios recursos; `JEFE_LABORATORIO` tiene supervisión global y `AUDITOR` cuenta con acceso de consulta y actas de levantamiento físico.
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
3. Verifique que la base `lab_unah_choluteca` se creó con sus **25 tablas normalizadas (3FN / BCNF)**, **5 vistas**, **3 triggers**, **30 procedimientos almacenados** y datos iniciales (incluidas las 14 fotografías de referencia en `imagenes_recursos/`).

### Credenciales de Prueba Precargadas

| Usuario | Contraseña | Rol | Persona / Área |
| --- | --- | --- | --- |
| `dorian` | `Admin123!` | `JEFE_LABORATORIO` | Ing. Dorian — Laboratorios y Redes |
| `wilson` | `Lab123!` | `CUSTODIO` | Ph.D. Wilson Octavio Villanueva Castillo — IoT, Sensores y Kits |
| `victor` | `Lab123!` | `CUSTODIO` | Lic. Víctor — Televisores / Área de Innovación |
| `auditoria` | `Audit123!` | `AUDITOR` | Comisión de Auditoría UNAH |

*(Las tarjetas con estas credenciales visibles en la pantalla de Login pueden mostrarse u ocultarse cambiando `MOSTRAR_CREDENCIALES_PRUEBA` en `LoginController.java`.)*

---

## 4. Configuración y Ejecución del Proyecto JavaFX

1. Ajuste sus credenciales MySQL en `db.properties` en la raíz del proyecto (por defecto `localhost:3306`, usuario `root`, contraseña vacía), o desde el botón **"Configurar BD"** en la pantalla de Login.
2. **Desde Apache NetBeans 31:**
   - `File -> Open Project...` y seleccione la carpeta del proyecto.
   - Clic derecho sobre el proyecto -> **Run** (usa `nbactions.xml` -> `javafx:run`).
3. **Desde terminal con Maven:**
   ```bash
   mvn clean javafx:run
   ```

---

## 5. HTML, CSS, XML y Correo Electrónico (SMTP)

- **XML (FXML / Maven / NetBeans):** Las 8 pantallas en `src/main/resources/fxml/`, `pom.xml` y `nbactions.xml`.
- **CSS:** Hoja institucional UNAH en `src/main/resources/css/styles.css` + estilos integrados en plantillas HTML5.
- **HTML5:** Plantillas en `src/main/resources/templates/` (`comprobante_prestamo.html`, `reporte_tabla.html`, `correo_notificacion.html`) para comprobantes imprimibles, reportes web y correos electrónicos.
- **Correo electrónico SMTP (`mail.properties`):** Envío real mediante Jakarta Mail (`smtp.gmail.com:587` con contraseña de aplicación o `smtp.office365.com:587`) configurable desde el botón **"Configurar Correo"** en la barra lateral. Cuando SMTP está desactivado, guarda automáticamente una vista previa `.html` en `correos_generados/`.

---

## 6. Estructura del Proyecto

```text
├── pom.xml
├── nbactions.xml
├── db.properties
├── mail.properties
├── ejecutar_app.bat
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
