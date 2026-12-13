package com.app.FoodOnTheGo.Actividades;

import java.util.Random;

/*
 * Clase DniGenerador para generar DNI's en español.
 * @author Jose Luis Cabañas Cabañas
 * @version 1.1
 * @since 15-11-2024
 * PROYECTO - DAM - 2024/2025
 */

public class DniGenerador {
    // Array de letras posibles en un DNI español
    private static final char[] LETRAS_DNI = {'T', 'R', 'W', 'A', 'G', 'M', 'Y', 'F', 'P', 'D', 'X', 'B',
            'N', 'J', 'Z', 'S', 'Q', 'V', 'H', 'L', 'C', 'K', 'E'};

    /**
     * Genera un DNI español válido en el formato 12345678Z.
     *
     * @return Un DNI válido.
     */
    public static String generarDniEspañol() {
        Random random = new Random();

        // Generar los 8 dígitos del número de DNI
        int numeroDni = random.nextInt(100000000); // Número entre 0 y 99999999

        // Calcular la letra correspondiente
        char letra = LETRAS_DNI[numeroDni % 23];

        // Devolver el DNI en el formato correcto
        return String.format("%08d%c", numeroDni, letra);
    }
}
