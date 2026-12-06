package hn.unah.choluteca.lab.util;

import java.math.BigDecimal;
import java.time.Year;
import java.util.regex.Pattern;

/**
 * Utilidades de validación y formateo adaptadas a Honduras y UNAH Campus Choluteca.
 */
public final class ValidationUtil {

    private static final Pattern CUENTA_UNAH = Pattern.compile("^(19|20)\\d{9}$");
    private static final Pattern TELEFONO_HN = Pattern.compile("^[23789]\\d{3}-?\\d{4}$");
    private static final Pattern EMAIL_BASICO = Pattern.compile("^[^\\s@,;:]+@[^\\s@,;:]+\\.[^\\s@,;:]{2,}$");
    private static final Pattern NOMBRE_PERSONA = Pattern.compile("^[\\p{L}][\\p{L}\\s.'-]*$");
    private static final Pattern HOST_VALIDO = Pattern.compile("^[a-zA-Z0-9]([a-zA-Z0-9.-]*[a-zA-Z0-9])?$");
    private static final Pattern DB_NAME_VALIDO = Pattern.compile("^[a-zA-Z0-9_]+$");
    private static final Pattern USER_VALIDO = Pattern.compile("^[a-zA-Z0-9._@-]+$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    public static String validarCuentaUnah(String cuenta) {
        if (isBlank(cuenta)) {
            return "Ingrese el Número de Cuenta UNAH del estudiante.";
        }
        String trimmed = cuenta.trim();
        if (!trimmed.matches("\\d+")) {
            return "El Número de Cuenta UNAH solo debe contener dígitos (sin letras, espacios ni guiones).";
        }
        if (trimmed.length() != 11) {
            return "El Número de Cuenta UNAH debe tener exactamente 11 dígitos (ingresó " + trimmed.length() + ").";
        }
        int anio = Integer.parseInt(trimmed.substring(0, 4));
        int maxAnio = Year.now().getValue() + 1;
        if (!CUENTA_UNAH.matcher(trimmed).matches() || anio < 1950 || anio > maxAnio) {
            return "Los primeros 4 dígitos del Número de Cuenta deben ser un año de ingreso válido entre 1950 y "
                    + maxAnio + " (ej. 20232000145).";
        }
        return null;
    }

    /**
     * Valida el formato oficial de Número de Cuenta estudiantil de la UNAH: exactamente 11 dígitos
     * iniciando con el año de ingreso válido (ej. 20232000145, 20242000312).
     */
    public static boolean isValidCuentaUnah(String cuenta) {
        return validarCuentaUnah(cuenta) == null;
    }

    public static String validarNombrePersona(String nombre, String etiqueta) {
        String label = isBlank(etiqueta) ? "El nombre" : etiqueta;
        if (isBlank(nombre)) {
            return "Ingrese " + label.toLowerCase() + ".";
        }
        String trimmed = nombre.trim();
        if (trimmed.length() > 120) {
            return label + " no debe superar los 120 caracteres.";
        }
        if (!NOMBRE_PERSONA.matcher(trimmed).matches()) {
            return label + " solo debe contener letras y espacios (sin números ni símbolos).";
        }
        if (trimmed.replaceAll("[^\\p{L}]", "").length() < 2) {
            return label + " debe tener al menos 2 letras.";
        }
        return null;
    }

    public static boolean isValidNombrePersona(String nombre) {
        return validarNombrePersona(nombre, "El nombre") == null;
    }

    public static boolean isValidHost(String host) {
        if (isBlank(host)) {
            return false;
        }
        String trimmed = host.trim();
        return !trimmed.contains("..") && HOST_VALIDO.matcher(trimmed).matches();
    }

    public static boolean isValidDbName(String dbName) {
        return !isBlank(dbName) && DB_NAME_VALIDO.matcher(dbName.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return !isBlank(username) && USER_VALIDO.matcher(username.trim()).matches();
    }

    public static String validarTelefonoHonduras(String telefono) {
        if (isBlank(telefono)) {
            return null;
        }
        String trimmed = telefono.trim();
        if (!trimmed.matches("[0-9\\-]+") || trimmed.contains("--")
                || trimmed.startsWith("-") || trimmed.indexOf('-') != trimmed.lastIndexOf('-')) {
            return "El teléfono solo debe contener números y un guion opcional (ej. 9845-1122).";
        }
        String digits = trimmed.replaceAll("\\D", "");
        if (digits.length() != 8) {
            return "El teléfono de Honduras debe tener exactamente 8 dígitos (ingresó " + digits.length() + ").";
        }
        if (!TELEFONO_HN.matcher(digits).matches()) {
            return "El teléfono de Honduras debe iniciar con 2, 3, 7, 8 o 9 (ej. 9845-1122).";
        }
        return null;
    }

    /**
     * Valida teléfono estándar de Honduras (8 dígitos iniciando con 2, 3, 7, 8 o 9, con o sin guion).
     */
    public static boolean isValidTelefonoHonduras(String telefono) {
        return validarTelefonoHonduras(telefono) == null;
    }

    /**
     * Normaliza un teléfono hondureño de 8 dígitos al formato XXXX-XXXX.
     */
    public static String formatTelefonoHonduras(String telefono) {
        if (isBlank(telefono)) {
            return "";
        }
        String digits = telefono.replaceAll("\\D", "");
        if (digits.length() == 8) {
            return digits.substring(0, 4) + "-" + digits.substring(4);
        }
        return telefono.trim();
    }

    public static String validarEmail(String correo, boolean obligatorio) {
        if (isBlank(correo)) {
            return obligatorio ? "Ingrese un correo electrónico válido (ej. nombre@unah.hn)." : null;
        }
        if (!EMAIL_BASICO.matcher(correo.trim()).matches()) {
            return "Ingrese un correo electrónico válido (ej. nombre@unah.hn).";
        }
        return null;
    }

    public static boolean isValidEmail(String correo) {
        return validarEmail(correo, false) == null;
    }

    public static boolean isValidPuerto(String puerto) {
        if (isBlank(puerto)) {
            return false;
        }
        try {
            int p = Integer.parseInt(puerto.trim());
            return p >= 1 && p <= 65535;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static Integer parseOptionalPositiveInt(String text) {
        if (isBlank(text)) {
            return null;
        }
        int value;
        try {
            value = Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingrese un número entero positivo válido (sin letras, símbolos ni negativos).");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("El valor debe ser un número entero mayor que cero.");
        }
        return value;
    }

    public static BigDecimal parseOptionalNonNegativeDecimal(String text) {
        if (isBlank(text)) {
            return null;
        }
        BigDecimal val;
        try {
            val = new BigDecimal(text.trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingrese un monto numérico válido mayor o igual a cero (ej. 450.00).");
        }
        if (val.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo.");
        }
        return val;
    }
}
