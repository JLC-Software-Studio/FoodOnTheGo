package com.app.FoodOnTheGo.Actividades;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.app.FoodOnTheGo.R;


/**
 * Actividad de presentación de la aplicación.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class SplashActivity extends AppCompatActivity {
    /**
     * Método que se ejecuta cuando la actividad es creada.
     *
     * @param savedInstanceState Estado previamente guardado de la actividad, o null si no hay.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.logo);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        logo.startAnimation(fadeIn);

        // Espera 4 segundos y luego lanza la actividad de inicio de sesión
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        }, 4000); // 4 segundos
    }
}
