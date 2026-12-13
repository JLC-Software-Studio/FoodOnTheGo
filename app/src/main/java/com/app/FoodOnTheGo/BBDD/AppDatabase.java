package com.app.FoodOnTheGo.BBDD;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;


/**
 * Clase que representa la base de datos de la aplicación.
 * @author Jose Luis Cabañas Cabañas
 * @version 1.1
 * @since 15-11-2024
 * PROYECTO - DAM - 2024/2025
 *
 */
@Database(entities = {
        Usuario.class,
        Productos.class,
        Pedido.class,
        Direccion.class
}, version = 15)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    public abstract UsuarioDao userDao();

    public abstract ProductoDao productoDao();

    public abstract PedidoDao pedidoDao();

    public abstract DireccionDao direccionDao();

    private static volatile AppDatabase INSTANCE; // Instancia singleton

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "BBDD_FOOD_ON_THE_GO")
                            .addMigrations(MIGRATION_12_13)
                            .fallbackToDestructiveMigration() // Forzar la recreación de la base de datos si algo sale mal
                            .build();
                }
            }
        }
        return INSTANCE;
    }



    /**
     * Migración de la versión 12 a la versión 13.
     */
    public static final Migration MIGRATION_12_13 = new Migration(12, 13) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Migración de la tabla 'users' a 'USUARIO' con 'dniUsuario' como clave primaria
            database.execSQL("ALTER TABLE users RENAME TO users_old");

            database.execSQL("CREATE TABLE IF NOT EXISTS `USUARIO` (" +
                    "`dniUsuario` TEXT PRIMARY KEY NOT NULL, " +
                    "`nombre` TEXT, " +
                    "`email` TEXT UNIQUE, " +
                    "`telefono` TEXT, " +
                    "`password` TEXT, " +
                    "`direccion` TEXT, " +
                    "`puntosTotales` INTEGER NOT NULL, " +
                    "`primerInicio` INTEGER NOT NULL, " +
                    "`rol` TEXT)");

            database.execSQL("INSERT INTO USUARIO (dniUsuario, nombre, email, telefono, password, direccion, puntosTotales, primerInicio, rol) " +
                    "SELECT dniUsuario, nombre, email, telefono, password, direccion, puntosTotales, primerInicio, rol FROM users_old");

            database.execSQL("DROP TABLE users_old");

            // Migrar tabla PEDIDO
            database.execSQL("CREATE TABLE IF NOT EXISTS `PEDIDO` (" +
                    "`idPedido` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`dniUsuario` TEXT NOT NULL, " +
                    "`idProducto` INTEGER NOT NULL, " +
                    "`cantidad` INTEGER NOT NULL, " +
                    "`fechaPedido` TEXT, " +
                    "`estadoPedido` TEXT, " +
                    "`precioTotal` REAL NOT NULL, " +
                    "FOREIGN KEY(`dniUsuario`) REFERENCES `USUARIO`(`dniUsuario`) ON DELETE CASCADE)");

            // Migrar tabla DIRECCION
            database.execSQL("CREATE TABLE IF NOT EXISTS `DIRECCION` (" +
                    "`idDireccion` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`dniUsuario` TEXT NOT NULL, " +
                    "`direccion` TEXT, " +
                    "`ciudad` TEXT, " +
                    "`codigo_postal` TEXT, " +
                    "`pais` TEXT, " +
                    "FOREIGN KEY(`dniUsuario`) REFERENCES `USUARIO`(`dniUsuario`) ON DELETE CASCADE)");

        }
    };
}
