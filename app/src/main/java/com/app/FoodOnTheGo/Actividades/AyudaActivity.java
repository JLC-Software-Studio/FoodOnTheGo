package com.app.FoodOnTheGo.Actividades;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.app.FoodOnTheGo.R;

/**
 * Clase que maneja la pantalla de ayuda dentro de la aplicación FoodOnTheGo.
 * Proporciona métodos para contactar con el soporte mediante email o WhatsApp.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class AyudaActivity extends AppCompatActivity {

    /**
     * Método que se ejecuta al crear la actividad.
     * Inicializa los elementos de la vista y configura los listeners para el contacto por email y WhatsApp.
     *
     * @param savedInstanceState Estado guardado previamente de la actividad, o null si no hay.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        TextView emailContact = findViewById(R.id.email_contact);
        TextView whatsappContact = findViewById(R.id.whatsapp_contact);

        /**
         * Listener para el contacto por email. Al hacer clic, se abre la aplicación de email
         * con el destinatario predefinido.
         */
        emailContact.setOnClickListener(v -> {
            String target = getString(R.string.support_email).trim();
            if (target.isEmpty()) {
                Toast.makeText(this, R.string.support_channel_unavailable, Toast.LENGTH_SHORT).show();
                return;
            }
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", target, null));
            startActivity(Intent.createChooser(emailIntent, getString(R.string.support_email_label)));
        });

        /**
         * Listener para el contacto por WhatsApp. Al hacer clic, se abre WhatsApp con un mensaje predefinido
         * y el número de contacto.
         */
        whatsappContact.setOnClickListener(v -> {
            String phoneNumber = getString(R.string.support_whatsapp).trim();
            if (!phoneNumber.matches("[1-9][0-9]{7,14}")) {
                Toast.makeText(this, R.string.support_channel_unavailable, Toast.LENGTH_SHORT).show();
                return;
            }
            String message = "Hola, necesito asistencia con la aplicación FoodOnTheGo.";
            String url = "https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(message);

            Intent whatsappIntent = new Intent(Intent.ACTION_VIEW);
            whatsappIntent.setData(Uri.parse(url));
            startActivity(whatsappIntent);
        });
    }
}
