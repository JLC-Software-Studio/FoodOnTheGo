package com.app.FoodOnTheGo.Actividades;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.Usuario;
import com.app.FoodOnTheGo.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import java.util.Random;


/**
 * Actividad que permite al usuario editar su perfil.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class PerfilActivity extends AppCompatActivity {

    private EditText etProfileName; // Campo de texto para el nombre del usuario
    private EditText etProfilePhone; // Campo de texto para el teléfono del usuario
    private EditText etProfileEmail; // Campo de texto para el correo electrónico del usuario
    private EditText etProfileAddress; // Campo de texto para la dirección del usuario
    private Button btnSaveProfile; // Botón para guardar los cambios en el perfil
    private ImageView imageViewQRCode; // Vista para mostrar el código QR
    private TextView tvUsuarioCode; // Vista para mostrar el código del usuario
    private AppDatabase db; // Instancia de la base de datos
    private Usuario currentUsuario; // Usuario actual
    /**
     * Método que se ejecuta cuando la actividad es creada.
     *
     * @param savedInstanceState Estado previamente guardado de la actividad, o null si no hay.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        etProfileName = findViewById(R.id.etProfileName);
        etProfilePhone = findViewById(R.id.etProfilePhone);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfileAddress = findViewById(R.id.etProfileAddress);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        imageViewQRCode = findViewById(R.id.image_view_qr_code);
        tvUsuarioCode = findViewById(R.id.tvUsuarioCode);

        db = AppDatabase.getInstance(this);  // Obtener la instancia de la base de datos

        // Obtener el correo electrónico del usuario actual
        String UsuarioEmail = getIntent().getStringExtra("UsuarioEmail");

        // Cargar la información del usuario
        new AsyncTask<Void, Void, Usuario>() {
            @Override
            protected Usuario doInBackground(Void... voids) {
                return db.userDao().ObtenerUsuarioPorEmail(UsuarioEmail);
            }

            @Override
            protected void onPostExecute(Usuario Usuario) {
                currentUsuario = Usuario;
                if (Usuario != null) {
                    etProfileName.setText(Usuario.getNombre());
                    etProfilePhone.setText(Usuario.getTelefono());
                    etProfileEmail.setText(Usuario.getEmail());
                    etProfileAddress.setText(Usuario.getDireccion());

                    // Generar y mostrar el código de usuario de 7 dígitos
                    String UsuarioCode = generateUsuarioCode();
                    tvUsuarioCode.setText("Código del Usuario: " + UsuarioCode);
                    generateQRCode(UsuarioCode);
                }
            }
        }.execute();

        btnSaveProfile.setOnClickListener(v -> handleSaveProfile());
    }
    /**
     * Maneja el evento de guardar el perfil del usuario.
     */
    private void handleSaveProfile() {
        String name = etProfileName.getText().toString().trim();
        String phone = etProfilePhone.getText().toString().trim();
        String email = etProfileEmail.getText().toString().trim();
        String address = etProfileAddress.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
        } else {
            currentUsuario.setNombre(name);
            currentUsuario.setTelefono(phone);
            currentUsuario.setEmail(email);
            currentUsuario.setDireccion(address);

            new AsyncTask<Void, Void, Void>() {
                @Override
                protected Void doInBackground(Void... voids) {
                    db.userDao().update(currentUsuario);
                    return null;
                }

                @Override
                protected void onPostExecute(Void aVoid) {
                    Toast.makeText(PerfilActivity.this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show();
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("UsuarioName", currentUsuario.getNombre());
                    resultIntent.putExtra("UsuarioEmail", currentUsuario.getEmail());
                    setResult(RESULT_OK, resultIntent);

                    // Refrescar los campos de texto con los datos actualizados
                    etProfileName.setText(currentUsuario.getNombre());
                    etProfilePhone.setText(currentUsuario.getTelefono());
                    etProfileEmail.setText(currentUsuario.getEmail());
                    etProfileAddress.setText(currentUsuario.getDireccion());

                    // Generar y mostrar el código de usuario de 7 dígitos
                    String UsuarioCode = generateUsuarioCode();
                    tvUsuarioCode.setText("Código del Usuario: " + UsuarioCode);
                    generateQRCode(UsuarioCode);

                }
            }.execute();
        }
    }
    /**
     * Genera un código de usuario de 7 dígitos aleatorio.
     *
     * @return Código de usuario generado.
     */
    private String generateUsuarioCode() {
        Random random = new Random();
        int code = 1000000 + random.nextInt(9000000); // Generar un número de 7 dígitos
        return String.valueOf(code);
    }
    /**
     * Genera y muestra un código QR para el usuario.
     *
     * @param UsuarioCode Código de usuario.
     */
    private void generateQRCode(String UsuarioCode) {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        try {
            Bitmap bitmap = toBitmap(qrCodeWriter.encode(UsuarioCode, BarcodeFormat.QR_CODE, 200, 200));
            imageViewQRCode.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }
    /**
     * Convierte una matriz de bits en un Bitmap.
     *
     * @param matrix Matriz de bits a convertir.
     * @return Bitmap convertido.
     */
    private Bitmap toBitmap(com.google.zxing.common.BitMatrix matrix) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        for (int x = 0; x < width; x++) {
            for (int y = y = 0; y < height; y++) {
                bmp.setPixel(x, y, matrix.get(x, y) ? android.graphics.Color.BLACK : android.graphics.Color.WHITE);
            }
        }
        return bmp;
    }
}
