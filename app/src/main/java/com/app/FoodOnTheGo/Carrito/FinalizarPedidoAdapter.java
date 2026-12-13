package com.app.FoodOnTheGo.Carrito;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.FoodOnTheGo.Producto.Articulo;
import com.app.FoodOnTheGo.R;
import java.util.List;

/**
 * Adaptador para el carrito de compras.
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class FinalizarPedidoAdapter extends RecyclerView.Adapter<FinalizarPedidoAdapter.ViewHolder> {

    private List<Articulo> articulos;
    private CarritoListener carritoListener;
    /**
     * Listener para el carrito.
     */
    public interface CarritoListener {
        void onProductoEliminado(Articulo articulo);
    }
    /**
     * Constructor del adaptador.
     * @param articulos
     * @param carritoListener
     */
    public FinalizarPedidoAdapter(List<Articulo> articulos, CarritoListener carritoListener) {
        this.articulos = articulos;
        this.carritoListener = carritoListener;
    }
    /**
     * Crea el ViewHolder.
     * @param parent
     * @param viewType
     * @return
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.elemento_producto_final, parent, false);
        return new ViewHolder(view);
    }
    /**
     * Vincula los datos al ViewHolder.
     * @param holder
     * @param position
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Articulo articulo = articulos.get(position);
        holder.imageViewProducto.setImageResource(articulo.getImagen());
        holder.textViewNombreProducto.setText(articulo.getNombre());
        holder.textViewDescripcionProducto.setText(articulo.getDescripcion());
        holder.textViewPrecioProducto.setText(String.format("%.2f€", articulo.getPrecio()));
        holder.textViewCantidadProducto.setText("Cantidad: " + articulo.getCantidad());

        if (carritoListener != null) {
            holder.buttonEliminar.setVisibility(View.VISIBLE);
            holder.buttonEliminar.setOnClickListener(v -> {
                carritoListener.onProductoEliminado(articulo);
                notifyItemChanged(position);
            });
        } else {
            holder.buttonEliminar.setVisibility(View.GONE);
        }
    }
    /**
     * Devuelve el número de elementos en la lista.
     * @return
     */
    @Override
    public int getItemCount() {
        return articulos.size();
    }
    /**
     * Actualiza la lista de articulos.
     * @param nuevosArticulos
     */
    public void actualizarProductos(List<Articulo> nuevosArticulos) {
        this.articulos = nuevosArticulos;
        notifyDataSetChanged();
    }
    /**
     * ViewHolder para los elementos del carrito.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewProducto;
        TextView textViewNombreProducto;
        TextView textViewDescripcionProducto;
        TextView textViewPrecioProducto;
        TextView textViewCantidadProducto;
        Button buttonEliminar;
        /**
         * Constructor del ViewHolder.
         * @param itemView
         */
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewProducto = itemView.findViewById(R.id.imageViewProducto);
            textViewNombreProducto = itemView.findViewById(R.id.textViewNombreProducto);
            textViewDescripcionProducto = itemView.findViewById(R.id.textViewDescripcionProducto);
            textViewPrecioProducto = itemView.findViewById(R.id.textViewPrecioProducto);
            textViewCantidadProducto = itemView.findViewById(R.id.textViewCantidadProducto);
            buttonEliminar = itemView.findViewById(R.id.buttonEliminar);
        }
    }
}
