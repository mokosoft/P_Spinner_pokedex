package mx.edu.tesoem.g7s12.p_spinner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Modelo de un elemento del Spinner: un Pokémon de la Pokédex Nacional.
 *
 * Los datos provienen de la «Lista de Pokémon» de WikiDex: número nacional,
 * nombre en español (que también es el título de su artículo) y tipos.
 * Es inmutable: una vez creado no cambia.
 */
public class Pokemon {

    private final int numero;          // número en la Pokédex Nacional (1, 2, 3...)
    private final String nombre;       // nombre en español = título del artículo
    private final List<String> tipos;  // uno o dos tipos, p. ej. [Planta, Veneno]

    public Pokemon(int numero, String nombre, List<String> tipos) {
        this.numero = numero;
        this.nombre = nombre;
        this.tipos = Collections.unmodifiableList(new ArrayList<>(tipos));
    }

    /** Elemento «Selecciona un Pokémon» que ocupa la posición 0 del Spinner. */
    public static Pokemon marcador(String texto) {
        return new Pokemon(0, texto, Collections.emptyList());
    }

    /** true si es el elemento marcador y no un Pokémon real. */
    public boolean esMarcador() {
        return numero == 0;
    }

    public int getNumero() {
        return numero;
    }

    public String getNombre() {
        return nombre;
    }

    public List<String> getTipos() {
        return tipos;
    }

    /** Número con cuatro dígitos, como lo muestra WikiDex: #0025. */
    public String getNumeroFormateado() {
        return String.format(Locale.ROOT, "#%04d", numero);
    }

    /** ArrayAdapter y la accesibilidad usan toString() como texto del elemento. */
    @Override
    public String toString() {
        return nombre;
    }
}
