package com.app.FoodOnTheGo.Actividades;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.Pedido;
import com.app.FoodOnTheGo.BBDD.ProductoDao;
import com.app.FoodOnTheGo.BBDD.Productos;
import com.app.FoodOnTheGo.BBDD.Usuario;
import com.app.FoodOnTheGo.Carrito.Carritos;
import com.app.FoodOnTheGo.Carrito.FinalizarPedidoActivity;
import com.app.FoodOnTheGo.Carrito.PedidosActivity;
import com.app.FoodOnTheGo.Producto.Articulo;
import com.app.FoodOnTheGo.Producto.OfertasActivity;
import com.app.FoodOnTheGo.Producto.ProductoAdapter;
import com.app.FoodOnTheGo.R;
import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Actividad principal de la aplicación FoodOnTheGo.
 * Gestiona la interfaz de usuario, el menú lateral y las acciones principales
 * para usuarios de diferentes roles (cliente, administrador, empleado).
 * Implementa la interacción con los productos y el carrito de compras.
 *
 * @author Jose Luis Cabañas Cabañas
 * @version 1.1
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class MainActivity extends AppCompatActivity implements ProductoAdapter.ProductoClickListener {

    // Constantes
    private static final int REQUEST_CODE_PERFIL = 1;

    // Componentes de UI
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private RecyclerView recyclerView;
    private ActionBarDrawerToggle toggle;
    private FrameLayout contenedorAnimacion;
    private TextView insigniaCarrito;

    // Información del usuario
    private String nombreUsuario;
    private String emailUsuario;
    private String rolUsuario;

    // Variables lógicas
    private Map<Integer, Runnable> accionesMenu;
    private int cantidadItemsCarrito = 0;
    private List<Articulo> productosSeleccionados = new ArrayList<>();
    private final DateTimeFormatter formateadorFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Base de datos
    private AppDatabase db;

    // Métodos del ciclo de vida de la actividad
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializaciones
        inicializarBaseDeDatos();
        inicializarDatosUsuario();
        inicializarComponentesUI();
        configurarToolbar();
        configurarNavigationDrawer();
        configurarRecyclerView();
        configurarAccionesMenu();
        configurarNavigationView();
        configurarIconosMenu();
        configurarInsigniasMenu(navigationView.getMenu());
        verificarNuevoUsuario();
    }

    @Override
    protected void onResume() {
        super.onResume();
        productosSeleccionados = Carritos.getInstance().getProductos();
        cantidadItemsCarrito = productosSeleccionados.size();
        actualizarCantidadCarrito();
    }

    @Override
    protected void onPause() {
        super.onPause();
        guardarFechaUltimaConexion();
    }

    // Métodos de inicialización
    private void inicializarBaseDeDatos() {
        db = AppDatabase.getInstance(this);
    }

    private void inicializarDatosUsuario() {
        // Obtener datos del intent
        rolUsuario = getIntent().getStringExtra("UsuarioRol");
        nombreUsuario = getIntent().getStringExtra("UsuarioName");
        emailUsuario = getIntent().getStringExtra("UsuarioEmail");
    }

    private void inicializarComponentesUI() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        recyclerView = findViewById(R.id.recycler_view);
        contenedorAnimacion = findViewById(R.id.animation_container);

        // Deshabilitar tinte de íconos en NavigationView
        navigationView.setItemIconTintList(null);
    }

    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void configurarNavigationDrawer() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    private void configurarRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Cargar productos en segundo plano
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            List<Articulo> articulos = obtenerProductos();

            runOnUiThread(() -> {
                ProductoAdapter adapter = new ProductoAdapter(this, articulos, this, emailUsuario, true, db);
                recyclerView.setAdapter(adapter);
            });
        });
    }

    private void configurarAccionesMenu() {
        accionesMenu = new HashMap<>();

        // Acciones comunes
        accionesMenu.put(R.id.nav_home, this::accionInicio);
        accionesMenu.put(R.id.nav_help, this::accionAyuda);
        accionesMenu.put(R.id.nav_logout, this::accionCerrarSesion);
        accionesMenu.put(R.id.nav_terms_conditions, () -> mostrarDialogo("Términos y Condiciones", getString(R.string.terms_conditions_text)));
        accionesMenu.put(R.id.nav_privacy_policy, () -> mostrarDialogo("Política de Privacidad", getString(R.string.privacy_policy_text)));
        accionesMenu.put(R.id.nav_legal_notice, () -> mostrarDialogo("Aviso Legal", getString(R.string.legal_notice_text)));
        accionesMenu.put(R.id.guia_uso, () -> mostrarDialogo("Guía de Uso", getString(R.string.guia_uso_text)));
        accionesMenu.put(R.id.nav_empresa, this::accionEmpresa);
        accionesMenu.put(R.id.nav_orders, this::accionPedidos);
        accionesMenu.put(R.id.nav_profile, this::accionPerfil);
        accionesMenu.put(R.id.nav_offers, this::accionOfertas);

        // Acciones específicas por rol
        if ("admin".equals(rolUsuario)) {
            accionesMenu.put(R.id.nav_ver_usuarios, this::accionVerUsuarios);
            accionesMenu.put(R.id.nav_ver_pedidos, this::accionVerPedidos);
            accionesMenu.put(R.id.nav_ver_ventas, this::accionVerVentas);
            accionesMenu.put(R.id.nav_gestionar_ofertas, this::accionGestionarOfertas);
            accionesMenu.put(R.id.nav_gestionar_empleados, this::accionGestionarEmpleados);
        }

        if ("empleado".equals(rolUsuario)) {
            accionesMenu.put(R.id.nav_ver_pedidos2, this::accionVerPedidos);
            accionesMenu.put(R.id.nav_gestionar_ofertas2, this::accionGestionarOfertas); // Permitir gestionar ofertas
        }

    }

    private void configurarNavigationView() {
        navigationView.setNavigationItemSelectedListener(item -> {
            Runnable accion = accionesMenu.get(item.getItemId());
            if (accion != null) {
                accion.run();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        actualizarHeaderNavigationView();
         // Ocultar secciones según el rol del usuario
        Menu navMenu = navigationView.getMenu();

        if ("admin".equals(rolUsuario)) {
            // Admin puede ver todas las secciones
            navMenu.findItem(R.id.nav_admin_section).setVisible(true);
            navMenu.findItem(R.id.nav_empleado_section).setVisible(true);
        } else if ("empleado".equals(rolUsuario)) {
            // Empleado solo puede ver su sección
            navMenu.findItem(R.id.nav_empleado_section).setVisible(true);
            navMenu.findItem(R.id.nav_admin_section).setVisible(false);
            navMenu.findItem(R.id.nav_gestionar_ofertas2).setVisible(true);
        } else {
            // Otros roles (ej. usuario) no ven ninguna sección administrativa
            navMenu.findItem(R.id.nav_admin_section).setVisible(false);
            navMenu.findItem(R.id.nav_empleado_section).setVisible(false);
        }

    }

    private void configurarIconosMenu() {
        Menu menu = navigationView.getMenu();
        setMenuItemIcon(menu.findItem(R.id.nav_home), R.drawable.inicio);
        setMenuItemIcon(menu.findItem(R.id.nav_offers), R.drawable.ofertas);
        setMenuItemIcon(menu.findItem(R.id.nav_orders), R.drawable.pedidos);
        setMenuItemIcon(menu.findItem(R.id.nav_profile), R.drawable.usuario);
        setMenuItemIcon(menu.findItem(R.id.nav_empresa), R.drawable.empresa);
        setMenuItemIcon(menu.findItem(R.id.nav_help), R.drawable.ayuda);
        setMenuItemIcon(menu.findItem(R.id.nav_logout), R.drawable.logout);
        setMenuItemIcon(menu.findItem(R.id.nav_terms_conditions), R.drawable.terminos);
        setMenuItemIcon(menu.findItem(R.id.nav_privacy_policy), R.drawable.privacidad);
        setMenuItemIcon(menu.findItem(R.id.guia_uso), R.drawable.guia);
    }

    private void configurarInsigniasMenu(Menu menu) {
        MenuItem itemOfertas = menu.findItem(R.id.nav_offers);
        if (shouldShowBadge(itemOfertas)) {
            setMenuItemBadge(itemOfertas, 3);
        }
    }

    private void actualizarHeaderNavigationView() {
        View headerView = navigationView.getHeaderView(0);
        TextView navHeaderTitle = headerView.findViewById(R.id.nav_header_title);
        TextView navHeaderSubtitle = headerView.findViewById(R.id.nav_header_subtitle);
        ImageView navHeaderImage = headerView.findViewById(R.id.nav_header_image);

        navHeaderTitle.setText(nombreUsuario);
        navHeaderSubtitle.setText(emailUsuario);

        // Establecer la imagen según el rol del usuario
        if ("admin".equals(rolUsuario)) {
            navHeaderImage.setImageResource(R.drawable.admin);
        } else if ("empleado".equals(rolUsuario)) {
            navHeaderImage.setImageResource(R.drawable.empleado);
        } else {
            navHeaderImage.setImageResource(R.drawable.usuario);
        }
    }

    // Métodos de configuración del menú
    private void setMenuItemIcon(MenuItem item, int drawableResId) {
        Drawable icono = ContextCompat.getDrawable(this, drawableResId);
        if (icono != null) {
            icono = DrawableCompat.wrap(icono);
            DrawableCompat.setTintList(icono, null);
            item.setIcon(icono);
        }
    }

    private boolean shouldShowBadge(MenuItem menuItem) {
        // Lógica para determinar si se debe mostrar la insignia
        return false;
    }

    private void setMenuItemBadge(MenuItem menuItem, int badgeCount) {
        FrameLayout rootView = (FrameLayout) LayoutInflater.from(this)
                .inflate(R.layout.menu_item_with_badge, null);
        TextView insignia = rootView.findViewById(R.id.badge);
        insignia.setText(String.valueOf(badgeCount));
        menuItem.setActionView(rootView);
    }

    // Métodos de base de datos
    private List<Articulo> obtenerProductos() {
        List<Articulo> articulos = new ArrayList<>();

        // Verificar si la tabla de productos está vacía
        List<Productos> productosEnBD = db.productoDao().ObtenerTodoslosProductos();
        if (productosEnBD.isEmpty()) {
            // Si está vacía, inicializar productos por defecto
            articulos = inicializarProductosPorDefecto();

            ProductoDao productoDao = db.productoDao();
            for (Articulo articulo : articulos) {
                Productos producto = new Productos(
                        articulo.getNombre(),
                        articulo.getPrecio(),
                        articulo.getDescripcion(),
                        getResources().getResourceEntryName(articulo.getImagen()),
                        articulo.getCantidad()
                );
                productoDao.insertarProducto(producto);
            }

            // Obtener los productos nuevamente de la base de datos
            productosEnBD = db.productoDao().ObtenerTodoslosProductos();
        }

        // Convertir objetos Productos a Articulo
        for (Productos producto : productosEnBD) {
            Articulo articulo = new Articulo(
                    producto.getIdProducto(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    producto.getDescripcion(),
                    getResources().getIdentifier(producto.getImagen(), "drawable", getPackageName())
            );
            articulos.add(articulo);
        }

        return articulos;
    }

    private List<Articulo> inicializarProductosPorDefecto() {
        List<Articulo> articulos = new ArrayList<>();
        articulos.add(new Articulo(1, "Arroz con Pollo", 8.50, "Arroz cocido con pollo, pimientos, guisantes y una mezcla de especias.", R.drawable.arroz_con_pollo));
        articulos.add(new Articulo(2, "Sopa de Tomate", 4.50, "Sopa cremosa de tomate hecha con tomates frescos, ajo y albahaca.", R.drawable.sopa_tomate));
        // Agregar más artículos según sea necesario
        return articulos;
    }

    // Métodos de acción para los elementos del menú
    private void accionInicio() {
        Toast.makeText(this, "Inicio seleccionado", Toast.LENGTH_SHORT).show();
    }

    private void accionAyuda() {
        Intent intent = new Intent(this, AyudaActivity.class);
        startActivity(intent);
    }

    private void accionCerrarSesion() {
        Toast.makeText(this, "Cerrando sesión...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void accionEmpresa() {
        Intent intent = new Intent(this, Empresa.class);
        startActivity(intent);
    }

    private void accionPedidos() {
        Intent intent = new Intent(this, PedidosActivity.class);
        intent.putExtra("UsuarioEmail", emailUsuario);
        startActivity(intent);
    }

    private void accionPerfil() {
        Intent intent = new Intent(this, PerfilActivity.class);
        intent.putExtra("UsuarioEmail", emailUsuario);
        startActivityForResult(intent, REQUEST_CODE_PERFIL);
    }

    private void accionOfertas() {
        Intent intent = new Intent(this, OfertasActivity.class);
        intent.putExtra("UsuarioRol", rolUsuario);
        startActivity(intent);
    }

    // Acciones específicas para administrador
    private void accionVerUsuarios() {
        if (!"admin".equals(rolUsuario)) {
            Toast.makeText(this, "Acceso denegado", Toast.LENGTH_SHORT).show();
            return;
        }

        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            List<Usuario> listaUsuarios = db.userDao().ObtenerTodosLosClientes();
            runOnUiThread(() -> mostrarListaUsuarios(listaUsuarios));
        });
    }

    private void mostrarListaUsuarios(List<Usuario> listaUsuarios) {
        if (listaUsuarios == null || listaUsuarios.isEmpty()) {
            mostrarDialogo("Lista de Usuarios Registrados", "No hay usuarios registrados.");
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // Inflar el layout personalizado
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_lista_usuarios, null);

        TextView textoInstruccion = dialogView.findViewById(R.id.texto_instruccion);
        ListView listViewUsuarios = dialogView.findViewById(R.id.lista_usuarios);

        // Crear lista de información de usuarios
        List<String> usuariosInfo = new ArrayList<>();
        for (Usuario usuario : listaUsuarios) {
            String info = "Nombre: " + usuario.getNombre() + "\n"
                    + "Email: " + usuario.getEmail() + "\n"
                    + "Teléfono: " + usuario.getTelefono();
            usuariosInfo.add(info);
        }

        // Configurar adaptador
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, usuariosInfo);
        listViewUsuarios.setAdapter(adapter);

        // Manejar clic en elementos de la lista
        listViewUsuarios.setOnItemClickListener((parent, view, position, id) -> {
            Usuario usuarioSeleccionado = listaUsuarios.get(position);
            mostrarOpcionesUsuario(usuarioSeleccionado);
        });

        // Configurar diálogo
        builder.setView(dialogView);
        builder.setTitle("Lista de Usuarios Registrados");
        builder.setPositiveButton("Cerrar", null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void mostrarOpcionesUsuario(Usuario usuario) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_opciones_usuario, null);

        TextView tvEditar = dialogView.findViewById(R.id.tvEditar);
        TextView tvEliminar = dialogView.findViewById(R.id.tvEliminar);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        tvEditar.setOnClickListener(v -> {
            mostrarDialogoEditarUsuario(usuario);
            dialog.dismiss();
        });

        tvEliminar.setOnClickListener(v -> {
            mostrarDialogoEliminarUsuario(usuario);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void mostrarDialogoEditarUsuario(Usuario usuario) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_editar_usuario, null);

        EditText etNombre = dialogView.findViewById(R.id.etNombre);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etTelefono = dialogView.findViewById(R.id.etTelefono);

        // Prellenar campos
        etNombre.setText(usuario.getNombre());
        etEmail.setText(usuario.getEmail());
        etTelefono.setText(usuario.getTelefono());

        builder.setView(dialogView)
                .setTitle("Editar Usuario")
                .setPositiveButton("Guardar", (dialog, which) -> {
                    // Actualizar datos del usuario
                    usuario.setNombre(etNombre.getText().toString());
                    usuario.setEmail(etEmail.getText().toString());
                    usuario.setTelefono(etTelefono.getText().toString());

                    // Validar datos antes de actualizar
                    if (usuario.getNombre().isEmpty() || usuario.getEmail().isEmpty()) {
                        Toast.makeText(this, "Nombre y Email son obligatorios.", Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        actualizarUsuarioEnBD(usuario);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarUsuarioEnBD(Usuario usuario) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            db.userDao().update(usuario);
            List<Usuario> listaUsuariosActualizada = db.userDao().ObtenerTodosLosClientes();
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Usuario actualizado: " + usuario.getNombre(), Toast.LENGTH_SHORT).show();
                mostrarListaUsuarios(listaUsuariosActualizada);
            });
        });
    }

    private void mostrarDialogoEliminarUsuario(Usuario usuario) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Usuario")
                .setMessage("¿Está seguro de que desea eliminar a " + usuario.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarUsuarioEnBD(usuario))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarUsuarioEnBD(Usuario usuario) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            db.userDao().eliminarUsuarioPorEmail(usuario.getEmail());
            List<Usuario> listaUsuariosActualizada = db.userDao().ObtenerTodosLosClientes();
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Usuario eliminado: " + usuario.getNombre(), Toast.LENGTH_SHORT).show();
                mostrarListaUsuarios(listaUsuariosActualizada);
            });
        });
    }

    private void accionVerPedidos() {
        if (!"admin".equals(rolUsuario) && !"empleado".equals(rolUsuario)) {
            Toast.makeText(this, "Acceso denegado", Toast.LENGTH_SHORT).show();
            return;
        }

        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            List<Pedido> listaPedidos = db.pedidoDao().ObtenerTodosLosPedidos();
            runOnUiThread(() -> {
                if (listaPedidos != null && !listaPedidos.isEmpty()) {
                    mostrarListaPedidos(listaPedidos);
                } else {
                    Toast.makeText(this, "No hay pedidos registrados", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void mostrarListaPedidos(List<Pedido> listaPedidos) {
        List<String> pedidosInfo = new ArrayList<>();
        for (Pedido pedido : listaPedidos) {
            String fechaFormateada = pedido.getFecha().format(formateadorFecha);
            String info = "Número de Pedido: " + pedido.getId() + "\n"
                    + "Usuario: " + pedido.getUsuarioEmail() + "\n"
                    + "Forma de Pago: " + pedido.getFormaPago() + "\n"
                    + "Descripción: " + pedido.getDescripcion() + "\n"
                    + "Cantidad: " + pedido.getCantidad() + "\n"
                    + "Total: " + String.format("%.2f€", pedido.getTotal()) + "\n"
                    + "Fecha: " + fechaFormateada;
            pedidosInfo.add(info);
        }

        String[] pedidosArray = pedidosInfo.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("Lista de Pedidos Realizados")
                .setItems(pedidosArray, null)
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void accionVerVentas() {
        if (!"admin".equals(rolUsuario)) {
            Toast.makeText(this, "Acceso denegado", Toast.LENGTH_SHORT).show();
            return;
        }

        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            List<Pedido> listaPedidos = db.pedidoDao().ObtenerTodosLosPedidos();
            double totalVentas = 0.0;
            for (Pedido pedido : listaPedidos) {
                totalVentas += pedido.getTotal();
            }
            double ventasFinales = totalVentas;
            runOnUiThread(() -> mostrarTotalVentas(ventasFinales));
        });
    }

    private void mostrarTotalVentas(double totalVentas) {
        new AlertDialog.Builder(this)
                .setTitle("Ventas Totales")
                .setMessage("El total de los pedidos realizados es: " + String.format("%.2f€", totalVentas))
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void accionGestionarOfertas() {
        Intent intent = new Intent(this, OfertasActivity.class);
        intent.putExtra("UsuarioRol", rolUsuario);
        startActivity(intent);
    }

    // Métodos para gestionar empleados (solo administrador)
    private void accionGestionarEmpleados() {
        if (!"admin".equals(rolUsuario)) {
            Toast.makeText(this, "Acceso denegado", Toast.LENGTH_SHORT).show();
            return;
        }

        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            List<Usuario> listaEmpleados = db.userDao().ObtenerTodosLosEmpleados();
            runOnUiThread(() -> mostrarListaEmpleados(listaEmpleados));
        });
    }

    private void mostrarListaEmpleados(List<Usuario> listaEmpleados) {
        if (listaEmpleados == null || listaEmpleados.isEmpty()) {
            mostrarDialogo("Lista de Empleados", "No hay empleados registrados.");
            return;
        }

        // Inflar el diseño personalizado
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_lista_usuarios, null);

        // Referencias a los elementos del diseño
        TextView textoInstruccion = dialogView.findViewById(R.id.texto_instruccion);
        ListView listViewEmpleados = dialogView.findViewById(R.id.lista_usuarios);

        // Actualizar el texto de la instrucción
        textoInstruccion.setText("Seleccione un empleado para editar o eliminar.");

        // Crear lista de información de empleados
        List<String> empleadosInfo = new ArrayList<>();
        for (Usuario empleado : listaEmpleados) {
            String info = "Nombre: " + empleado.getNombre() + "\n"
                    + "Email: " + empleado.getEmail() + "\n"
                    + "Teléfono: " + empleado.getTelefono();
            empleadosInfo.add(info);
        }

        // Configurar adaptador
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, empleadosInfo);
        listViewEmpleados.setAdapter(adapter);

        // Manejar clic en elementos de la lista
        listViewEmpleados.setOnItemClickListener((parent, view, position, id) -> {
            Usuario empleadoSeleccionado = listaEmpleados.get(position);
            mostrarOpcionesEmpleado(empleadoSeleccionado);
        });

        // Construir y mostrar el diálogo
        new AlertDialog.Builder(this)
                .setTitle("Lista de Empleados")
                .setView(dialogView)
                .setPositiveButton("Cerrar", null)
                .setNeutralButton("Añadir Empleado", (dialog, which) -> mostrarDialogoCrearEmpleado())
                .show();
    }

    private void mostrarOpcionesEmpleado(Usuario empleado) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_opciones_usuario, null);

        TextView tvEditar = dialogView.findViewById(R.id.tvEditar);
        TextView tvEliminar = dialogView.findViewById(R.id.tvEliminar);

        AlertDialog dialog = builder.setView(dialogView).create();

        tvEditar.setOnClickListener(v -> {
            mostrarDialogoEditarEmpleado(empleado);
            dialog.dismiss();
        });

        tvEliminar.setOnClickListener(v -> {
            mostrarDialogoEliminarEmpleado(empleado);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void mostrarDialogoEditarEmpleado(Usuario empleado) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_editar_usuario, null);

        EditText etNombre = dialogView.findViewById(R.id.etNombre);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etTelefono = dialogView.findViewById(R.id.etTelefono);

        // Prellenar los campos con la información actual
        etNombre.setText(empleado.getNombre());
        etEmail.setText(empleado.getEmail());
        etTelefono.setText(empleado.getTelefono());

        builder.setView(dialogView)
                .setTitle("Editar Empleado")
                .setPositiveButton("Guardar", (dialog, which) -> {
                    // Actualizar los datos del empleado
                    empleado.setNombre(etNombre.getText().toString());
                    empleado.setEmail(etEmail.getText().toString());
                    empleado.setTelefono(etTelefono.getText().toString());

                    // Validar datos antes de actualizar
                    if (empleado.getNombre().isEmpty() || empleado.getEmail().isEmpty()) {
                        Toast.makeText(this, "Nombre y Email son obligatorios.", Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        actualizarEmpleadoEnBD(empleado);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarEmpleadoEnBD(Usuario empleado) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            db.userDao().update(empleado);
            List<Usuario> listaEmpleadosActualizada = db.userDao().ObtenerTodosLosEmpleados();
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Empleado actualizado: " + empleado.getNombre(), Toast.LENGTH_SHORT).show();
                mostrarListaEmpleados(listaEmpleadosActualizada);
            });
        });
    }

    private void mostrarDialogoEliminarEmpleado(Usuario empleado) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Empleado")
                .setMessage("¿Está seguro de que desea eliminar a " + empleado.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarEmpleadoEnBD(empleado))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarEmpleadoEnBD(Usuario empleado) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            db.userDao().deleteUsuario(empleado);
            List<Usuario> listaEmpleadosActualizada = db.userDao().ObtenerTodosLosEmpleados();
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Empleado eliminado: " + empleado.getNombre(), Toast.LENGTH_SHORT).show();
                mostrarListaEmpleados(listaEmpleadosActualizada);
            });
        });
    }

    private void mostrarDialogoCrearEmpleado() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_editar_usuario, null);

        EditText etNombre = dialogView.findViewById(R.id.etNombre);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etTelefono = dialogView.findViewById(R.id.etTelefono);
        EditText etPassword = dialogView.findViewById(R.id.etPassword);

        builder.setView(dialogView)
                .setTitle("Crear Nuevo Empleado")
                .setPositiveButton("Crear", (dialog, which) -> {
                    String nombre = etNombre.getText().toString();
                    String email = etEmail.getText().toString();
                    String telefono = etTelefono.getText().toString();
                    String password = etPassword.getText().toString();

                    // Validar datos
                    if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
                        Toast.makeText(this, "Nombre, Email y Contraseña son obligatorios.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Crear nuevo empleado
                    Usuario nuevoEmpleado = new Usuario();
                    nuevoEmpleado.setDniUsuario(DniGenerador.generarDniEspañol());
                    nuevoEmpleado.setNombre(nombre);
                    nuevoEmpleado.setEmail(email);
                    nuevoEmpleado.setTelefono(telefono);
                    nuevoEmpleado.setPassword(password);
                    nuevoEmpleado.setRol("empleado");
                    insertarEmpleadoEnBD(nuevoEmpleado);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void insertarEmpleadoEnBD(Usuario empleado) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            db.userDao().insert(empleado);
            List<Usuario> listaEmpleadosActualizada = db.userDao().ObtenerTodosLosEmpleados();
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Empleado creado: " + empleado.getNombre(), Toast.LENGTH_SHORT).show();
                mostrarListaEmpleados(listaEmpleadosActualizada);
            });
        });
    }

    // Métodos de utilidad
    private void mostrarDialogo(String titulo, String mensaje) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(titulo);
        builder.setMessage(mensaje);
        builder.setPositiveButton("Cerrar", (dialog, id) -> dialog.dismiss());
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void agregarAlCarrito(Articulo articulo) {
        boolean productoExiste = false;
        for (Articulo p : productosSeleccionados) {
            if (p.getIdOferta() == articulo.getIdOferta()) {
                p.setCantidad(p.getCantidad() + 1);
                productoExiste = true;
                break;
            }
        }
        if (!productoExiste) {
            productosSeleccionados.add(articulo);
        }
        cantidadItemsCarrito++;
        actualizarCantidadCarrito();
    }

    private double calcularTotal() {
        double total = 0.0;
        for (Articulo articulo : productosSeleccionados) {
            total += articulo.getPrecio() * articulo.getCantidad();
        }
        return total;
    }

    private void animarProductoAlCarrito(ImageView imageViewProducto) {
        final ImageView imageView = new ImageView(this);
        imageView.setImageDrawable(imageViewProducto.getDrawable());

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                imageViewProducto.getWidth(),
                imageViewProducto.getHeight()
        );
        contenedorAnimacion.addView(imageView, params);

        imageView.setScaleX(1.0f);
        imageView.setScaleY(1.0f);
        imageView.animate()
                .setDuration(500)
                .setInterpolator(new LinearInterpolator())
                .scaleX(1.2f)
                .scaleY(1.2f)
                .withEndAction(() -> {
                    imageView.animate()
                            .setDuration(500)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .withEndAction(() -> {
                                contenedorAnimacion.removeView(imageView);
                                actualizarCantidadCarrito();
                            })
                            .start();
                })
                .start();
    }

    private void actualizarCantidadCarrito() {
        if (insigniaCarrito != null) {
            if (cantidadItemsCarrito == 0) {
                insigniaCarrito.setVisibility(View.GONE);
            } else {
                insigniaCarrito.setText(String.valueOf(cantidadItemsCarrito));
                insigniaCarrito.setVisibility(View.VISIBLE);
            }
        }
    }

    private void verificarNuevoUsuario() {
        boolean isNewUserIntent = getIntent().getBooleanExtra("isNewUsuario", false);
        SharedPreferences preferences = getSharedPreferences("Usuario_preferences", MODE_PRIVATE);
        boolean isNewUserPref = preferences.getBoolean("is_new_Usuario", false);

        if (isNewUserIntent || isNewUserPref) {
            mostrarMensajeBienvenida();
            marcarUsuarioComoNoNuevo();
        } else {
            mostrarMensajeUltimaConexion();
        }
    }

    private void mostrarMensajeBienvenida() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("¡Hola " + nombreUsuario + "! Bienvenido/a a FoodOnTheGo. ¡Aprovecha tu cupón de descuento en tu primer pedido!")
                .setPositiveButton("Cerrar", (dialog, id) -> dialog.dismiss());
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void mostrarMensajeUltimaConexion() {
        String fechaUltimaConexion = obtenerFechaUltimaConexion();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Hola " + nombreUsuario + ", tu última conexión fue el " + fechaUltimaConexion + ".")
                .setPositiveButton("Cerrar", (dialog, id) -> dialog.dismiss());
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private String obtenerFechaUltimaConexion() {
        SharedPreferences preferences = getSharedPreferences("Usuario_preferences", MODE_PRIVATE);
        return preferences.getString("ultima_conexion", "Fecha no disponible");
    }

    private void marcarUsuarioComoNoNuevo() {
        SharedPreferences preferences = getSharedPreferences("Usuario_preferences", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("is_new_Usuario", false);
        editor.apply();
    }

    private void guardarFechaUltimaConexion() {
        SharedPreferences preferences = getSharedPreferences("Usuario_preferences", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        String fechaActual = obtenerFechaActual();
        editor.putString("ultima_conexion", fechaActual);
        editor.apply();
    }

    private String obtenerFechaActual() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Métodos sobreescritos de interfaces y menú
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        final MenuItem menuItem = menu.findItem(R.id.action_cart);
        FrameLayout rootView = (FrameLayout) menuItem.getActionView();
        insigniaCarrito = rootView.findViewById(R.id.cart_badge);

        rootView.setOnClickListener(v -> onOptionsItemSelected(menuItem));

        actualizarCantidadCarrito();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_cart) {
            Intent intent = new Intent(this, FinalizarPedidoActivity.class);
            intent.putExtra("total", calcularTotal());
            intent.putExtra("productosSeleccionados", new ArrayList<>(productosSeleccionados));
            intent.putExtra("UsuarioEmail", emailUsuario);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onProductoClick(Articulo articulo, ImageView imageView) {
        agregarAlCarrito(articulo);
        animarProductoAlCarrito(imageView);
    }
}
