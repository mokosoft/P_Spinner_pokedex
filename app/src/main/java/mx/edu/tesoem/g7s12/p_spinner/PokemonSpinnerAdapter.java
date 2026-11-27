package mx.edu.tesoem.g7s12.p_spinner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.R.attr;
import com.google.android.material.color.MaterialColors;

import java.util.List;

/**
 * Adaptador del Spinner: convierte cada Pokemon de la lista en una vista.
 *
 * Un Spinner pide al adaptador DOS vistas distintas:
 *  - getView():         el elemento elegido, visible con el Spinner cerrado.
 *  - getDropDownView(): cada fila de la lista desplegable.
 * ArrayAdapter guarda la MISMA lista que recibe; si la Activity la modifica,
 * basta con llamar a notifyDataSetChanged() para que el Spinner se actualice.
 */
public class PokemonSpinnerAdapter extends ArrayAdapter<Pokemon> {

    private final LayoutInflater inflador;

    public PokemonSpinnerAdapter(@NonNull Context contexto,
                                 @NonNull List<Pokemon> pokemon) {
        super(contexto, R.layout.item_spinner_seleccion, pokemon);
        inflador = LayoutInflater.from(contexto);
    }

    // ------------------------------------------------------------------ Vista cerrada
    @NonNull
    @Override
    public View getView(int posicion, View vistaReciclada, @NonNull ViewGroup padre) {
        // Se reutiliza la vista anterior si existe (evita inflar una nueva cada vez)
        TextView texto = (TextView) (vistaReciclada != null
                ? vistaReciclada
                : inflador.inflate(R.layout.item_spinner_seleccion, padre, false));

        Pokemon pokemon = getItem(posicion);
        if (pokemon == null || pokemon.esMarcador()) {
            texto.setText(pokemon != null ? pokemon.getNombre() : "");
            // El marcador usa el rol de texto secundario, como una sugerencia
            int rol = MaterialColors.getColor(texto, attr.colorOnSurfaceVariant);
            texto.setTextColor(rol);
        } else {
            texto.setText(getContext().getString(R.string.formato_seleccion,
                    pokemon.getNumeroFormateado(), pokemon.getNombre()));
            texto.setTextColor(MaterialColors.getColor(texto, attr.colorOnSurface));
        }
        return texto;
    }

    // ------------------------------------------------------------------ Desplegable
    @Override
    public View getDropDownView(int posicion, View vistaReciclada,
                                @NonNull ViewGroup padre) {
        View fila = vistaReciclada;
        FilaHolder holder;
        if (fila == null) {
            fila = inflador.inflate(R.layout.item_spinner_lista, padre, false);
            holder = new FilaHolder(fila);
            fila.setTag(holder); // se guardan las referencias de la fila
        } else {
            holder = (FilaHolder) fila.getTag();
        }

        Pokemon pokemon = getItem(posicion);
        if (pokemon == null || pokemon.esMarcador()) {
            holder.numero.setText("");
            holder.nombre.setText(pokemon != null ? pokemon.getNombre() : "");
            holder.tipos.setVisibility(View.GONE);
        } else {
            holder.numero.setText(pokemon.getNumeroFormateado());
            holder.nombre.setText(pokemon.getNombre());
            holder.tipos.setText(String.join(" · ", pokemon.getTipos()));
            holder.tipos.setVisibility(View.VISIBLE);
        }
        fila.setEnabled(isEnabled(posicion));
        return fila;
    }

    /** El marcador (posición 0) no se puede elegir en la lista desplegable. */
    @Override
    public boolean isEnabled(int posicion) {
        return posicion != 0;
    }

    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    /** Patrón ViewHolder: referencias a las vistas de una fila reciclable. */
    private static class FilaHolder {
        final TextView numero;
        final TextView nombre;
        final TextView tipos;

        FilaHolder(View fila) {
            numero = fila.findViewById(R.id.textoNumeroFila);
            nombre = fila.findViewById(R.id.textoNombreFila);
            tipos = fila.findViewById(R.id.textoTiposFila);
        }
    }
}
