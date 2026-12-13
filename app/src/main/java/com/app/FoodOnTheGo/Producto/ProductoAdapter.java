package com.app.FoodOnTheGo.Producto;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.ProductoDao;
import com.app.FoodOnTheGo.R;
import java.util.List;

/**
 * Adaptador para el RecyclerView de articulos.
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private Context context;
    private List<Articulo> articulos;
    private ProductoClickListener productoClickListener;
    private String emailUsuario;
    private boolean esFichaPrincipal;
    private AppDatabase db; // Instancia de la base de datos
    /**
     * Interfaz para el click en un producto.
     */
    public interface ProductoClickListener {
        void onProductoClick(Articulo articulo, ImageView imageView);
    }
    /**
     * Constructor del adaptador.
     * @param context
     * @param articulos
     * @param productoClickListener
     */
    public ProductoAdapter(Context context, List<Articulo> articulos, ProductoClickListener productoClickListener, String emailUsuario, boolean esFichaPrincipal, AppDatabase db) {
        this.context = context;
        this.articulos = articulos;
        this.productoClickListener = productoClickListener;
        this.emailUsuario = emailUsuario;
        this.esFichaPrincipal = esFichaPrincipal;
        this.db = db;  // Instancia de la base de datos
    }
    /**
     * Crea un nuevo ViewHolder.
     * @param parent
     * @param viewType
     * @return
     */
    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.elemento_producto, parent, false);
        return new ProductoViewHolder(view);
    }
    /**
     * Vincula los datos del producto con el ViewHolder.
     * @param holder
     * @param position
     */
    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Articulo articulo = articulos.get(position);

        // Comprobar si el artículo tiene una URI de imagen
        if (articulo.getImagenUri() != null && !articulo.getImagenUri().isEmpty()) {
            holder.imageViewProducto.setImageURI(Uri.parse(articulo.getImagenUri()));
        } else {
            // Si no hay URI, cargar la imagen desde recursos locales
            holder.imageViewProducto.setImageResource(articulo.getImagen());
        }

        holder.textViewNombreProducto.setText(articulo.getNombre());
        holder.textViewDescripcionProducto.setText(articulo.getDescripcion());
        holder.textViewPrecioProducto.setText(String.format("%.2f€", articulo.getPrecio()));

        // Gestión del carrito al hacer clic en el producto
        holder.itemView.setOnClickListener(v -> {
            articulo.setEnCarrito(!articulo.isEnCarrito()); // Alternar el estado
            new Thread(() -> {
                ProductoDao productoDao = db.productoDao();
                productoDao.actualizarEstadoCarrito(articulo.getIdOferta(), articulo.isEnCarrito());
            }).start();

            Toast.makeText(context, articulo.getNombre() + (articulo.isEnCarrito() ? " añadido al carrito" : " eliminado del carrito"), Toast.LENGTH_SHORT).show();
            productoClickListener.onProductoClick(articulo, holder.imageViewProducto);
        });

        // Gestión de favoritos
        if (esFichaPrincipal) {
            holder.imageViewFavorito.setVisibility(View.VISIBLE);
            holder.imageViewFavorito.setImageResource(
                    articulo.isFavorito() ? R.drawable.favorito : R.drawable.nofavorito);

            holder.imageViewFavorito.setOnClickListener(v -> {
                // Alternar el estado de favorito
                articulo.setFavorito(!articulo.isFavorito());

                // Actualizar el icono inmediatamente en la UI
                holder.imageViewFavorito.setImageResource(
                        articulo.isFavorito() ? R.drawable.favorito : R.drawable.nofavorito);

                // Actualizar 'esFavorito' en la base de datos en un hilo de fondo
                new Thread(() -> {
                    ProductoDao productoDao = db.productoDao();
                    productoDao.actualizarFavorito(articulo.getIdOferta(), articulo.isFavorito());
                }).start();
            });
        } else {
            holder.imageViewFavorito.setVisibility(View.GONE);
        }
    }

    /**
         * Devuelve la cantidad de elementos en la lista de articulos.
         * @return
         */
    @Override
    public int getItemCount() {
        return articulos.size();
    }
    /**
     * Clase interna para el ViewHolder del RecyclerView.
     */
    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewProducto;
        TextView textViewNombreProducto;
        TextView textViewDescripcionProducto;
        TextView textViewPrecioProducto;
        ImageView imageViewFavorito;
        /**
         * Constructor del ViewHolder.
         * @param itemView
         */
        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewProducto = itemView.findViewById(R.id.imageViewProducto);
            textViewNombreProducto = itemView.findViewById(R.id.textViewNombreProducto);
            textViewDescripcionProducto = itemView.findViewById(R.id.textViewDescripcionProducto);
            textViewPrecioProducto = itemView.findViewById(R.id.textViewPrecioProducto);
            imageViewFavorito = itemView.findViewById(R.id.imageViewFavorito);
        }
    }
}
