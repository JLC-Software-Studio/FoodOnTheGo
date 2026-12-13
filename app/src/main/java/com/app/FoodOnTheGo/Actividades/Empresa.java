package com.app.FoodOnTheGo.Actividades;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;
import com.app.FoodOnTheGo.R;

/**
 * Clase que representa la pantalla de información de la empresa dentro de la app FoodOnTheGo.
 * Muestra información sobre la visión, misión y valores de la empresa.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class Empresa extends AppCompatActivity {

    /**
     * Método que se ejecuta al crear la actividad.
     * Inicializa la vista y muestra la información de la empresa en un TextView.
     *
     * @param savedInstanceState Estado guardado previamente de la actividad, o null si no hay.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empresa);

        TextView textViewCompanyInfo = findViewById(R.id.textViewCompanyInfo);
        textViewCompanyInfo.setText(getString(R.string.empresa));
    }
}
