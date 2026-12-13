package com.app.FoodOnTheGo.Carrito;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.app.FoodOnTheGo.BBDD.Pedido;
import com.app.FoodOnTheGo.R;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Adaptador para la lista de pedidos.
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class PedidosAdapter extends RecyclerView.Adapter<PedidosAdapter.PedidoViewHolder> {

    private List<Pedido> pedidos; // Lista de pedidos

    /**
     * Constructor del adaptador.
     * @param pedidos
     */
    public PedidosAdapter(List<Pedido> pedidos) {
        this.pedidos = pedidos;
    }

    /**
     * Crea el ViewHolder.
     * @param parent El ViewGroup padre.
     * @param viewType La vista del elemento.
     *
     * @return El ViewHolder creado.
     */
    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.elemento_pedido, parent, false);
        return new PedidoViewHolder(view);
    }
    /**
     * Vincula los datos al ViewHolder.
     * @param holder El ViewHolder a vincular.
     * @param position La posición del elemento en la lista.
     */
    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido pedido = pedidos.get(position);
        holder.textViewUsuarioEmail.setText("Email: " + pedido.getUsuarioEmail());
        holder.textViewTotal.setText(String.format("Total Pedido: %.2f€", pedido.getTotal()));
        holder.textViewCantidad.setText("Cantidad: " + pedido.getCantidad());
        holder.textViewDescripcion.setText("Descripción: " + pedido.getDescripcion());
        holder.textViewFormaPago.setText("Forma de Pago: " + pedido.getFormaPago());
        holder.textViewFecha.setText("Fecha: " + pedido.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        holder.textViewPuntos.setText("Puntos: " + pedido.getPuntos());
    }
    /**
     * Devuelve el número de elementos en la lista.
     * @return El número de elementos en la lista.
     */
    @Override
    public int getItemCount() {
        return pedidos.size();
    }
    /**
     * ViewHolder para los elementos del pedido.
     */
    public static class PedidoViewHolder extends RecyclerView.ViewHolder {
        TextView textViewUsuarioEmail;
        TextView textViewTotal;
        TextView textViewFormaPago;
        TextView textViewCantidad;
        TextView textViewDescripcion;
        TextView textViewFecha;
        TextView textViewPuntos;
        /**
         * Constructor del ViewHolder.
         * @param itemView La vista del elemento.
         */
        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewUsuarioEmail = itemView.findViewById(R.id.text_view_Usuario_email);
            textViewTotal = itemView.findViewById(R.id.text_view_total);
            textViewCantidad = itemView.findViewById(R.id.text_view_cantidad);
            textViewDescripcion = itemView.findViewById(R.id.text_view_descripcion);
            textViewFormaPago = itemView.findViewById(R.id.text_view_forma_pago);
            textViewFecha = itemView.findViewById(R.id.text_view_fecha);
            textViewPuntos = itemView.findViewById(R.id.text_view_puntos);
        }
    }
}
