package hn.unah.choluteca.lab.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utilidades de validación y formateo adaptadas a Honduras y UNAH Campus Choluteca.
 */
public final class ValidationUtil {

    private static final Pattern CUENTA_UNAH = Pattern.compile("^(19|20)\\d{9}$");
    private static final Pattern TELEFONO_HN = Pattern.compile("^[23789]\\d{3}-?\\d{4}$");
    private static final Pattern EMAIL_BASICO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    /**
     * Valida el formato oficial de Número de Cuenta estudiantil de la UNAH: exactamente 11 dígitos
     * iniciando con el año de ingreso (ej. 20232000145, 20242000312).
     */
    public static boolean isValidCuentaUnah(String cuenta) {
        return cuenta != null && CUENTA_UNAH.matcher(cuenta.trim()).matches();
    }

    /**
     * Valida teléfono estándar de Honduras (8 dígitos iniciando con 2, 3, 7, 8 o 9, con o sin guion).
     */
    public static boolean isValidTelefonoHonduras(String telefono) {
        if (isBlank(telefono)) {
            return true;
        }
        return TELEFONO_HN.matcher(telefono.trim()).matches();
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

    public static boolean isValidEmail(String correo) {
        if (isBlank(correo)) {
            return true;
        }
        return EMAIL_BASICO.matcher(correo.trim()).matches();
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
        int value = Integer.parseInt(text.trim());
        if (value <= 0) {
            throw new IllegalArgumentException("El valor numérico debe ser mayor que cero.");
        }
        return value;
    }

    public static BigDecimal parseOptionalNonNegativeDecimal(String text) {
        if (isBlank(text)) {
            return null;
        }
        BigDecimal val = new BigDecimal(text.trim().replace(",", "."));
        if (val.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo.");
        }
        return val;
    }
}
