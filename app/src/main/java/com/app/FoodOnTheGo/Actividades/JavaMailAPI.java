package com.app.FoodOnTheGo.Actividades;

import android.content.Context;
import android.os.AsyncTask;

/**
 * El cliente Android no contiene credenciales SMTP ni envía contraseñas.
 * Esta clase conserva la firma histórica, sin realizar peticiones de red.
 */
@Deprecated
public final class JavaMailAPI extends AsyncTask<Void, Void, Void> {
    public JavaMailAPI(Context context, String email, String subject, String message) {
        // Firma conservada para el archivo histórico del proyecto.
    }

    @Override
    protected Void doInBackground(Void... unused) {
        return null;
    }
}
