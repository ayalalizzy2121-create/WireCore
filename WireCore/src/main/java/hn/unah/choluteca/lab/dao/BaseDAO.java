package hn.unah.choluteca.lab.dao;

import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Utilidades compartidas para mapeo de ResultSet y parámetros de CallableStatement en los DAOs.
 */
abstract class BaseDAO {

    protected static Integer getNullableInt(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }

    protected static Boolean getNullableBoolean(ResultSet rs, String col) throws SQLException {
        boolean val = rs.getBoolean(col);
        return rs.wasNull() ? null : val;
    }

    protected static LocalDateTime getLocalDateTime(ResultSet rs, String col) throws SQLException {
        Timestamp ts = rs.getTimestamp(col);
        return ts != null ? ts.toLocalDateTime() : null;
    }

    protected static LocalDate getLocalDate(ResultSet rs, String col) throws SQLException {
        Date d = rs.getDate(col);
        return d != null ? d.toLocalDate() : null;
    }

    protected static void setNullableInt(CallableStatement cs, int index, Integer value) throws SQLException {
        if (value == null || value <= 0) {
            cs.setNull(index, Types.INTEGER);
        } else {
            cs.setInt(index, value);
        }
    }

    protected static void setNullableDate(CallableStatement cs, int index, LocalDate value) throws SQLException {
        if (value == null) {
            cs.setNull(index, Types.DATE);
        } else {
            cs.setDate(index, Date.valueOf(value));
        }
    }

    protected static void setNullableTimestamp(CallableStatement cs, int index, LocalDateTime value) throws SQLException {
        if (value == null) {
            cs.setNull(index, Types.TIMESTAMP);
        } else {
            cs.setTimestamp(index, Timestamp.valueOf(value));
        }
    }
}
