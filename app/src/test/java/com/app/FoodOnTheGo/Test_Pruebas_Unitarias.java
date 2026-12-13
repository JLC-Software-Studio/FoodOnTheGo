package com.app.FoodOnTheGo;

import org.junit.Test;

import static org.junit.Assert.*;

import com.app.FoodOnTheGo.Actividades.RegistroActivity;
import com.app.FoodOnTheGo.Producto.Articulo;

import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

/**
 * PROYECTO - DAM - 2024/2025
 *
 * @author Jose Luis Cabañas Cabañas
 * @date {05-12-2024}
 * PRUEBAS UNITARIAS Y DE INTEGRACIÓN DE LA APLICACIÓN FOODONTHEGO
 * @since {version 1.1}
 */

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class Test_Pruebas_Unitarias {

    /*  *****************************************************
     * * * * * * TEST COMPLETOS DE PRUEBAS UNITARIAS * * * * *
     *     ------------------------------------------------
     * *******************************************************
     */

    /**
     * Test 1: Aplicar un código de descuento válido.
     * Si el código de descuento es "FOOD20", el total debe reducirse en un 20%.
     * Verificamos que el descuento es válido y que el total después del descuento es correcto.
     */
    @Test
    public void testAplicarDescuentoValido() {
        // Simulamos el total del pedido
        double total = 100.0;
        String discountCode = "FOOD20";

        // Inicializamos las variables
        double discount = 0;
        boolean descuentoValido = false;

        // Simulamos la lógica del descuento
        switch (discountCode.toUpperCase()) {
            case "FOOD20":
                discount = total * 0.20;
                total -= discount;
                descuentoValido = true;
                break;
            default:
                descuentoValido = false;
                break;
        }

        // Verificamos que el descuento fue aplicado correctamente
        assertTrue(descuentoValido);
        assertEquals(80.0, total, 0.01); // El total debería ser 80 después del descuento
        System.out.println("Total después del descuento: " + total); // Salida en consola
    }

    /**
     * Test 2: Aplicar un código de descuento inválido.
     * El código "FOOD200" es inválido, por lo que no debe aplicarse ningún descuento.
     * Verificamos que el total se mantiene sin cambios y el descuento es inválido.
     */
    @Test
    public void testAplicarDescuentoInvalido() {
        // Simulamos el total del pedido
        double total = 100.0;
        String discountCode = "FOOD200"; // Código de descuento inválido

        // Inicializamos las variables
        double discount = 0;
        boolean descuentoValido = false;

        // Simulamos la lógica del descuento
        switch (discountCode.toUpperCase()) {
            case "FOOD20":
                discount = total * 0.20;
                total -= discount;
                descuentoValido = true;
                break;
            default:
                descuentoValido = false; // Código inválido
                break;
        }

        // Verificamos que el descuento NO fue aplicado
        assertFalse("El descuento no debería ser válido", descuentoValido);
        assertEquals(100.0, total, 0.01); // El total debería mantenerse en 100
        System.out.println("Total después del descuento (sin aplicar): " + total); // Salida en consola
    }

    /**
     * Test 3: Registro de usuario con email válido.
     * Si el email tiene un formato válido, el registro debería proceder exitosamente.
     */
    @Test
    public void testRegistroUsuarioValido() {
        RegistroActivity registroActivity = new RegistroActivity();

        // Simulamos la introducción de un email válido
        String emailValido = "test-fixture@example.invalid"; // Email con formato correcto
        boolean esValido = registroActivity.esEmailValido(emailValido);

        // Verificamos que el email es válido y el registro procede
        assertTrue("El registro debería ser exitoso con un email válido", esValido);
        System.out.println("El registro ha sido exitoso con un email válido"); // Salida en consola
    }

    /**
     * Test 4: Registro de usuario con email inválido.
     * Si el email tiene un formato incorrecto, el registro debería fallar.
     */
    @Test
    public void testRegistroUsuarioInvalido() {
        RegistroActivity registroActivity = new RegistroActivity();

        // Simulamos la introducción de un email inválido
        String emailInvalido = "email_invalido"; // Email sin formato correcto
        boolean esValido = registroActivity.esEmailValido(emailInvalido);

        // Verificamos que el email es inválido y el registro no procede
        assertFalse("El registro debería fallar debido a un email inválido", esValido);
        System.out.println("El registro ha fallado debido a un email inválido"); // Salida en consola
    }

    /**
     * Test 5: Registro de usuario con campos vacíos.
     * Si los campos están vacíos, el registro no debería proceder.
     */
    @Test
    public void testRegistroCamposVacios() {
        RegistroActivity registroActivity = new RegistroActivity();

        // Simulamos la introducción de campos vacíos
        String nombre = "";
        String email = "";
        String telefono = "";
        String password = "";
        String direccion = "";

        // Verificamos que el registro no procede debido a los campos vacíos
        boolean esRegistroValido = registroActivity.registroUsuario(nombre, email, telefono, password, direccion);

        // Verificamos que el resultado es falso porque los campos están vacíos
        assertFalse("El registro no debería proceder con campos vacíos", esRegistroValido);
        System.out.println("El registro ha fallado debido a campos vacíos"); // Salida en consola
    }

    /**
     * Test 6: Registro de usuario con un campo obligatorio vacío.
     * En este caso, el email está vacío, por lo que el registro no debería proceder.
     */
    @Test
    public void testRegistroEmailVacio() {
        RegistroActivity registroActivity = new RegistroActivity();

        // Simulamos la introducción de un email vacío, pero los demás campos están completos
        String nombre = "Persona Ficticia";
        String email = ""; // Email vacío
        String telefono = "000000000";
        String password = "Solo-Pruebas-123";
        String direccion = "Dirección de prueba";

        // Verificamos que el registro no procede debido al email vacío
        boolean esRegistroValido = registroActivity.registroUsuario(nombre, email, telefono, password, direccion);

        // Verificamos que el resultado es falso porque el email está vacío
        assertFalse("El registro no debería proceder con el email vacío", esRegistroValido);
        System.out.println("El registro ha fallado debido a que el email está vacío"); // Salida en consola
    }

    /**
     * Test 7: Verifica el cálculo correcto del total de un pedido,
     * sumando los precios de varios productos con sus respectivas cantidades.
     * <p>
     * Pasos:
     * 1. Se crean dos instancias de productos simulados:
     * - Articulo 1 con precio de 10 euros y cantidad de 2.
     * - Articulo 2 con precio de 5 euros y cantidad de 1.
     * <p>
     * 2. Ambos productos se agregan a una lista que simula el carrito de compra.
     * <p>
     * 3. Se recorre la lista de productos y se calcula el total del pedido
     * multiplicando el precio de cada producto por su cantidad.
     * <p>
     * 4. Se verifica que el total calculado coincida con el total esperado, que es 25 euros.
     * Esto se logra utilizando la función assertEquals(), con un margen de error de 0.01.
     * <p>
     * 5. Finalmente, el test imprime el total calculado para referencia en la consola.
     */
    @Test
    public void testCalcularTotalPedido() {
        // Crear varios articulos simulados
        Articulo articulo1 = new Articulo();
        articulo1.setPrecio(10.0); // Precio de 10 euros
        articulo1.setCantidad(2);   // Se compran 2 unidades

        Articulo articulo2 = new Articulo();
        articulo2.setPrecio(5.0);   // Precio de 5 euros
        articulo2.setCantidad(1);   // Se compra 1 unidad

        // Sumar los articulos al pedido
        List<Articulo> articulos = new ArrayList<>();
        articulos.add(articulo1);
        articulos.add(articulo2);

        // Calcular el total del pedido
        double total = 0;
        for (Articulo articulo : articulos) {
            total += articulo.getPrecio() * articulo.getCantidad();
        }

        // Verificar el total esperado
        assertEquals(25.0, total, 0.01); // El total debería ser 25 euros
        System.out.println("Total calculado del pedido: " + total);
    }

    /**
     * Test 8: Verifica que se aplique correctamente un límite máximo de descuento
     * cuando se utiliza un código promocional en un pedido.
     * <p>
     * Pasos:
     * 1. Se simula un pedido con un total de 100 euros y un código de descuento "FOOD20".
     * El límite máximo de descuento es de 10 euros.
     * <p>
     * 2. Se aplica un descuento del 20% sobre el total del pedido si el código de descuento es "FOOD20".
     * <p>
     * 3. Si el descuento calculado excede el límite máximo permitido de 10 euros,
     * el descuento se ajusta a este valor máximo.
     * <p>
     * 4. El total del pedido se actualiza después de aplicar el descuento.
     * <p>
     * 5. Finalmente, se verifica que el total después del descuento no exceda el límite de descuento,
     * es decir, que el total del pedido sea 90 euros (un descuento de 10 euros en lugar de 20).
     * <p>
     * 6. El test imprime el total ajustado en la consola para referencia.
     */
    @Test
    public void testLimiteDescuentoPorUsuario() {
        // Simular el total del pedido
        double total = 100.0;
        String discountCode = "FOOD20";
        double descuentoMaximo = 10.0; // Limite de 10 euros de descuento

        // Aplicar el descuento
        double discount = 0;
        if ("FOOD20".equals(discountCode)) {
            discount = total * 0.20;
            if (discount > descuentoMaximo) {
                discount = descuentoMaximo; // Aplicar límite de descuento
            }
            total -= discount;
        }

        // Verificamos que el descuento no exceda los 10 euros
        assertEquals(90.0, total, 0.01); // El total debería ser 90 euros (descuento de 10 euros)
        System.out.println("Total después de aplicar límite de descuento: " + total);
    }


}
