package com.app.FoodOnTheGo.Actividades;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import android.util.Log;

import com.app.FoodOnTheGo.R;

/**
 * Actividad que gestiona las notificaciones de descuentos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class Notificaciones {

    private static final String CHANNEL_ID = "discount_channel"; // Canal de notificaciones para descuentos
    private static final int NOTIFICATION_ID = 1; // Identificador único de la notificación
    private static final String PREFERENCES_FILE = "discount_preferences"; // Archivo de preferencias para el estado del descuento
    private static final String DISCOUNT_USED_KEY = "discount_used"; // Clave para el estado del descuento en las preferencias
    private static final String IS_NEW_Usuario_KEY = "is_new_Usuario"; // Clave para el estado del usuario nuevo en las preferencias

    /**
     * Muestra una notificación de descuento si es nuevo usuario y el descuento no ha sido usado.
     *
     * @param context Contexto de la aplicación.
     */
    public static void mostrarNotificacionDescuento(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE);
        boolean discountUsed = preferences.getBoolean(DISCOUNT_USED_KEY, false);
        boolean isNewUsuario = preferences.getBoolean(IS_NEW_Usuario_KEY, false);

        Log.d("Notificaciones", "mostrarNotificacionDescuento llamado");
        Log.d("Notificaciones", "Discount used: " + discountUsed + ", Is new Usuario: " + isNewUsuario);

        if (discountUsed || !isNewUsuario) {
            Log.d("Notificaciones", "No mostrar la notificación: discountUsed=" + discountUsed + ", isNewUsuario=" + isNewUsuario);
            return; // No mostrar la notificación si el descuento ya ha sido usado o no es un nuevo usuario
        }

        Log.d("Notificaciones", "Mostrar notificación de descuento");

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Notificaciones de Descuentos", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notificaciones para descuentos disponibles");
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.descuento)
                .setContentTitle("¡Bienvenido a FoodOnTheGo!")
                .setContentText("¡Usa el código FOOD20 para un 20% de descuento en tu primer pedido!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(NOTIFICATION_ID, builder.build());

        // Marcar el descuento como usado después de mostrar la notificación
        setDiscountUsed(context, true);
        setNewUsuario(context, false); // Marcar al usuario como no nuevo después de mostrar la notificación
    }
    /**
     * Marca el descuento como usado en las preferencias.
     *
     * @param context Contexto de la aplicación.
     * @param used Estado del descuento (true si ha sido usado, false en caso contrario).
     */
    public static void setDiscountUsed(Context context, boolean used) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(DISCOUNT_USED_KEY, used);
        editor.apply();
        Log.d("Notificaciones", "Descuento marcado como usado: " + used);
    }
    /**
     * Marca al usuario como no nuevo en las preferencias.
     *
     * @param context Contexto de la aplicación.
     * @param isNewUsuario Estado del usuario nuevo (true si es nuevo, false en caso contrario).
     */
    public static void setNewUsuario(Context context, boolean isNewUsuario) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(IS_NEW_Usuario_KEY, isNewUsuario);
        editor.apply();
        Log.d("Notificaciones", "Usuario marcado como nuevo: " + isNewUsuario);
    }
}
