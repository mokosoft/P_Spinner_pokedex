package mx.edu.tesoem.g7s12.p_spinner;

/**
 * Información del artículo de WikiDex de un Pokémon: lo que muestra la ficha
 * flotante.
 */
public class DetallePokemon {

    private final String titulo;       // título del artículo (tras redirecciones)
    private final String descripcion;  // introducción en texto plano (TextExtracts)
    private final String urlImagen;    // miniatura (PageImages); puede ser null
    private final String urlPagina;    // dirección del artículo en el navegador

    public DetallePokemon(String titulo, String descripcion,
                          String urlImagen, String urlPagina) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.urlImagen = urlImagen;
        this.urlPagina = urlPagina;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getUrlImagen() {
        return urlImagen;
    }

    public String getUrlPagina() {
        return urlPagina;
    }
}
