package com.app.FoodOnTheGo.Carrito;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.Pedido;
import com.app.FoodOnTheGo.R;
import java.util.List;

/**
 * Actividad que muestra los pedidos del usuario.
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class PedidosActivity extends AppCompatActivity {

    private RecyclerView recyclerViewPedidos;
    private PedidosAdapter pedidosAdapter;
    private TextView textViewPuntosTotales;
    private AppDatabase db;
    private String UsuarioEmail;

    /**
     * Crea la actividad y configura la interfaz de usuario.
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedidos);

        db = AppDatabase.getInstance(this); // Inicializa la base de datos
        UsuarioEmail = getIntent().getStringExtra("UsuarioEmail"); // Obtiene el email del usuario de la actividad anterior

        textViewPuntosTotales = findViewById(R.id.text_view_puntos_totales);
        recyclerViewPedidos = findViewById(R.id.recycler_view_pedidos);
        recyclerViewPedidos.setLayoutManager(new LinearLayoutManager(this));

        new Thread(() -> {
            List<Pedido> pedidos = db.pedidoDao().ObtenerPedidosPorEmail(UsuarioEmail); // Obtiene los pedidos del usuario
            int puntosTotales = 0;

            for (Pedido pedido : pedidos) {
                puntosTotales += pedido.getPuntos();
            }

            int finalPuntosTotales = puntosTotales;
            runOnUiThread(() -> {
                textViewPuntosTotales.setText("Puntos Totales: " + finalPuntosTotales);
                pedidosAdapter = new PedidosAdapter(pedidos);
                recyclerViewPedidos.setAdapter(pedidosAdapter);
            });
        }).start();
    }
}
