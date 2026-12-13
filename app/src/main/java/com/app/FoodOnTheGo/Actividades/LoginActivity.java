package com.app.FoodOnTheGo.Actividades;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.Usuario;
import com.app.FoodOnTheGo.R;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Actividad de inicio de sesión para la aplicación FoodOnTheGo.
 * Permite a los usuarios iniciar sesión, recuperar su contraseña o registrarse.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since version 1.1
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail; // Campo para el email del usuario
    private EditText etPassword; // Campo para la contraseña del usuario
    private Button btnLogin; // Botón para iniciar sesión
    private TextView tvForgotPassword; // Texto para recuperar contraseña
    private TextView tvRegister; // Texto para registrar una nueva cuenta
    private AppDatabase db; // Base de datos local de la aplicación

    /**
     * Método que se ejecuta al crear la actividad.
     * Inicializa las vistas, la base de datos y los listeners de los elementos interactivos.
     *
     * @param savedInstanceState Estado guardado previamente de la actividad, o null si no hay.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicialización de vistas
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);
        String text = "¿No tienes una cuenta?<br><b>Regístrate</b>";
        tvRegister.setText(Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY));

        // Inicialización de la base de datos
        db = AppDatabase.getInstance(this);
        // Configuración de listeners
        btnLogin.setOnClickListener(v -> handleLogin());
        tvForgotPassword.setOnClickListener(v -> handleForgotPassword());
        tvRegister.setOnClickListener(v -> navigateToRegister());
    }

    /**
     * Maneja el inicio de sesión del usuario.
     * Verifica si el email y la contraseña son válidos y permite el acceso a la aplicación si las credenciales son correctas.
     */
    private void handleLogin() {
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, introduzca Email y Contraseña", Toast.LENGTH_SHORT).show();
            Log.w("LoginWarning", "El usuario intentó iniciar sesión sin ingresar email o contraseña.");
        } else {
            Log.d("LoginProcess", "Iniciando sesión con email: " + email);
            ExecutorService executorService = Executors.newSingleThreadExecutor();
            executorService.execute(() -> {
                Usuario Usuario = db.userDao().ObtenerUsuarios(email, password);
                runOnUiThread(() -> {
                    if (Usuario != null) {
                        Log.d("LoginProcess", "Usuario encontrado en la base de datos: " + Usuario.getEmail());
                        Toast.makeText(LoginActivity.this, "Inicio de sesión correcto", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("UsuarioName", Usuario.getNombre());
                        intent.putExtra("UsuarioEmail", Usuario.getEmail());
                        intent.putExtra("isFirstLogin", Usuario.isPrimerInicio());
                        intent.putExtra("UsuarioRol", Usuario.getRol());
                        startActivity(intent);

                        if (Usuario.isPrimerInicio()) {
                            Log.d("LoginProcess", "Es el primer inicio de sesión del usuario.");
                            Usuario.setPrimerInicio(false);
                            executorService.execute(() -> db.userDao().update(Usuario));
                        }
                        finish();
                    } else {
                        Log.e("LoginError", "Email y/o contraseña incorrectos para: " + email);
                        Toast.makeText(LoginActivity.this, "Email y/o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
    }

    /** La recuperación remota requiere un servicio de restablecimiento seguro. */
    private void handleForgotPassword() {
        Toast.makeText(this, R.string.password_recovery_unavailable, Toast.LENGTH_LONG).show();
    }

    /**
     * Navega a la actividad de registro de usuarios.
     * Permite al usuario crear una nueva cuenta si no tiene una.
     */
    private void navigateToRegister() {
        Log.d("Navigation", "Navegando a la pantalla de registro.");
        Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
        startActivity(intent);
    }
}
