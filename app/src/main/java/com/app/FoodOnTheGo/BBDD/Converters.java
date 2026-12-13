package com.app.FoodOnTheGo.BBDD;

import androidx.room.TypeConverter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Clase que convierte objetos de tipo LocalDate a cadenas y viceversa.
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class Converters {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

    @TypeConverter
    public static LocalDate fromString(String value) {
        return value == null ? null : LocalDate.parse(value, formatter);
    }

    @TypeConverter
    public static String fromLocalDate(LocalDate date) {
        return date == null ? null : date.format(formatter);
    }
}
