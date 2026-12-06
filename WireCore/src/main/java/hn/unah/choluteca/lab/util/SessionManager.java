package hn.unah.choluteca.lab.util;

import hn.unah.choluteca.lab.model.Custodio;

/**
 * Mantiene la sesión del custodio o auditor autenticado y provee helpers de autorización.
 */
public final class SessionManager {

    private static volatile Custodio currentCustodio;

    private SessionManager() {
    }

    public static void setCurrentCustodio(Custodio custodio) {
        currentCustodio = custodio;
    }

    public static Custodio getCurrentCustodio() {
        return currentCustodio;
    }

    public static void clear() {
        currentCustodio = null;
    }

    public static boolean isAuthenticated() {
        return currentCustodio != null;
    }

    public static boolean isJefe() {
        return currentCustodio != null && "JEFE_LABORATORIO".equals(currentCustodio.getRol());
    }

    public static boolean isAuditor() {
        return currentCustodio != null && "AUDITOR".equals(currentCustodio.getRol());
    }

    public static boolean isCustodio() {
        return currentCustodio != null && "CUSTODIO".equals(currentCustodio.getRol());
    }

    public static boolean canOperateLoansAndInventory() {
        return isJefe() || isCustodio();
    }

    public static boolean canManageCustodio(int idCustodioRecurso) {
        if (currentCustodio == null) {
            return false;
        }
        if (isJefe()) {
            return true;
        }
        return isCustodio() && currentCustodio.getIdCustodio() == idCustodioRecurso;
    }

    /**
     * Retorna el filtro de custodio a enviar a los procedimientos almacenados:
     * 0 significa vista global (Jefe o Auditor); para un Custodio regular retorna su propio ID.
     */
    public static int getCustodioFilterId() {
        Custodio actual = currentCustodio;
        if (actual == null) {
            return -1;
        }
        if ("JEFE_LABORATORIO".equals(actual.getRol()) || "AUDITOR".equals(actual.getRol())) {
            return 0;
        }
        return actual.getIdCustodio();
    }
}
