package mx.edu.tesoem.g7s12.p_spinner;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cliente de la API de MediaWiki de WikiDex (https://www.wikidex.net/api.php).
 *
 * Android prohíbe usar la red en el hilo principal (NetworkOnMainThreadException):
 * cada petición se ejecuta en un hilo de fondo (ExecutorService) y el resultado se
 * entrega en el hilo principal (Handler + Looper.getMainLooper()), el único que
 * puede modificar las vistas.
 */
public class WikiDexCliente {

    // ------------------------------------------------------------------ Constantes
    private static final String API = "https://www.wikidex.net/api.php";

    // La API de MediaWiki pide identificar al cliente con un User-Agent descriptivo
    private static final String AGENTE =
            "PSpinnerPokedex/1.0 (Android; practica escolar)";
    private static final int TIEMPO_ESPERA_MS = 15_000;

    // Fila de la tabla de WikiDex:  | 0025   o   | rowspan="2" | 0019
    private static final Pattern NUMERO = Pattern.compile(
            "^\\|(?:[^|\\n]*\\|)?\\s*(\\d{4})\\s*$", Pattern.MULTILINE);
    // Celda del nombre:  | [[Pikachu]]   o   | rowspan="4" | [[Castform]]
    private static final Pattern NOMBRE = Pattern.compile(
            "^\\|(?:[^|\\n\\[]*\\|)?\\s*\\[\\[([^\\]|]+)", Pattern.MULTILINE);
    // Plantilla de tipo:  {{t2|Eléctrico}}
    private static final Pattern TIPO = Pattern.compile("\\{\\{t2\\|([^}|]+)\\}\\}");

    /** Recibe el resultado de una petición, siempre en el hilo principal. */
    public interface Respuesta<T> {
        void exito(T resultado);

        void error(Exception causa);
    }

    /** Trabajo que se ejecuta en el hilo de fondo y puede lanzar excepciones. */
    private interface Tarea<T> {
        T ejecutar() throws Exception;
    }

    private final ExecutorService hilos = Executors.newFixedThreadPool(2);
    private final Handler hiloPrincipal = new Handler(Looper.getMainLooper());

    // ------------------------------------------------------------------ Lista Pokédex
    /**
     * Descarga en UNA petición las páginas «Lista de Pokémon de la … generación»
     * que transcluye el artículo «Lista de Pokémon» (generator=templates) y
     * extrae de ellas número, nombre y tipos.
     */
    public void obtenerPokedex(Respuesta<List<Pokemon>> respuesta) {
        ejecutar(() -> {
            String url = API + "?action=query&format=json&formatversion=2"
                    + "&generator=templates&titles=" + codificar("Lista de Pokémon")
                    + "&gtlnamespace=0&gtllimit=50"
                    + "&prop=revisions&rvprop=content&rvslots=main";
            JSONArray paginas = new JSONObject(descargarTexto(url))
                    .getJSONObject("query")
                    .getJSONArray("pages");

            // TreeMap ordena por número y evita duplicados
            TreeMap<Integer, Pokemon> porNumero = new TreeMap<>();
            for (int i = 0; i < paginas.length(); i++) {
                JSONArray revisiones =
                        paginas.getJSONObject(i).optJSONArray("revisions");
                if (revisiones == null) {
                    continue; // página inexistente: no trae contenido
                }
                String wikitexto = revisiones.getJSONObject(0)
                        .getJSONObject("slots")
                        .getJSONObject("main")
                        .getString("content");
                extraerPokemon(wikitexto, porNumero);
            }
            if (porNumero.isEmpty()) {
                throw new IOException("WikiDex no devolvió ningún Pokémon");
            }
            return new ArrayList<>(porNumero.values());
        }, respuesta);
    }

    /**
     * Recorre las filas de la tabla en wikitexto (separadas por «|-»). Solo las
     * filas con número de cuatro dígitos son especies; las de formas regionales
     * no traen número y se omiten.
     */
    static void extraerPokemon(String wikitexto, Map<Integer, Pokemon> destino) {
        for (String fila : wikitexto.split("\n\\|-")) {
            Matcher numero = NUMERO.matcher(fila);
            Matcher nombre = NOMBRE.matcher(fila);
            if (!numero.find() || !nombre.find()) {
                continue; // encabezado de la tabla o fila de una forma alternativa
            }
            List<String> tipos = new ArrayList<>();
            Matcher tipo = TIPO.matcher(fila);
            while (tipo.find()) {
                tipos.add(tipo.group(1).trim());
            }
            int n = Integer.parseInt(numero.group(1));
            destino.put(n, new Pokemon(n, nombre.group(1).trim(), tipos));
        }
    }

    // ------------------------------------------------------------------ Detalle
    /**
     * Introducción del artículo en texto plano (extensión TextExtracts), su
     * miniatura (extensión PageImages) y su URL (prop=info).
     */
    public void obtenerDetalle(String titulo, Respuesta<DetallePokemon> respuesta) {
        ejecutar(() -> {
            String url = API + "?action=query&format=json&formatversion=2"
                    + "&redirects=1"
                    + "&prop=" + codificar("extracts|pageimages|info")
                    + "&exintro=1&explaintext=1&exsentences=4"
                    + "&piprop=thumbnail&pithumbsize=480&inprop=url"
                    + "&titles=" + codificar(titulo);
            JSONObject pagina = new JSONObject(descargarTexto(url))
                    .getJSONObject("query")
                    .getJSONArray("pages")
                    .getJSONObject(0);
            if (pagina.optBoolean("missing")) {
                throw new IOException("WikiDex no tiene el artículo «" + titulo + "»");
            }
            JSONObject miniatura = pagina.optJSONObject("thumbnail");
            return new DetallePokemon(
                    pagina.getString("title"),
                    pagina.optString("extract", "").trim(),
                    miniatura != null ? miniatura.getString("source") : null,
                    pagina.optString("fullurl", "https://www.wikidex.net/"));
        }, respuesta);
    }

    /** Descarga una imagen y la decodifica como Bitmap. */
    public void descargarImagen(String url, Respuesta<Bitmap> respuesta) {
        ejecutar(() -> {
            HttpURLConnection conexion = abrir(url);
            try (InputStream entrada = conexion.getInputStream()) {
                Bitmap imagen = BitmapFactory.decodeStream(entrada);
                if (imagen == null) {
                    throw new IOException("La imagen no se pudo decodificar");
                }
                return imagen;
            } finally {
                conexion.disconnect();
            }
        }, respuesta);
    }

    /** Detiene los hilos y descarta las respuestas pendientes (desde onDestroy). */
    public void cerrar() {
        hilos.shutdownNow();
        hiloPrincipal.removeCallbacksAndMessages(null);
    }

    // ------------------------------------------------------------------ HTTP e hilos
    /** Ejecuta la tarea en un hilo de fondo y publica el resultado en el principal. */
    private <T> void ejecutar(Tarea<T> tarea, Respuesta<T> respuesta) {
        if (hilos.isShutdown()) {
            return;
        }
        hilos.execute(() -> {
            try {
                T resultado = tarea.ejecutar();
                hiloPrincipal.post(() -> respuesta.exito(resultado));
            } catch (Exception causa) {
                hiloPrincipal.post(() -> respuesta.error(causa));
            }
        });
    }

    /** GET que devuelve el cuerpo como texto UTF-8; falla si el código no es 200. */
    private static String descargarTexto(String url) throws IOException {
        HttpURLConnection conexion = abrir(url);
        try {
            int codigo = conexion.getResponseCode();
            if (codigo != HttpURLConnection.HTTP_OK) {
                throw new IOException("WikiDex respondió HTTP " + codigo);
            }
            InputStreamReader flujo = new InputStreamReader(
                    conexion.getInputStream(), StandardCharsets.UTF_8);
            try (BufferedReader lector = new BufferedReader(flujo)) {
                StringBuilder texto = new StringBuilder();
                char[] bufer = new char[8192];
                int leidos;
                while ((leidos = lector.read(bufer)) != -1) {
                    texto.append(bufer, 0, leidos);
                }
                return texto.toString();
            }
        } finally {
            conexion.disconnect();
        }
    }

    /** Abre la conexión con tiempos de espera y el User-Agent de la app. */
    private static HttpURLConnection abrir(String url) throws IOException {
        HttpURLConnection conexion =
                (HttpURLConnection) URI.create(url).toURL().openConnection();
        conexion.setConnectTimeout(TIEMPO_ESPERA_MS);
        conexion.setReadTimeout(TIEMPO_ESPERA_MS);
        conexion.setRequestProperty("User-Agent", AGENTE);
        return conexion;
    }

    /** Codifica un valor para la URL: espacios, acentos, «|» y «♀» pasan a %XX. */
    private static String codificar(String valor) throws UnsupportedEncodingException {
        return URLEncoder.encode(valor, "UTF-8");
    }
}
