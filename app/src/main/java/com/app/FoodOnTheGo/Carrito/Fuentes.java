package com.app.FoodOnTheGo.Carrito;


import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;

import java.io.IOException;


/**
 * Clase para gestionar las fuentes de texto.
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class Fuentes {
    /**
     * Obtiene una fuente de texto.
     * @param fontName
     * @return
     * @throws IOException
     */
    public static PdfFont getFont(String fontName) throws IOException {
        return PdfFontFactory.createFont(fontName);
    }
}
