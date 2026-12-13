package com.app.FoodOnTheGo.Actividades;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.Usuario;
import com.app.FoodOnTheGo.R;

import android.util.Log;
import android.content.Intent;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 *  Actividad que permite al usuario registrarse en la aplicación.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class RegistroActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etEmail;
    private EditText etTelefono;
    private EditText etPassword;
    private EditText etDireccion;
    private Button btnRegister;
    private AppDatabase db;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        // Inicializar los campos y el botón
        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etTelefono = findViewById(R.id.etTelefono);
        etPassword = findViewById(R.id.etPassword);
        etDireccion = findViewById(R.id.etDireccion);
        btnRegister = findViewById(R.id.btnRegister);

        // Obtener la instancia de la base de datos
        db = AppDatabase.getInstance(this);

        // Manejar el evento de clic en el botón de registro
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleRegistration();
            }
        });
    }

    /**
     * Genera un dniUsuario único.
     */
    private String generarDniUnico(AppDatabase db) {
        String dniUsuario;
        boolean existe;

        do {
            // Generar un nuevo DNI
            dniUsuario = DniGenerador.generarDniEspañol();

            // Comprobar si ya existe en la base de datos
            Usuario usuarioExistente = db.userDao().ObtenerUsuarioPorDni(dniUsuario);
            existe = (usuarioExistente != null);
        } while (existe); // Si ya existe, generar otro

        return dniUsuario;
    }


    /**
     * Valida si los campos de registro están llenos.
     */
    private boolean validarCampos(String nombre, String email, String telefono, String password, String direccion) {
        if (nombre.isEmpty() || email.isEmpty() || telefono.isEmpty() || password.isEmpty() || direccion.isEmpty()) {
            Toast.makeText(this, "Por favor, rellene todos los campos", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Por favor, ingrese un correo válido", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /**
     * Maneja el evento de registro del usuario.
     */
    private void handleRegistration() {
        final String nombre = etNombre.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String telefono = etTelefono.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();
        final String direccion = etDireccion.getText().toString().trim();

        if (!validarCampos(nombre, email, telefono, password, direccion)) {
            return;
        }

        // Ejecutar la inserción en la base de datos en un hilo separado
        executorService.execute(() -> {
            // Verificar si el usuario ya existe en la base de datos
            Usuario existingUsuario = db.userDao().ObtenerUsuarioPorEmail(email);
            if (existingUsuario != null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "El email ya está registrado. Por favor, use otro email.", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            // Generar un dniUsuario único
            String dniUsuario = generarDniUnico(db);

            // Crear el nuevo usuario
            Usuario nuevoUsuario = new Usuario(
                    dniUsuario,
                    nombre,
                    email,
                    telefono,
                    password,
                    direccion,
                    0,  // Puntos iniciales
                    true,  // primerInicio
                    "usuario" // Rol por defecto
            );

            // Insertar el usuario en la base de datos
            db.userDao().insert(nuevoUsuario);
            Log.d("RegistroActivity", "Usuario insertado en la base de datos");

            runOnUiThread(() -> {
                Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();

                // Marcar al usuario como nuevo y mostrar la notificación
                Notificaciones.setNewUsuario(this, true);
                Notificaciones.setDiscountUsed(this, false);
                Notificaciones.mostrarNotificacionDescuento(this);

                // Navegar a MainActivity
                Intent intent = new Intent(RegistroActivity.this, MainActivity.class);
                intent.putExtra("UsuarioName", nombre);
                intent.putExtra("UsuarioEmail", email);
                intent.putExtra("UsuarioRol", "Usuario");
                intent.putExtra("isNewUsuario", true);
                startActivity(intent);
                finish();
            });
        });
    }

    public boolean esEmailValido(String emailValido) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(emailValido).matches();
    }

    public boolean registroUsuario(String nombre, String email, String telefono, String password, String direccion) {
        if (nombre.isEmpty() || email.isEmpty() || telefono.isEmpty() || password.isEmpty() || direccion.isEmpty()) {
            return false;
        }
        return false;
    }
}
