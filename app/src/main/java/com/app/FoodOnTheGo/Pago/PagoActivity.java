package com.app.FoodOnTheGo.Pago;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.app.FoodOnTheGo.R;

/**
 * Actividad que maneja el proceso de pago.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class PagoActivity extends AppCompatActivity {

    private RadioButton rbTarjeta, rbPayPal, rbEfectivo;
    private Button btnPagar;

    /**
     * Crea la actividad y configura la interfaz de usuario.
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pago);

        rbTarjeta = findViewById(R.id.rbTarjeta);
        rbPayPal = findViewById(R.id.rbPayPal);
        rbEfectivo = findViewById(R.id.rbEfectivo);
        btnPagar = findViewById(R.id.btnPagar);

        btnPagar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handlePayment();
            }
        });
    }
    /**
     * Maneja el proceso de pago.
     */
    private void handlePayment() {
        if (rbTarjeta.isChecked()) {
            Toast.makeText(this, "Pago con Tarjeta seleccionado", Toast.LENGTH_SHORT).show();
            // Lógica ficticia para pago con tarjeta
            confirmacionPago("Tarjeta");
        } else if (rbPayPal.isChecked()) {
            Toast.makeText(this, "Pago con PayPal seleccionado", Toast.LENGTH_SHORT).show();
            // Lógica ficticia para pago con PayPal
            confirmacionPago("PayPal");
        } else if (rbEfectivo.isChecked()) {
            Toast.makeText(this, "Pago en Efectivo seleccionado", Toast.LENGTH_SHORT).show();
            // Lógica ficticia para pago en efectivo
            confirmacionPago("Efectivo");
        } else {
            Toast.makeText(this, "Por favor, seleccione un método de pago", Toast.LENGTH_SHORT).show();
        }
    }
    /**
     * Procede a la confirmación del pago.
     * @param metodoPago
     */
    private void confirmacionPago(String metodoPago) {
        Intent intent = new Intent(this, ConfirmacionActivity.class);
        intent.putExtra("metodoPago", metodoPago);
        startActivity(intent);
    }
}
