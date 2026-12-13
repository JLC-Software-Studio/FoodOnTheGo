package com.app.FoodOnTheGo.Producto;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Actividad que muestra las ofertas disponibles.
 *
 * @author
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class OfertasActivity extends AppCompatActivity implements ProductoAdapter.ProductoClickListener {

    private static final int REQUEST_IMAGE_PICK = 100;
    private static final int REQUEST_READ_EXTERNAL_STORAGE = 101;

    // Componentes de la interfaz de usuario
    private RecyclerView recyclerViewOfertas;
    private ImageView ivImagenOferta;
    private Button btnAddOffer;

    // Datos
    private List<Articulo> ofertas;
    private Uri imagenUri; // URI de la imagen seleccionada
    private String rolUsuario;

    // Base de datos
    private AppDatabase appDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ofertas);

        // Inicializar base de datos
        appDatabase = AppDatabase.getInstance(this);

        // Inicializar componentes de la interfaz
        recyclerViewOfertas = findViewById(R.id.recycler_view_ofertas);
        btnAddOffer = findViewById(R.id.btn_add_offer);

        // Obtener el rol del usuario
        rolUsuario = getIntent().getStringExtra("UsuarioRol");

        // Ocultar botón de agregar oferta si el rol es "usuario"
        if ("usuario".equals(rolUsuario)) {
            btnAddOffer.setVisibility(View.GONE); // Oculta el botón
        }

        // Solicitar permisos para acceder al almacenamiento externo
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_READ_EXTERNAL_STORAGE);
        }

        // Configurar RecyclerView
        setupRecyclerView();

        // Acción para añadir oferta
        btnAddOffer.setOnClickListener(v -> mostrarDialogoAgregarOferta());
    }

    /**
     * Configura el RecyclerView con las ofertas.
     */
    private void setupRecyclerView() {
        recyclerViewOfertas.setLayoutManager(new LinearLayoutManager(this));
        ofertas = obtenerOfertas(); // Obtener las ofertas
        ProductoAdapter adapter = new ProductoAdapter(this, ofertas, this, "", false, appDatabase);
        recyclerViewOfertas.setAdapter(adapter);
    }

    /**
     * Obtiene la lista de ofertas.
     *
     * @return Lista de objetos Articulo representando las ofertas.
     */
    private List<Articulo> obtenerOfertas() {
        List<Articulo> ofertas = new ArrayList<>();
        ofertas.add(new Articulo(1, "Pizza Margherita", 6.39, "Oferta especial de la semana", R.drawable.pizza_margherita));
        ofertas.add(new Articulo(2, "Ensalada Griega", 4.80, "Oferta solo este mes", R.drawable.ensalada_griega));
        return ofertas;
    }

    @Override
    public void onProductoClick(Articulo articulo, ImageView imageView) {
        mostrarOpcionesOferta(articulo);
    }

    /**
     * Muestra las opciones al hacer clic en una oferta.
     *
     * @param articulo El Articulo clicado.
     */
    private void mostrarOpcionesOferta(Articulo articulo) {
        if ("usuario".equals(rolUsuario)) {
            // Si el rol es "usuario", muestra un mensaje informativo
            Toast.makeText(this, "No tienes permisos para editar o eliminar ofertas.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Opciones de la oferta")
                .setItems(new String[]{"Editar", "Eliminar"}, (dialog, which) -> {
                    if (which == 0) { // Editar
                        mostrarDialogoEditarOferta(articulo);
                    } else if (which == 1) { // Eliminar
                        eliminarOferta(articulo);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Muestra el diálogo para agregar una nueva oferta.
     */
    private void mostrarDialogoAgregarOferta() {
        mostrarDialogoOferta(new Articulo(), false);
    }

    /**
     * Muestra el diálogo para editar una oferta existente.
     *
     * @param articulo El Articulo a editar.
     */
    private void mostrarDialogoEditarOferta(Articulo articulo) {
        mostrarDialogoOferta(articulo, true);
    }

    /**
     * Muestra el diálogo para agregar o editar una oferta.
     *
     * @param articulo  El Articulo a agregar o editar.
     * @param esEdicion True si es edición, false si es agregar.
     */
    private void mostrarDialogoOferta(Articulo articulo, boolean esEdicion) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_crear_oferta, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(esEdicion ? "Editar Oferta" : "Agregar Nueva Oferta");
        builder.setView(dialogView);

        // Inicializar componentes del diálogo
        EditText editTextNombre = dialogView.findViewById(R.id.editTextNombre);
        EditText editTextDescripcion = dialogView.findViewById(R.id.editTextDescripcion);
        EditText editTextPrecio = dialogView.findViewById(R.id.editTextPrecio);
        ivImagenOferta = dialogView.findViewById(R.id.ivImagenOferta);
        Button btnSeleccionarImagen = dialogView.findViewById(R.id.btnSeleccionarImagen);

        // Prellenar los campos si es edición
        if (esEdicion) {
            editTextNombre.setText(articulo.getNombre());
            editTextDescripcion.setText(articulo.getDescripcion());
            editTextPrecio.setText(String.valueOf(articulo.getPrecio()));
            if (articulo.getImagenUri() != null) {
                ivImagenOferta.setImageURI(Uri.parse(articulo.getImagenUri()));
            } else {
                ivImagenOferta.setImageResource(articulo.getImagen());
            }
            imagenUri = articulo.getImagenUri() != null ? Uri.parse(articulo.getImagenUri()) : null;
        }

        // Acción para seleccionar imagen
        btnSeleccionarImagen.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, REQUEST_IMAGE_PICK);
        });

        builder.setPositiveButton(esEdicion ? "Guardar" : "Agregar", (dialog, which) -> {
            // Obtener datos ingresados
            String nombre = editTextNombre.getText().toString().trim();
            String descripcion = editTextDescripcion.getText().toString().trim();
            String precioStr = editTextPrecio.getText().toString().trim();

            // Validar entradas
            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre no puede estar vacío.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (descripcion.isEmpty()) {
                Toast.makeText(this, "La descripción no puede estar vacía.", Toast.LENGTH_SHORT).show();
                return;
            }

            double precio;
            try {
                precio = Double.parseDouble(precioStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "El precio debe ser un número válido.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (imagenUri == null) {
                Toast.makeText(this, "Por favor, selecciona una imagen.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Establecer propiedades del Articulo
            articulo.setNombre(nombre);
            articulo.setDescripcion(descripcion);
            articulo.setPrecio(precio);
            articulo.setImagenUri(imagenUri.toString());

            // Guardar o actualizar según el caso
            if (esEdicion) {
                actualizarOfertaEnBD(articulo);
            } else {
                insertarOfertaEnBD(articulo);
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    /**
     * Inserta una nueva oferta en la lista y actualiza el adaptador.
     *
     * @param nuevaOferta El nuevo Articulo a agregar.
     */
    private void insertarOfertaEnBD(Articulo nuevaOferta) {
        ofertas.add(nuevaOferta);
        recyclerViewOfertas.getAdapter().notifyDataSetChanged();
        Toast.makeText(this, "Oferta añadida con éxito", Toast.LENGTH_SHORT).show();
    }

    /**
     * Actualiza una oferta existente en la lista y actualiza el adaptador.
     *
     * @param ofertaActualizada El Articulo con datos actualizados.
     */
    private void actualizarOfertaEnBD(Articulo ofertaActualizada) {
        int index = ofertas.indexOf(ofertaActualizada);
        if (index != -1) {
            ofertas.set(index, ofertaActualizada);
            recyclerViewOfertas.getAdapter().notifyDataSetChanged();
            Toast.makeText(this, "Oferta actualizada con éxito", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Elimina una oferta de la lista y actualiza el adaptador.
     *
     * @param articulo El Articulo a eliminar.
     */
    private void eliminarOferta(Articulo articulo) {
        ofertas.remove(articulo);
        recyclerViewOfertas.getAdapter().notifyDataSetChanged();
        Toast.makeText(this, "Oferta eliminada con éxito", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Manejar el resultado de la selección de imagen
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();

            // Validar tipo de archivo
            if (selectedImageUri != null) {
                String mimeType = getContentResolver().getType(selectedImageUri);
                if (mimeType != null && (mimeType.equals("image/jpeg") || mimeType.equals("image/png") || mimeType.equals("image/webp"))) {
                    imagenUri = selectedImageUri; // Guarda la URI de la imagen
                    ivImagenOferta.setImageURI(imagenUri); // Muestra la imagen en el ImageView
                } else {
                    Toast.makeText(this, "Por favor, selecciona una imagen válida (JPEG, PNG o WEBP).", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // Manejar el resultado de la solicitud de permisos
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_READ_EXTERNAL_STORAGE) {
            if (!(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Toast.makeText(this, "Permiso denegado para leer el almacenamiento externo.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
