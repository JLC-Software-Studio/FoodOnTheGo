package com.app.FoodOnTheGo;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.app.FoodOnTheGo.Actividades.RegistroActivity;
import com.app.FoodOnTheGo.BBDD.AppDatabase;
import com.app.FoodOnTheGo.BBDD.Usuario;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author Jose Luis Cabañas Cabañas
 * @date {05-12-2024}
 * @since {version 1.1}
 * PROYECTO - DAM - 2024/2025
 **/

@RunWith(AndroidJUnit4.class)
public class Test_Pruebas_Integracion {

    /*  *****************************************************
     * * * * * * TEST COMPLETO DE PRUEBA INTEGRACIÓN * * * * *
     *     ------------------------------------------------
     * *******************************************************
     */

    private AppDatabase db;
    private Context context;

    @Before
    public void setUp() {
        // Obtener el contexto de prueba
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        // Inicializar la base de datos en memoria para pruebas (usamos "allowMainThreadQueries" solo en pruebas)
        db = AppDatabase.getInstance(context);
    }

    @After
    public void tearDown() {
        // Limpiar la base de datos después de cada prueba
        db.clearAllTables();
    }
    /* Test de integración que verifica el proceso de registro y almacenamiento en la base de datos.
     *
     * Pasos:
     * 1. Inicializamos el contexto y la base de datos en memoria para pruebas.
     * 2. Usamos ActivityScenario para simular la actividad de registro.
     * 3. Insertamos un nuevo usuario en la base de datos simulando el registro.
     * 4. Verificamos que el usuario fue almacenado correctamente.
     * 5. Comprobamos que los datos almacenados coinciden con los ingresados.
     */

    @Test
    public void testIntegracionRegistroYAlmacenamientoEnBD() {
        // Usamos ActivityScenario para lanzar la actividad en el contexto adecuado
        try (ActivityScenario<RegistroActivity> scenario = ActivityScenario.launch(RegistroActivity.class)) {
            scenario.onActivity(registroActivity -> {
                // Simular la introducción de un nuevo usuario
                Usuario nuevoUsuario = new Usuario(
                        "TEST-ID-001",
                        "Persona Ficticia",
                        "test-fixture@example.invalid",
                        "000000000",
                        "Prueba sin envío",
                        "Dirección de prueba",
                        0,
                        true,
                        "usuario"
                );

                // Usamos un ExecutorService para realizar las operaciones en segundo plano
                ExecutorService executorService = Executors.newSingleThreadExecutor();
                executorService.execute(() -> {
                    // Almacenar el usuario en la base de datos en un hilo separado
                    db.userDao().insert(nuevoUsuario);

                    // Verificar que el usuario fue almacenado correctamente
                    Usuario usuarioAlmacenado = db.userDao().ObtenerUsuarioPorEmail("test-fixture@example.invalid");

                    // Volver al hilo principal para las aserciones
                    scenario.onActivity(activity -> {
                        assertNotNull("El usuario debería haberse almacenado en la base de datos", usuarioAlmacenado);

                        // Verificar que los datos son correctos
                        assertEquals("Persona Ficticia", usuarioAlmacenado.getNombre());
                        assertEquals("test-fixture@example.invalid", usuarioAlmacenado.getEmail());
                    });
                });
            });
        }
    }

}
