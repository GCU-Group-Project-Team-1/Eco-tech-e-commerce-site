package com.eco_tech.eco_tech_e_commerce_site.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

// little helpers so the services aren't full of try/catch and casts
final class Sql {

    interface Call<T> {
        T run() throws SQLException;
    }

    private Sql() {
    }

    // DBManager throws checked SQLExceptions, wrap them so the services stay readable
    static <T> T run(Call<T> call) {
        try {
            return call.run();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    static Integer toInt(Object value) {
        return value == null ? null : ((Number) value).intValue();
    }

    static BigDecimal toDecimal(Object value) {
        if (value == null) return null;
        return value instanceof BigDecimal ? (BigDecimal) value : new BigDecimal(value.toString());
    }

    static boolean toBool(Object value) {
        if (value instanceof Boolean b) return b;
        return value != null && ((Number) value).intValue() != 0;
    }

    static LocalDateTime toDateTime(Object value) {
        if (value instanceof Timestamp t) return t.toLocalDateTime();
        if (value instanceof LocalDateTime d) return d;
        return null;
    }
}
