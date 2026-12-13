package com.app.FoodOnTheGo.Pago;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.app.FoodOnTheGo.R;

/**
 * Actividad que muestra la confirmación del pago.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class ConfirmacionActivity extends AppCompatActivity {

    private TextView tvConfirmacion; // Vista para mostrar la confirmación
    /**
     * Crea la actividad y configura la interfaz de usuario.
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmacion);

        tvConfirmacion = findViewById(R.id.tvConfirmacion);

        String metodoPago = getIntent().getStringExtra("metodoPago");
        tvConfirmacion.setText("Pago realizado con: " + metodoPago);
    }
}
