package com.app.FoodOnTheGo.Carrito;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.Direccion;
import com.app.FoodOnTheGo.BBDD.Pedido;
import com.app.FoodOnTheGo.BBDD.Usuario;
import com.app.FoodOnTheGo.Producto.Articulo;
import com.app.FoodOnTheGo.R;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.property.TextAlignment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Actividad que gestiona la finalización del Pedido.
 *
 *  @author Jose Luis Cabañas Cabañas
 *  @version 1.1
 *  @date {05-12-2024}
 *  PROYECTO - DAM - 2024/2025
 */
public class FinalizarPedidoActivity extends AppCompatActivity implements FinalizarPedidoAdapter.CarritoListener {

    private static final int CODIGO_SOLICITUD_PERMISO = 100;

    private TextView textoTotal;
    private RadioGroup grupoRadioPago;
    private RadioButton radioTarjetaCredito;
    private RadioButton radioPayPal;
    private RadioButton radioEfectivo;
    private Button botonFinalizarPago;
    private ProgressBar barraProgresoPago;
    private TextView textoEstadoPago;
    private TextView textoTicket;
    private RecyclerView recyclerViewPedido;
    private FinalizarPedidoAdapter adaptadorCarrito;
    private List<Articulo> productosSeleccionados;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler handlerPrincipal = new Handler(Looper.getMainLooper());
    private AppDatabase db;
    private String emailUsuario;
    private String direccionUsuario;
    private int cantidad;
    private String descripcion;
    private int numeroTicket;
    private double total;
    private String metodoPago;
    private EditText editTextCodigoDescuento;
    private Button botonAplicarDescuento;
    private EditText editTextDireccionEntrega;
    private double descuento = 0.0;
    private String codigoDescuento = "";
    private boolean descuentoAplicado = false;
    private AlertDialog dialogoProgreso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finalizar_pedido);

        inicializarComponentes();
        configurarEventos();
    }

    /**
     * Inicializa los componentes de la interfaz y variables.
     */
    private void inicializarComponentes() {
        db = AppDatabase.getInstance(this);
        emailUsuario = getIntent().getStringExtra("UsuarioEmail");

        textoTotal = findViewById(R.id.text_total);
        grupoRadioPago = findViewById(R.id.radio_group_payment);
        radioTarjetaCredito = findViewById(R.id.radio_credit_card);
        radioPayPal = findViewById(R.id.radio_paypal);
        radioEfectivo = findViewById(R.id.radio_cash);
        botonFinalizarPago = findViewById(R.id.button_finalize_payment);
        barraProgresoPago = findViewById(R.id.progress_bar_payment);
        textoEstadoPago = findViewById(R.id.text_payment_status);
        textoTicket = findViewById(R.id.text_ticket);
        recyclerViewPedido = findViewById(R.id.recycler_view_finalizar_pedido);
        editTextCodigoDescuento = findViewById(R.id.edit_text_discount_code);
        botonAplicarDescuento = findViewById(R.id.button_apply_discount);
        editTextDireccionEntrega = findViewById(R.id.edit_text_delivery_address);

        productosSeleccionados = Carritos.getInstance().getProductos();
        adaptadorCarrito = new FinalizarPedidoAdapter(productosSeleccionados, this);
        recyclerViewPedido.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewPedido.setAdapter(adaptadorCarrito);

        actualizarTotal();
    }

    /**
     * Configura los eventos de los botones y elementos interactivos.
     */
    private void configurarEventos() {
        botonAplicarDescuento.setOnClickListener(v -> aplicarDescuento());

        botonFinalizarPago.setOnClickListener(v -> {
            int idMetodoPagoSeleccionado = grupoRadioPago.getCheckedRadioButtonId();

            if (idMetodoPagoSeleccionado == -1) {
                Toast.makeText(this, "Por favor, selecciona un método de pago", Toast.LENGTH_SHORT).show();
                return;
            }

            if (idMetodoPagoSeleccionado == R.id.radio_credit_card) {
                metodoPago = "Pago con Tarjeta";
            } else if (idMetodoPagoSeleccionado == R.id.radio_paypal) {
                metodoPago = "PayPal";
            } else if (idMetodoPagoSeleccionado == R.id.radio_cash) {
                metodoPago = "Efectivo al momento de la entrega";
            }

            mostrarResumenPedido();
        });
    }

    /**
     * Aplica el descuento al pedido.
     */
    private void aplicarDescuento() {
        String codigoDescuento = editTextCodigoDescuento.getText().toString().trim();
        if (descuentoAplicado) {
            Toast.makeText(this, "El descuento ya ha sido aplicado", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            Usuario usuario = db.userDao().ObtenerUsuarioPorEmail(emailUsuario);

            handlerPrincipal.post(() -> {
                if (usuario != null && usuario.isPrimerInicio()) {
                    boolean descuentoValido = false;
                    switch (codigoDescuento.toUpperCase()) {
                        case "FOOD20":
                            descuento = total * 0.20;
                            total -= descuento;
                            textoTotal.setText(String.format("Total después del descuento: %.2f€", total));
                            Toast.makeText(this, "Descuento FOOD20 aplicado correctamente", Toast.LENGTH_SHORT).show();
                            descuentoValido = true;
                            break;
                        default:
                            Toast.makeText(this, "Código de descuento inválido", Toast.LENGTH_SHORT).show();
                            break;
                    }

                    if (descuentoValido) {
                        usuario.setPrimerInicio(false);
                        executorService.execute(() -> db.userDao().update(usuario));
                        descuentoAplicado = true;
                    }
                } else {
                    Toast.makeText(this, "El descuento ya ha sido usado o no es válido", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    /**
     * Muestra el resumen del pedido antes de confirmar.
     */
    private void mostrarResumenPedido() {
        direccionUsuario = editTextDireccionEntrega.getText().toString().trim();
        if (direccionUsuario.isEmpty()) {
            Toast.makeText(this, "Por favor, introduce una dirección de entrega", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Resumen del Pedido")
                .setMessage("Total: " + String.format("%.2f€", total) +
                        "\nMétodo de Pago: " + metodoPago +
                        "\nDirección de Entrega: " + direccionUsuario)
                .setPositiveButton("Confirmar", (dialog, which) -> procesarPago())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Procesa el pago y genera el ticket.
     */
    private void procesarPago() {
        mostrarDialogoProgreso("Procesando pago con " + metodoPago + "...");

        executorService.execute(() -> {
            try {
                Thread.sleep(3000); // Simula un tiempo de procesamiento
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            handlerPrincipal.post(() -> {
                numeroTicket = new Random().nextInt(900) + 100; // Genera un número de ticket aleatorio de 3 dígitos
                ocultarDialogoProgreso();
                mostrarDialogoPagoCompletado();
            });
        });
    }

    /**
     * Muestra el diálogo de pago completado.
     */
    private void mostrarDialogoPagoCompletado() {
        new AlertDialog.Builder(this)
                .setTitle("Pago Completado")
                .setMessage("Su pedido ha sido procesado correctamente. Su número de ticket es: #" + numeroTicket)
                .setPositiveButton("Aceptar", (dialog, which) -> {
                    registrarPedido();
                    comprobarPermisosPDF();
                    mostrarDialogoValoracion();
                })
                .show();
    }

    /**
     * Comprueba los permisos necesarios para generar el PDF.
     */
    private void comprobarPermisosPDF() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, CODIGO_SOLICITUD_PERMISO);
        } else {
            generarPDF();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == CODIGO_SOLICITUD_PERMISO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permiso concedido. Ahora puedes generar el PDF.", Toast.LENGTH_SHORT).show();
                generarPDF();
            } else {
                Toast.makeText(this, "Permiso denegado. No se puede generar el PDF.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Genera el PDF del ticket de compra.
     */
    private void generarPDF() {
        mostrarDialogoProgreso("Generando PDF...");

        executorService.execute(() -> {
            File pdfDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "FoodOnTheGo");
            if (!pdfDir.exists()) {
                pdfDir.mkdirs();
            }
            File pdfFile = new File(pdfDir, "Pedido_" + numeroTicket + ".pdf");

            try {
                PdfWriter writer = new PdfWriter(new FileOutputStream(pdfFile));
                PdfDocument pdfDocument = new PdfDocument(writer);
                Document document = new Document(pdfDocument);

                crearContenidoPDF(document);

                document.close();

                handlerPrincipal.post(() -> {
                    Toast.makeText(this, "PDF generado: " + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
                    verPDF(pdfFile);
                    limpiarCarrito();
                    ocultarDialogoProgreso();
                });
            } catch (IOException e) {
                e.printStackTrace();
                handlerPrincipal.post(() -> {
                    Toast.makeText(this, "Error al generar el PDF.", Toast.LENGTH_SHORT).show();
                    ocultarDialogoProgreso();
                });
            }
        });
    }

    /**
     * Crea el contenido del PDF.
     *
     * @param document Documento PDF.
     * @throws IOException Excepción de entrada/salida.
     */
    private void crearContenidoPDF(Document document) throws IOException {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String fechaHora = LocalDateTime.now().format(dateTimeFormatter);

        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.getDefault());
        formatoMoneda.setMaximumFractionDigits(2);
        double subtotal = total / 1.21; // Suponiendo un IVA del 21%
        double iva = total - subtotal;
        String textoSubtotal = formatoMoneda.format(subtotal);
        String textoIVA = formatoMoneda.format(iva);
        String textoTotal = formatoMoneda.format(total);

        Paragraph titulo = new Paragraph("FoodOnTheGo\nCIF: B13829940\nDirección: Calle Princesa Número 12, Jerez de la Frontera\nTel: 641-302-404")
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER)
                .setBold()
                .setMarginBottom(10);
        document.add(titulo);

        document.add(new Paragraph("------------------------------------------------")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(12));

        Paragraph subtitulo = new Paragraph("DETALLES DE SU PEDIDO")
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setBold()
                .setUnderline()
                .setMarginBottom(10);
        document.add(subtitulo);

        document.add(new Paragraph("Fecha y Hora del Pedido: " + fechaHora)
                .setFontSize(10)
                .setMarginBottom(5));
        document.add(new Paragraph("Número de Ticket: #" + numeroTicket)
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                .setFontSize(10)
                .setMarginBottom(5));
        document.add(new Paragraph("Forma de Pago: " + metodoPago)
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                .setFontSize(10)
                .setMarginBottom(5));
        document.add(new Paragraph("Dirección de Entrega: " + direccionUsuario)
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                .setFontSize(10)
                .setMarginBottom(10));

        float[] anchurasColumnas = {140, 140, 140};
        Table tabla = new Table(anchurasColumnas);

        tabla.addHeaderCell(new Cell().add(new Paragraph("Articulo")
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                .setFontSize(10)
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Cantidad")
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                .setFontSize(10)
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Precio")
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                .setFontSize(10)
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)));

        for (Articulo articulo : productosSeleccionados) {
            tabla.addCell(new Cell().add(new Paragraph(articulo.getNombre())
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                    .setFontSize(10)));
            tabla.addCell(new Cell().add(new Paragraph(String.valueOf(articulo.getCantidad()))
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER)));
            tabla.addCell(new Cell().add(new Paragraph(String.format("€%.2f", articulo.getPrecio() * articulo.getCantidad()))
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)));
        }

        document.add(tabla);

        document.add(new Paragraph("Subtotal: " + textoSubtotal)
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                .setFontSize(10)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMarginTop(10));
        document.add(new Paragraph("IVA (21%): " + textoIVA)
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                .setFontSize(10)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMarginTop(5));
        document.add(new Paragraph("Total Pedido: " + textoTotal)
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                .setFontSize(12)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMarginTop(5));

        Paragraph piePagina = new Paragraph("Gracias por comprar con FoodOnTheGo!")
                .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setBold()
                .setMarginTop(20);
        document.add(piePagina);
    }

    /**
     * Muestra el diálogo de progreso.
     *
     * @param mensaje Mensaje a mostrar.
     */
    private void mostrarDialogoProgreso(String mensaje) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);

        View vistaDialogo = getLayoutInflater().inflate(R.layout.dialog_progress, null);
        TextView textViewMensaje = vistaDialogo.findViewById(R.id.textViewMessage);
        textViewMensaje.setText(mensaje);

        builder.setView(vistaDialogo);
        dialogoProgreso = builder.create();
        dialogoProgreso.show();
    }

    /**
     * Oculta el diálogo de progreso.
     */
    private void ocultarDialogoProgreso() {
        if (dialogoProgreso != null && dialogoProgreso.isShowing()) {
            dialogoProgreso.dismiss();
        }
    }

    /**
     * Abre el PDF generado para visualizarlo.
     *
     * @param pdfFile Archivo PDF.
     */
    private void verPDF(File pdfFile) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri pdfUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", pdfFile);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        Intent chooser = Intent.createChooser(intent, "Abrir con");

        try {
            startActivity(chooser);
        } catch (Exception e) {
            Toast.makeText(this, "No hay aplicaciones disponibles para abrir PDF.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Se registran los datos del pedido en la BBDD.
     */
    private void registrarPedido() {
        Pedido pedido = new Pedido();

        // Inicializar la cantidad total de productos
        cantidad = 0;
        StringBuilder descripcionBuilder = new StringBuilder();

        for (Articulo articulo : productosSeleccionados) {
            cantidad += articulo.getCantidad();

            // Solo agrego el nombre del producto a la descripción
            descripcionBuilder.append(articulo.getNombre()).append(", ");
        }

        // Elimino la última coma y espacio si hay productos
        if (descripcionBuilder.length() > 0) {
            descripcionBuilder.setLength(descripcionBuilder.length() - 2);
        }

        // Asignar los valores calculados
        descripcion = descripcionBuilder.toString();
        pedido.setCantidad(cantidad);
        pedido.setDescripcion(descripcion);

        // Resto de los datos del pedido
        pedido.setUsuarioEmail(emailUsuario);
        pedido.setDireccionEntrega(direccionUsuario);
        pedido.setTotal(total);
        pedido.setFormaPago(metodoPago);
        pedido.setFecha(LocalDate.now());
        pedido.setPuntos((int) total);

        // Establecer el descuento aplicado y el código de descuento si corresponde
        if (descuentoAplicado) {
            pedido.setDescuentoAplicado(descuento);
            pedido.setCodigoDescuento(codigoDescuento);
        } else {
            pedido.setDescuentoAplicado(0);
            pedido.setCodigoDescuento("");
        }

        // Guardar el pedido en la base de datos
        executorService.execute(() -> {
            db.pedidoDao().insertPedido(pedido);

            // Guardar la dirección
            Direccion direccion = new Direccion();
            direccion.setUsuarioEmail(emailUsuario);
            direccion.setDireccion(direccionUsuario);
            db.direccionDao().insert(direccion);

            // Actualizar el estado del usuario si se ha aplicado un descuento
            if (descuentoAplicado) {
                Usuario usuario = db.userDao().ObtenerUsuarioPorEmail(emailUsuario);
                if (usuario != null && usuario.isPrimerInicio()) {
                    usuario.setPrimerInicio(false);
                    db.userDao().update(usuario);
                }
            }
        });
    }
    /**
     * Limpia el carrito después de completar el pedido.
     */
    private void limpiarCarrito() {
        Carritos.getInstance().vaciarCarrito();
        adaptadorCarrito.notifyDataSetChanged();
        textoTotal.setText(String.format("Total: %.2f€", 0.0));
    }

    /**
     * Actualiza el total del pedido.
     */
    private void actualizarTotal() {
        total = 0.0;
        for (Articulo articulo : productosSeleccionados) {
            total += articulo.getPrecio() * articulo.getCantidad();
        }
        textoTotal.setText(String.format("Total: %.2f€", total));
    }

    /**
     * Maneja la eliminación de un articulo del carrito.
     *
     * @param articulo Articulo a eliminar.
     */
    @Override
    public void onProductoEliminado(Articulo articulo) {
        if (descuentoAplicado &&
                (articulo.getNombre().equalsIgnoreCase("Pizza Margherita") || articulo.getNombre().equalsIgnoreCase("Ensalada César"))) {
            total += descuento;
            descuento = 0.0;
            descuentoAplicado = false;
            Toast.makeText(this, "Articulo con descuento eliminado. El descuento ha sido revertido.", Toast.LENGTH_SHORT).show();
        }
        Carritos.getInstance().removeProducto(articulo);
        actualizarTotal();
        adaptadorCarrito.notifyDataSetChanged();
    }
    /**
     * Muestra el diálogo de valoración después de completar el pedido.
     */
    private void mostrarDialogoValoracion() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("¡Gracias por tu pedido!");
        builder.setMessage("Tu satisfacción es nuestra prioridad. ¿Podrías tomarte un momento para valorar nuestra aplicación? Tu opinión nos ayuda a mejorar y a brindarte una experiencia aún mejor.");

        View vistaDialogo = getLayoutInflater().inflate(R.layout.dialog_rating, null);
        RatingBar ratingBar = vistaDialogo.findViewById(R.id.ratingBar);

        builder.setView(vistaDialogo);

        builder.setPositiveButton("Enviar", (dialog, which) -> {
            float valoracion = ratingBar.getRating();
            Toast.makeText(this, "¡Gracias por tu valoración!", Toast.LENGTH_SHORT).show();
            finish();
        });

        builder.setNegativeButton("Más tarde", (dialog, which) -> {
            finish();
        });

        AlertDialog dialogo = builder.create();
        dialogo.show();
    }

    /**
     * Actualiza la lista de productos y el total al reanudar la actividad.
     */
    @Override
    protected void onResume() {
        super.onResume();
        productosSeleccionados = Carritos.getInstance().getProductos();
        adaptadorCarrito.actualizarProductos(productosSeleccionados);
        actualizarTotal();
    }
}
