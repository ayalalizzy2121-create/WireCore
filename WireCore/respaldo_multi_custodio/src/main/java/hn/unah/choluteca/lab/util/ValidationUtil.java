package hn.unah.choluteca.lab.util;

import java.math.BigDecimal;

/**
 * Utilidades de validación y formateo de entrada de usuario.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String safeTrim(String s) {
        return s == null ? "" : s.trim();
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
