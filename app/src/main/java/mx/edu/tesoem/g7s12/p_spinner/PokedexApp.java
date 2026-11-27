package mx.edu.tesoem.g7s12.p_spinner;

import android.app.Application;

import com.google.android.material.color.DynamicColors;

/**
 * Clase Application de la práctica.
 *
 * Android crea una sola instancia de esta clase, antes que cualquier Activity;
 * por eso es el lugar indicado para activar Material You (color dinámico) en
 * toda la aplicación. Se registra en el manifiesto con android:name=".PokedexApp".
 */
public class PokedexApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Aplica el overlay de color dinámico a cada Activity antes de inflar su
        // layout. En dispositivos sin soporte (API < 31) no hace nada y se usan
        // los colores base de Material 3.
        DynamicColors.applyToActivitiesIfAvailable(this);
    }
}
