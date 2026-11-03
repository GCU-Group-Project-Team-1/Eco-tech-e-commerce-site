package com.eco_tech.eco_tech_e_commerce_site.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SqlTest {

    @Test
    void runGivesBackWhatTheCallReturns() {
        assertThat(Sql.run(() -> 42)).isEqualTo(42);
    }

    @Test
    void runTurnsSqlExceptionsIntoUncheckedOnes() {
        assertThatThrownBy(() -> Sql.run(() -> {
            throw new SQLException("table missing");
        }))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Database error")
                .hasMessageContaining("table missing");
    }

    @Test
    void toIntHandlesNullAndOtherNumberTypes() {
        assertThat(Sql.toInt(null)).isNull();
        assertThat(Sql.toInt(new BigDecimal("88"))).isEqualTo(88);
        assertThat(Sql.toInt(5L)).isEqualTo(5);
    }

    @Test
    void toDecimalHandlesNullAndOtherNumberTypes() {
        assertThat(Sql.toDecimal(null)).isNull();
        assertThat(Sql.toDecimal(5)).isEqualByComparingTo("5");
        assertThat(Sql.toDecimal(new BigDecimal("1.50"))).isEqualByComparingTo("1.50");
    }

    @Test
    void toBoolUnderstandsBooleansAndZeroOne() {
        assertThat(Sql.toBool(Boolean.TRUE)).isTrue();
        assertThat(Sql.toBool(1)).isTrue();
        assertThat(Sql.toBool(0)).isFalse();
        assertThat(Sql.toBool(null)).isFalse();
    }

    @Test
    void toDateTimeConvertsTimestampsAndIgnoresOtherThings() {
        assertThat(Sql.toDateTime(Timestamp.valueOf("2026-10-24 07:09:06")))
                .isEqualTo(LocalDateTime.of(2026, 10, 24, 7, 9, 6));
        LocalDateTime already = LocalDateTime.of(2026, 1, 1, 0, 0);
        assertThat(Sql.toDateTime(already)).isEqualTo(already);
        assertThat(Sql.toDateTime("not a date")).isNull();
    }
}
