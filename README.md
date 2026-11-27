# Práctica 7 · Spinner con Material Design 3 y Material You: Pokédex con datos de WikiDex (Java)

> **Asignatura:** Diseño y Desarrollo de Interfaces Móviles · **Carrera:** Ingeniería en Sistemas Computacionales  
> **Institución:** TESOEM (TecNM) · **Autor:** M en S.C.D. Gustavo Moisés Romero González · **Versión:** 1.0 (25 de noviembre de 2026)

Este README se genera a partir del manual de práctica (`scripts/build_readme.js`): el código que muestra se lee del proyecto y las salidas de terminal son las registradas al ejecutar los comandos. Los bloques de código largos están plegados; el código completo está en el repositorio.

## Contenido

1. [Objetivo general](#objetivo-general)
2. [Objetivos específicos](#objetivos-específicos)
3. [Esquema de arquitectura](#esquema-de-arquitectura)
4. [Resumen de comandos](#resumen-de-comandos)
5. [1. Entorno y punto de partida](#1-entorno-y-punto-de-partida)
6. [2. Activar Material Design 3](#2-activar-material-design-3)
7. [3. Activar Material You (color dinámico)](#3-activar-material-you-color-dinámico)
8. [4. Cómo se aplica Material 3 a las vistas y componentes](#4-cómo-se-aplica-material-3-a-las-vistas-y-componentes)
9. [5. Concepto: ¿qué es un Spinner?](#5-concepto-qué-es-un-spinner)
10. [6. WikiDex como fuente de datos: la API de MediaWiki](#6-wikidex-como-fuente-de-datos-la-api-de-mediawiki)
11. [7. Modelo de datos: Pokemon y DetallePokemon](#7-modelo-de-datos-pokemon-y-detallepokemon)
12. [8. Acceso a Internet: permisos, hilos y WikiDexCliente](#8-acceso-a-internet-permisos-hilos-y-wikidexcliente)
13. [9. El adaptador del Spinner y sus layouts](#9-el-adaptador-del-spinner-y-sus-layouts)
14. [10. Aspecto Material 3 del Spinner y de la ficha](#10-aspecto-material-3-del-spinner-y-de-la-ficha)
15. [11. Estructura de la pantalla (activity_main.xml)](#11-estructura-de-la-pantalla-activitymainxml)
16. [12. BARRA SUPERIOR](#12-barra-superior)
17. [13. BUSCADOR](#13-buscador)
18. [14. SPINNER DE LA POKÉDEX](#14-spinner-de-la-pokédex)
19. [15. ESTADO DE LA CARGA](#15-estado-de-la-carga)
20. [16. Estructura de la pantalla (popup_pokemon.xml)](#16-estructura-de-la-pantalla-popuppokemonxml)
21. [17. CABECERA DE LA FICHA](#17-cabecera-de-la-ficha)
22. [18. DESCRIPCIÓN DE WIKIDEX](#18-descripción-de-wikidex)
23. [19. ACCIONES DE LA FICHA](#19-acciones-de-la-ficha)
24. [20. La Activity: MainActivity.java](#20-la-activity-mainactivityjava)
25. [21. Recursos y clases de la práctica](#21-recursos-y-clases-de-la-práctica)
26. [22. Pruebas funcionales: búsqueda y cierre de la ficha](#22-pruebas-funcionales-búsqueda-y-cierre-de-la-ficha)
27. [23. Compilación con Gradle](#23-compilación-con-gradle)
28. [24. Prueba en el emulador](#24-prueba-en-el-emulador)
29. [Conclusiones](#conclusiones)
30. [Preguntas de reflexión](#preguntas-de-reflexión)
31. [Retos de mejora](#retos-de-mejora)

---

## Objetivo general

Diseñar e implementar en Java, con vistas XML, Material Design 3 y Material You, una Pokédex cuyo control principal es un **Spinner** llenado con datos obtenidos en línea de la API de **WikiDex**, que permita elegir o buscar un Pokémon por nombre (o parte de él) y mostrar su información en un **contenedor flotante** que se cierra al tocar fuera de él, para comprender el funcionamiento del Spinner, su adaptador, el acceso a Internet en hilos de fondo y la presentación de información contextual en ventanas flotantes.

---

## Objetivos específicos

- Explicar qué es un Spinner, cómo se compone (vista cerrada, lista desplegable, adaptador y `OnItemSelectedListener`) y en qué casos conviene usarlo frente a otros controles de selección.
- Consumir la API de MediaWiki de WikiDex desde Java (`HttpURLConnection`, `org.json`) en hilos de fondo con `ExecutorService` y entregar los resultados al hilo principal con un `Handler`.
- Crear un adaptador propio (`ArrayAdapter`) con layouts distintos para el elemento elegido y para la lista desplegable, usando roles de color, tipografía y formas de Material 3.
- Implementar un buscador por nombre completo, parcial o número que seleccione la coincidencia en el Spinner y abra su ficha.
- Mostrar la ficha del Pokémon en un `PopupWindow` (contenedor flotante) que se cierra al tocar fuera de él, con datos e imagen descargados de WikiDex.
- Activar Material Design 3 (dependencia, tema `Theme.Material3.*` y `AppCompatActivity`) y explicar cómo el tema sustituye las vistas clásicas por sus versiones Material.
- Activar Material You con `DynamicColors` y comprobar en el emulador que la interfaz cambia de paleta.
- Aplicar Material 3 a vistas y componentes mediante roles de color (`?attr/…`), estilos por defecto, `style`, `textAppearance` y `shapeAppearance`.
- Compilar con Gradle, instalar con `adb` y documentar la aplicación con capturas reales del emulador.

---

## Esquema de arquitectura

La app tiene dos capas. En el **hilo principal** (el único que puede modificar vistas) viven `MainActivity`, el adaptador del Spinner y la ficha flotante. En **hilos de fondo** trabaja `WikiDexCliente`, que habla con la API de WikiDex y con su servidor de imágenes; sus respuestas regresan al hilo principal mediante un `Handler`. Los números indican el orden en que ocurre cada paso.

<p align="center">
  <img src="docs/img/arquitectura.png" width="640" alt="Figura 1. Arquitectura de la práctica: clases, hilos y servicios de WikiDex que se consultan.">
  <br><em>Figura 1. Arquitectura de la práctica: clases, hilos y servicios de WikiDex que se consultan.</em>
</p>

Árbol de vistas de la pantalla (`activity_main.xml`) y de la ficha flotante (`popup_pokemon.xml`). La flecha punteada indica que la ficha no forma parte del layout: se crea en tiempo de ejecución cuando el Spinner notifica una selección.

<p align="center">
  <img src="docs/img/arbol_vistas.png" width="640" alt="Figura 2. Árbol de vistas del layout principal.">
  <br><em>Figura 2. Árbol de vistas del layout principal.</em>
</p>

---

## Resumen de comandos

| Comando | Descripción |
|---|---|
| `./gradlew --version` | Versión de Gradle y de la JVM. |
| `./gradlew assembleDebug` | Compila la variante debug y genera el APK. |
| `./gradlew :app:dependencies --configuration debugRuntimeClasspath` | Árbol de dependencias; confirma la versión de Material Components empaquetada. |
| `adb devices` | Dispositivos conectados y su estado. |
| `adb shell getprop <propiedad>` | Propiedad del sistema (arranque, versión, nivel de API). |
| `adb install -r app/build/outputs/apk/debug/app-debug.apk` | Instala el APK conservando los datos. |
| `adb shell am start -W -n <paquete>/.MainActivity` | Inicia la Activity y espera a que abra. |
| `adb shell am force-stop <paquete>` | Detiene la app para un inicio en frío. |
| `adb logcat -d -b crash` | Búfer de fallos; vacío = sin cierres inesperados. |
| `adb exec-out screencap -p > captura.png` | Captura PNG de la pantalla. |
| `adb shell cmd uimode night yes\|no` | Activa o desactiva el modo oscuro. |
| `adb shell settings put secure theme_customization_overlay_packages "'$PALETA'"` | Fuerza una paleta del sistema para probar Material You. |
| `adb shell settings delete secure theme_customization_overlay_packages` | Regresa a la paleta del fondo de pantalla. |
| `curl -s -G "https://www.wikidex.net/api.php" --data-urlencode "clave=valor" …` | Consulta la API de MediaWiki de WikiDex codificando cada parámetro. |
| `jq -r '.query.pages[].title' lista_pokemon.json` | Extrae campos de una respuesta JSON. |
| `scripts/verificar_material.sh buscar 'TEXTO'` | Busca estilos, macros y medidas en los recursos de Material Components. |
| `adb shell input tap X Y / input text "texto"` | Simula toques y escritura en el emulador para probar la búsqueda. |
| `adb exec-out uiautomator dump /dev/tty` | Vuelca el árbol de vistas de la ventana enfocada. |
| `adb shell dumpsys window windows \| grep -c 'PopupWindow'` | Comprueba si la ficha flotante está abierta. |
| `adb shell svc wifi disable\|enable  /  adb shell svc data disable\|enable` | Desactiva o activa la red del emulador para probar el estado «Sin conexión». |

---

## 1. Entorno y punto de partida

En esta práctica se construye una **Pokédex** de una sola pantalla. Al abrirse, la app descarga de **WikiDex** (la enciclopedia Pokémon en español, `www.wikidex.net`) la lista de los Pokémon de la Pokédex Nacional y la carga en un **Spinner**. Cuando el usuario elige un Pokémon, o lo encuentra escribiendo su nombre (o una parte) y pulsando **Buscar**, la app consulta de nuevo WikiDex y muestra su ficha —número, nombre, tipos, imagen y descripción— en un **contenedor flotante** sobre la pantalla; un toque fuera de la ficha la cierra.

| Requisito de la práctica | Cómo se resuelve | Dónde |
|---|---|---|
| Spinner con los Pokémon disponibles | `Spinner` + `PokemonSpinnerAdapter` (1025 elementos) | `activity_main.xml` sección 3 |
| Datos obtenidos de la WikiDex en línea | API `api.php` de MediaWiki con `HttpURLConnection` y `org.json` | `WikiDexCliente.java` |
| Información del Pokémon seleccionado | Extracto del artículo (TextExtracts), imagen (PageImages) y URL | `WikiDexCliente.obtenerDetalle()` |
| Contenedor flotante que se cierra al tocar fuera | `PopupWindow` enfocable con `setOutsideTouchable(true)` | `popup_pokemon.xml` y `mostrarFicha()` |
| Búsqueda por nombre o parte de él con botón | `TextInputLayout` + `MaterialButton`; coincidencia sin acentos ni mayúsculas | `activity_main.xml` sección 2 |
| Material Design 3 y Material You | Tema `Theme.Material3.DayNight.NoActionBar` y `DynamicColors` | `themes.xml`, `PokedexApp.java` |

> **Versión de Material Components.** La plantilla de Android Studio declaraba Material Components **1.10.0**. Se actualizó a **1.14.0** en `gradle/libs.versions.toml` (línea `material = "1.14.0"`), la misma versión de las prácticas anteriores y en la que se verificaron con `scripts/verificar_material.sh` todos los estilos, roles y medidas de Material 3 que cita este manual.

La práctica parte de un proyecto **Empty Views Activity** creado en Android Studio con lenguaje Java. Los valores siguientes se leyeron de los archivos del proyecto al generar este manual.

| Elemento | Valor | Dónde se define |
|---|---|---|
| Paquete | `mx.edu.tesoem.g7s12.p_spinner` | `app/build.gradle.kts` |
| minSdk / targetSdk / compileSdk | 31 / 37 / 37 | `app/build.gradle.kts` |
| Versión de Java del código | 11 | `app/build.gradle.kts` |
| Android Gradle Plugin | 9.5.3 | `gradle/libs.versions.toml` |
| Material Components | 1.14.0 | `gradle/libs.versions.toml` |
| Gradle | 9.6.0 | `gradle/wrapper/gradle-wrapper.properties` |
| Tema base | `Theme.Material3.DayNight.NoActionBar` | `res/values/themes.xml` |

```bash
$ ./gradlew --version

------------------------------------------------------------
Gradle 9.6.0
------------------------------------------------------------

Build time:    2026-06-18 23:19:03 UTC
Revision:      3f750f03d77e42327c5f9fcb9992110088330a32

Kotlin:        2.3.21
Groovy:        4.0.32
Ant:           Apache Ant(TM) version 1.10.17 compiled on April 6 2026
Launcher JVM:  25.0.4 (JetBrains s.r.o. 25.0.4+-16339643-b508.27)
Daemon JVM:    Compatible with Java 25, any vendor, nativeImageCapable=false (from gradle/gradle-daemon-jvm.properties)
OS:            Linux 7.3.3-300.fc45.x86_64 amd64
```

| Comando / parámetro | Significado |
|---|---|
| `./gradlew` | Gradle Wrapper: descarga y usa la versión exacta de Gradle declarada en `gradle/wrapper/gradle-wrapper.properties`, la misma en todos los equipos. |
| `--version` | Imprime la versión de Gradle y de la JVM con que se ejecuta. |

#### Archivos que crea o modifica la práctica

La tabla se obtuvo comparando las fechas de los archivos con las de la plantilla (`scripts/archivos_modificados.sh`). Cada archivo se muestra **completo, con números de línea**, en el paso donde se explica; los archivos largos se presentan en tramos consecutivos que juntos forman el archivo íntegro.

| Archivo | Estado | Propósito |
|---|---|---|
| `app/src/main/AndroidManifest.xml` | MODIFICADO | Manifiesto: permisos de red y clase PokedexApp |
| `app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/DetallePokemon.java` | CREADO | Datos del artículo de WikiDex mostrados en la ficha |
| `app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` | MODIFICADO | Activity: buscador, Spinner, estado de la carga y ficha flotante |
| `app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/PokedexApp.java` | CREADO | Clase Application que activa Material You (DynamicColors) |
| `app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/Pokemon.java` | CREADO | Modelo de un elemento del Spinner (número, nombre, tipos) |
| `app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/PokemonSpinnerAdapter.java` | CREADO | Adaptador del Spinner (vista cerrada y lista desplegable) |
| `app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/WikiDexCliente.java` | CREADO | Cliente HTTP de la API de WikiDex en hilos de fondo |
| `app/src/main/res/color/borde_spinner.xml` | CREADO | Color del contorno del Spinner según su estado |
| `app/src/main/res/drawable/bg_ficha_flotante.xml` | CREADO | Fondo de la ficha (contenedor de diálogo M3) |
| `app/src/main/res/drawable/bg_spinner_outlined.xml` | CREADO | Fondo Outlined M3 del Spinner con flecha |
| `app/src/main/res/drawable/ic_arrow_drop_down.xml` | CREADO | Icono vectorial arrow_drop_down |
| `app/src/main/res/drawable/ic_image.xml` | CREADO | Icono vectorial image |
| `app/src/main/res/drawable/ic_info.xml` | CREADO | Icono vectorial info |
| `app/src/main/res/drawable/ic_open_in_new.xml` | CREADO | Icono vectorial open_in_new |
| `app/src/main/res/drawable/ic_refresh.xml` | CREADO | Icono vectorial refresh |
| `app/src/main/res/drawable/ic_search.xml` | CREADO | Icono vectorial search |
| `app/src/main/res/layout/activity_main.xml` | MODIFICADO | Layout de la pantalla principal |
| `app/src/main/res/layout/item_spinner_lista.xml` | CREADO | Fila de la lista desplegable del Spinner |
| `app/src/main/res/layout/item_spinner_seleccion.xml` | CREADO | Elemento elegido con el Spinner cerrado |
| `app/src/main/res/layout/popup_pokemon.xml` | CREADO | Contenido de la ficha flotante (PopupWindow) |
| `app/src/main/res/menu/menu_principal.xml` | CREADO | Acción Recargar de la barra superior |
| `app/src/main/res/values/dimens.xml` | CREADO | Medidas del Spinner y de la ficha flotante |
| `app/src/main/res/values/strings.xml` | MODIFICADO | Textos de la interfaz |

> **Código verificable.** El código de este manual no se copia a mano: el generador lee cada archivo del proyecto al crear el documento y verifica que ninguna línea de los archivos de la tabla quede fuera.

---

## 2. Activar Material Design 3

**Material Design 3** (M3) es el sistema de diseño de Google: roles de color, escala tipográfica, formas, movimiento y especificación de cada componente. En vistas XML se implementa con la biblioteca **Material Components for Android** (`com.google.android.material:material`); según su guía «Getting started», los temas `Material3` existen desde la versión 1.5.0.

Activarlo requiere tres piezas: la **dependencia**, un **tema** que herede de `Theme.Material3.*` y una Activity que herede de **`AppCompatActivity`**.

`gradle/libs.versions.toml` · PLANTILLA · líneas 7–7 de 22

```toml
material = "1.14.0"
```

`gradle/libs.versions.toml` · PLANTILLA · líneas 16–16 de 22

```toml
material = { group = "com.google.android.material", name = "material", version.ref = "material" }
```

`app/build.gradle.kts` · PLANTILLA · líneas 35–43 de 43

```kotlin
dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
```

```bash
$ ./gradlew :app:dependencies --configuration debugRuntimeClasspath | grep "com.google.android.material"
\--- com.google.android.material:material:1.14.0
```

#### El tema

Un **tema** es un conjunto de atributos que se aplica a toda la app, a una Activity o a una jerarquía de vistas; un **estilo** se aplica a una sola vista (guía «Styles and themes» de Android). El tema se declara en `res/values/themes.xml` y se asigna con `android:theme` en el manifiesto.

`app/src/main/res/values/themes.xml` · PLANTILLA · completo, 9 líneas

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <!-- Base application theme. -->
    <style name="Base.Theme.P_spinner" parent="Theme.Material3.DayNight.NoActionBar">
        <!-- Customize your light theme here. -->
        <!-- <item name="colorPrimary">@color/my_light_primary</item> -->
    </style>

    <style name="Theme.P_spinner" parent="Base.Theme.P_spinner" />
</resources>
```

`app/src/main/res/values-night/themes.xml` · PLANTILLA · completo, 7 líneas

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <!-- Base application theme. -->
    <style name="Base.Theme.P_spinner" parent="Theme.Material3.DayNight.NoActionBar">
        <!-- Customize your dark theme here. -->
        <!-- <item name="colorPrimary">@color/my_dark_primary</item> -->
    </style>
</resources>
```

| Parte del nombre | Significado |
|---|---|
| `Theme.Material3` | Familia de temas M3. Desciende de `Base.V14.Theme.Material3.Light`, que declara `isMaterial3Theme=true`, los roles de color, la tipografía, las formas y el estilo por defecto de cada componente. |
| `DayNight` | En `values/` equivale a `Theme.Material3.Light` y en `values-night/` (recurso de la biblioteca) a `Theme.Material3.Dark`. |
| `NoActionBar` | Sin barra de acción del sistema; la pantalla dibuja su propia barra si la necesita. |

> **ThemeEnforcement.** Si el tema de la app no es Material, al inflar un componente Material la biblioteca lanza `IllegalArgumentException: The style on this component requires your app theme to be Theme.MaterialComponents (or a descendant)` (clase `ThemeEnforcement`).

#### AppCompatActivity y el inflador Material

El tema M3 declara `viewInflaterClass = com.google.android.material.theme.MaterialComponentsViewInflater`. `AppCompatActivity` usa esa clase al inflar el XML, y la clase **sustituye las etiquetas clásicas por su versión Material**:

| Etiqueta en el XML | Objeto que realmente se crea | Método del inflador |
|---|---|---|
| `<Button>` | `com.google.android.material.button.MaterialButton` | `createButton()` |
| `<CheckBox>` | `com.google.android.material.checkbox.MaterialCheckBox` | `createCheckBox()` |
| `<RadioButton>` | `com.google.android.material.radiobutton.MaterialRadioButton` | `createRadioButton()` |
| `<TextView>` | `com.google.android.material.textview.MaterialTextView` | `createTextView()` |
| `<AutoCompleteTextView>` | `com.google.android.material.textfield.MaterialAutoCompleteTextView` | `createAutoCompleteTextView()` |

---

## 3. Activar Material You (color dinámico)

**Material You** es el nombre con que se conoce la personalización de Android 12 basada en el **color dinámico**: según la documentación de Android, el sistema detecta los colores principales del fondo de pantalla (o usa el color elegido por el usuario), extrae un color fuente y genera con él paletas tonales que las apps pueden adoptar.

Se activa con `DynamicColors` en `onCreate()` de una subclase de `Application`, que se instancia una sola vez y antes que cualquier Activity. En esta práctica es `PokedexApp`:

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/PokedexApp.java` · CREADO · completo, 24 líneas

```java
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
```

La clase se registra en el manifiesto con `android:name=".PokedexApp"`; sin ese registro Android usaría la clase `Application` por defecto y el color dinámico nunca se activaría.

`app/src/main/AndroidManifest.xml` · MODIFICADO · completo, 34 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Permisos «normales»: Android los concede al instalar, sin preguntar -->
    <!-- INTERNET: abrir conexiones HTTP(S) hacia la API de WikiDex -->
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- ACCESS_NETWORK_STATE: consultar si hay red antes de hacer la petición -->
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <!-- android:name=".PokedexApp": clase Application que activa Material You -->
    <application
        android:name=".PokedexApp"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.P_spinner">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

#### Qué hace DynamicColors internamente

1. **Comprueba la disponibilidad** con `DynamicColors.isDynamicColorAvailable()`: `false` si el nivel de API es menor que 31; `true` en API 33 o superior; en API 31–32 consulta una lista de fabricantes y marcas compatibles.
2. **Registra un callback de ciclo de vida** (`ActivityLifecycleCallbacks`) y, en `onActivityPreCreated()` de cada Activity (antes de inflar su layout), aplica el overlay del atributo `dynamicColorThemeOverlay`: `ThemeOverlay.Material3.DynamicColors.Light` o `.Dark`.
3. **Reasigna los roles**: por ejemplo `colorPrimary` pasa de `m3_sys_color_light_primary` (`#6750A4`) a `m3_sys_color_dynamic_light_primary`.
4. **Enlaza con el sistema**: ese color apunta a `@android:color/system_accent1_600` en API 31–33 y a `@android:color/system_primary_light` en API 34 o superior; Android los regenera cuando el usuario cambia el fondo o el color.

<p align="center">
  <img src="docs/img/cadena_tema_m3.png" width="640" alt="Figura 3. Cadena verificada en Material Components 1.14.0: cómo obtiene su color un botón Filled (modo claro).">
  <br><em>Figura 3. Cadena verificada en Material Components 1.14.0: cómo obtiene su color un botón Filled (modo claro).</em>
</p>

| API de DynamicColors | Cuándo usarla |
|---|---|
| `applyToActivitiesIfAvailable(Application)` | Toda la app. |
| `applyToActivitiesIfAvailable(Application, DynamicColorsOptions)` | Toda la app con overlay propio, condición o aviso al aplicarse. |
| `applyToActivityIfAvailable(Activity)` | Una Activity; en su `onCreate()` antes de inflar vistas. |
| `wrapContextIfAvailable(Context)` | Un `Context` con color dinámico para inflar vistas concretas. |
| `isDynamicColorAvailable()` | Saber si el dispositivo lo admite. |

#### Prueba real: cambiar la paleta del sistema

La elección de «Fondo de pantalla y estilo» se guarda en la clave segura `theme_customization_overlay_packages`; escribirla con `adb` produce el mismo efecto. Se captura la app con la paleta original, se fuerza otra y se vuelve a capturar sin recompilar:

```bash
$ adb shell am force-stop mx.edu.tesoem.g7s12.p_spinner
$ adb shell am start -W -n mx.edu.tesoem.g7s12.p_spinner/.MainActivity
Starting: Intent { cmp=mx.edu.tesoem.g7s12.p_spinner/.MainActivity }
Status: ok
LaunchState: COLD
Activity: mx.edu.tesoem.g7s12.p_spinner/.MainActivity
TotalTime: 945
WaitTime: 972
Complete
$ adb exec-out screencap -p > manuales/capturas/material_you_base.png
$ PALETA='{"android.theme.customization.system_palette":"2E7D32","android.theme.customization.accent_color":"2E7D32","android.theme.customization.color_source":"preset","android.theme.customization.theme_style":"TONAL_SPOT"}'
$ adb shell settings put secure theme_customization_overlay_packages "'$PALETA'"
$ adb shell settings get secure theme_customization_overlay_packages
{"android.theme.customization.system_palette":"2E7D32","android.theme.customization.accent_color":"2E7D32","android.theme.customization.color_source":"preset","android.theme.customization.theme_style":"TONAL_SPOT"}
$ adb shell am force-stop mx.edu.tesoem.g7s12.p_spinner
$ adb shell am start -W -n mx.edu.tesoem.g7s12.p_spinner/.MainActivity
Starting: Intent { cmp=mx.edu.tesoem.g7s12.p_spinner/.MainActivity }
Status: ok
LaunchState: COLD
Activity: mx.edu.tesoem.g7s12.p_spinner/.MainActivity
TotalTime: 1046
WaitTime: 1051
Complete
$ adb exec-out screencap -p > manuales/capturas/material_you_2E7D32.png
$ adb shell settings delete secure theme_customization_overlay_packages
Deleted 1 rows
```

| Comando / parámetro | Significado |
|---|---|
| `PALETA='{…}'` | Variable con el JSON; las comillas simples protegen las comillas dobles internas. |
| `system_palette` / `accent_color` | Color fuente (hexadecimal sin `#`) del que se generan las paletas. |
| `color_source: preset` | Color elegido fijo, no extraído del fondo de pantalla. |
| `theme_style: TONAL_SPOT` | Estilo de generación de paletas (el predeterminado de Android). |
| `settings put\|get\|delete secure <clave>` | Escribe, lee o borra la clave; borrarla regresa a la paleta del fondo de pantalla. |
| `am force-stop` + `am start -W` | Reinicia la app en frío para que la Activity se cree con la nueva paleta. |
| `exec-out screencap -p > archivo.png` | Captura PNG de la pantalla guardada en el equipo anfitrión. |

<p align="center">
  <img src="docs/img/material_you_paletas.png" width="640" alt="Figura 4. Captura real, misma APK sin recompilar: izquierda, paleta del fondo del emulador; derecha, paleta generada desde #2E7D32.">
  <br><em>Figura 4. Captura real, misma APK sin recompilar: izquierda, paleta del fondo del emulador; derecha, paleta generada desde #2E7D32.</em>
</p>

---

## 4. Cómo se aplica Material 3 a las vistas y componentes

Un mismo atributo puede venir de varios lugares. La guía «Styles and themes» de Android fija esta precedencia, de mayor a menor: spans de texto, atributos asignados por código, atributos escritos en la vista, `style`, estilo por defecto del componente, tema y `android:textAppearance`.

| Mecanismo | Cómo se escribe | Efecto |
|---|---|---|
| Rol de color del tema | `?attr/colorPrimaryContainer` | Lee el valor del tema actual; cambia con modo oscuro y Material You. |
| Estilo por defecto | El tema define `materialButtonStyle`, `chipStyle`… | Se aplica cuando la etiqueta no trae `style`. |
| Estilo de la instancia | `style="@style/Widget.Material3.…"` | Solo esa vista; sus hijos no lo heredan. |
| Overlay del componente | `materialThemeOverlay` dentro del estilo | Redefine roles solo para ese componente (p. ej. `Widget.Material3.Button` → `ThemeOverlay.Material3.Button`). |
| Overlay de una vista | `android:theme="@style/ThemeOverlay…"` | Cambia el tema de la vista y de todos sus hijos (API 21+). |
| Escala tipográfica | `android:textAppearance="?attr/textAppearanceTitleMedium"` | 15 estilos: Display, Headline, Title, Body y Label en Large, Medium y Small. |
| Escala de formas | `app:shapeAppearanceOverlay` | Capa de forma sobre la forma por defecto del componente. |

#### Roles de color

Material 3 no asigna colores a los componentes sino **roles**; cada rol tiene su pareja **on** para el contenido que va encima, lo que garantiza contraste. `?attr/nombre` lee el valor del tema actual; `@color/nombre` es fijo y no cambia con el modo oscuro ni con Material You.

| Grupo | Atributos del tema | Uso típico |
|---|---|---|
| Primario | `colorPrimary`, `colorOnPrimary`, `colorPrimaryContainer`, `colorOnPrimaryContainer` | Acción principal y elementos activos. |
| Secundario | `colorSecondary`, `colorOnSecondary`, `colorSecondaryContainer`, `colorOnSecondaryContainer` | Elementos de menor énfasis. |
| Terciario | `colorTertiary`, `colorOnTertiary`, `colorTertiaryContainer`, `colorOnTertiaryContainer` | Acentos que contrastan. |
| Error | `colorError`, `colorOnError`, `colorErrorContainer`, `colorOnErrorContainer` | Estados de error. |
| Superficie | `colorSurface`, `colorOnSurface`, `colorSurfaceVariant`, `colorOnSurfaceVariant`, `colorSurfaceContainer` (Lowest, Low, High, Highest) | Fondos y texto normal. |
| Contorno y fondo | `colorOutline`, `colorOutlineVariant`, `android:colorBackground`, `colorOnBackground` | Bordes, divisores y fondo de ventana. |

#### Estilos por defecto del tema

Cada componente lee del tema un atributo de estilo por defecto. Para cambiar todas las instancias se sobrescribe ese atributo en el tema propio; para cambiar una sola se escribe `style` en la etiqueta.

| Atributo del tema | Estilo por defecto en Material 3 | Componente |
|---|---|---|
| `materialButtonStyle` | `Widget.Material3.Button` (Filled) | `Button` / `MaterialButton` |
| `checkboxStyle` | `Widget.Material3.CompoundButton.CheckBox` | `CheckBox` |
| `radioButtonStyle` | `Widget.Material3.CompoundButton.RadioButton` | `RadioButton` |
| `chipStyle` | `Widget.Material3.Chip.Assist` | `Chip` |
| `materialCardViewStyle` | `?attr/materialCardViewOutlinedStyle` → `Widget.Material3.CardView.Outlined` | `MaterialCardView` |
| `textInputStyle` | `?attr/textInputOutlinedStyle` → `Widget.Material3.TextInputLayout.OutlinedBox` | `TextInputLayout` |
| `toolbarStyle` | `Widget.Material3.Toolbar` | `MaterialToolbar` |
| `materialSwitchStyle` | `Widget.Material3.CompoundButton.MaterialSwitch` | `MaterialSwitch` |
| `linearProgressIndicatorStyle` | `Widget.Material3.LinearProgressIndicator` | `LinearProgressIndicator` |
| `snackbarStyle` | `Widget.Material3.Snackbar` | `Snackbar` |

---

## 5. Concepto: ¿qué es un Spinner?

Un **Spinner** es un control de selección que muestra **un solo valor a la vez** —el elegido— y, al tocarlo, despliega la lista completa de opciones para escoger otra. La guía oficial de Android lo resume así: «Spinners provide a quick way to select one value from a set». La referencia de la clase `android.widget.Spinner` lo describe como «A view that displays one child at a time and lets the user pick among them. The items in the Spinner come from the Adapter associated with this view».

> **Spinner = AdapterView + Adapter.** Un Spinner **no guarda datos**: solo los muestra. Los datos viven en una colección (aquí una `List<Pokemon>`) y un **adaptador** (`SpinnerAdapter`, por ejemplo `ArrayAdapter`) convierte cada elemento en una vista. Este patrón —AdapterView + Adapter— es el mismo de `ListView` y `GridView`.

#### Anatomía

| Parte | Qué es | En esta práctica |
|---|---|---|
| Vista cerrada | El elemento elegido, visible mientras la lista está cerrada. La crea `getView()` del adaptador. | `item_spinner_seleccion.xml`: «#0025  Pikachu». |
| Lista desplegable | Ventana con todas las opciones. Cada fila la crea `getDropDownView()`. | `item_spinner_lista.xml`: número, nombre y tipos. |
| Adaptador | Puente entre los datos y las vistas (`SpinnerAdapter`). Por defecto `ArrayAdapter` usa `toString()` de cada objeto. | `PokemonSpinnerAdapter extends ArrayAdapter<Pokemon>`. |
| Listener | `AdapterView.OnItemSelectedListener`: `onItemSelected()` y `onNothingSelected()`. | `MainActivity` abre la ficha del elegido. |
| Modo | `android:spinnerMode`: `dropdown` (lista anclada al Spinner) o `dialog` (lista en un diálogo). | `dropdown`. |

#### API principal

| Método / atributo | Uso |
|---|---|
| `setAdapter(SpinnerAdapter)` | Asigna el adaptador con los datos. |
| `setOnItemSelectedListener(listener)` | Registra quién recibe las selecciones. |
| `getSelectedItem()` / `getSelectedItemPosition()` | Objeto y posición elegidos. |
| `setSelection(int)` | Selecciona por código una posición (lo usa el buscador); si cambia, provoca `onItemSelected()`. |
| `ArrayAdapter.setDropDownViewResource(int)` | Layout de las filas de la lista cuando no se sobrescribe `getDropDownView()`. |
| `notifyDataSetChanged()` | Avisa al Spinner que los datos del adaptador cambiaron. |
| `android:popupBackground`, `android:dropDownWidth`, `android:dropDownVerticalOffset` | Fondo, ancho y desplazamiento vertical de la lista en modo `dropdown`. |
| `android:prompt` | Título de la lista en modo `dialog`. |

_Ejemplo (no incluido en el proyecto): Ejemplo (no incluido en el proyecto): Spinner mínimo con los layouts de la plataforma_

```java
Spinner spinner = findViewById(R.id.spinnerColores);
ArrayAdapter<CharSequence> adaptador = ArrayAdapter.createFromResource(
        this, R.array.colores, android.R.layout.simple_spinner_item);
adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
spinner.setAdapter(adaptador);
```

El ejemplo anterior es la forma mínima que muestra la guía oficial: un arreglo de textos en `strings.xml` y los layouts `simple_spinner_item` / `simple_spinner_dropdown_item` de la plataforma. Esta práctica usa un adaptador propio porque cada elemento es un objeto (`Pokemon`) y la lista muestra más de un dato por fila.

#### Casos de aplicación

La guía de Android sobre botones de opción da el criterio general: «Use radio buttons if the user needs to see all available options listed. If it's not necessary to show all options, use a spinner instead». El Spinner conviene cuando hay que elegir **un** valor de un conjunto y no hace falta ver todas las opciones a la vez, porque ocupa el espacio de una sola línea.

| Caso | Ejemplo | Por qué un Spinner |
|---|---|---|
| Formularios con catálogos | Estado de la República, carrera, semestre, tipo de sangre. | Lista conocida y cerrada; el formulario sigue compacto. |
| Configuración | Idioma, unidad de medida (km / mi), formato de fecha. | Un valor activo a la vez, que rara vez cambia. |
| Filtros y orden | «Ordenar por: nombre / precio / fecha», «Mostrar: todos / pendientes». | Cambia lo que muestra la pantalla sin abrir otra. |
| Catálogos dinámicos | Sucursales descargadas de un servidor, categorías de productos. | El adaptador se llena en tiempo de ejecución, como en esta práctica. |
| Catálogos grandes con búsqueda | Los 1025 Pokémon de la Pokédex Nacional. | El Spinner muestra la selección actual y un buscador evita recorrer la lista completa. |

| Si… | Mejor usar | Motivo |
|---|---|---|
| Hay pocas opciones (2 a 5) y el usuario debe verlas todas | `RadioGroup` o `ChipGroup` con `singleSelection` | Criterio de la guía de botones de opción: todas las opciones a la vista. |
| Se elige sí / no | `MaterialSwitch` o `CheckBox` | Es un valor booleano, no una lista. |
| Se pueden elegir varias opciones | `CheckBox` o Chips de filtro | El Spinner admite un solo valor. |
| Se quiere el aspecto de campo de texto Material con escritura y filtrado | Menú desplegable expuesto: `AutoCompleteTextView` dentro de `TextInputLayout` (estilo `Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu`) | Componente de Material Components; la documentación de Menus lo describe como un `AutoCompleteTextView` dentro de un `TextInputLayout`. |

> **Spinner y Material 3.** Material Components no incluye un estilo Material 3 para `Spinner`: en la biblioteca 1.14.0 no existe el atributo `spinnerStyle`; el Spinner recibe `spinnerStyle = Widget.AppCompat.Spinner` del tema `Base.V7.Theme.AppCompat.Light`, ancestro de `Theme.Material3.Light` (verificado con `scripts/verificar_material.sh buscar spinnerStyle` y en el AAR de AppCompat). Por eso esta práctica le da el aspecto M3 con un fondo propio construido con los **mismos roles y medidas** que la biblioteca usa para el campo Outlined y para los menús.

---

## 6. WikiDex como fuente de datos: la API de MediaWiki

**WikiDex** es una wiki: funciona con **MediaWiki**, el mismo software de Wikipedia, que publica una **API web** en `https://www.wikidex.net/api.php`. La API recibe parámetros en la URL y responde JSON, de modo que una app puede leer artículos sin descargar ni interpretar páginas HTML. Primero se comprueba qué software usa y bajo qué licencia publica su contenido:

```bash
$ curl -s "https://www.wikidex.net/api.php?action=query&meta=siteinfo&siprop=general|rightsinfo&format=json&formatversion=2" | jq "{sitio: .query.general.sitename, motor: .query.general.generator, licencia: .query.rightsinfo.text}"
{
  "sitio": "WikiDex",
  "motor": "MediaWiki 1.43.12",
  "licencia": "Creative Commons Reconocimiento-Compartir bajo la misma licencia 3.0 (Unported) (CC-BY-SA)"
}
```

| Comando / parámetro | Significado |
|---|---|
| `curl -s URL` | Hace una petición HTTP GET; `-s` (silent) oculta la barra de progreso. |
| `action=query&meta=siteinfo` | Consulta información del sitio; `siprop=general\|rightsinfo` pide datos generales y licencia. |
| `format=json&formatversion=2` | Respuesta en JSON con el formato moderno (arreglos en lugar de objetos indexados por id). |
| `jq "{…}"` | Procesador de JSON en terminal: construye un objeto solo con los campos que interesan. |

> **Licencia y atribución.** Los textos de WikiDex se publican bajo **CC BY-SA 3.0**: se pueden reutilizar citando la fuente. Por eso la app muestra en el pie «Datos e imágenes: WikiDex (wikidex.net) · textos bajo licencia CC BY-SA 3.0». Las imágenes y marcas de Pokémon pertenecen a sus titulares; la práctica las muestra con fines educativos, enlazadas desde WikiDex.

#### Petición 1: la lista de Pokémon (llena el Spinner)

El artículo «Lista de Pokémon» no contiene las tablas: **transcluye** (incrusta) diez páginas, una por generación. El parámetro `generator=templates` toma las páginas transcluidas de ese artículo y `prop=revisions` devuelve su contenido en **wikitexto**, todo en **una sola petición**. Si en el futuro WikiDex agrega otra generación, la app la recibirá sin cambiar código.

```bash
$ curl -s -G "https://www.wikidex.net/api.php" \
  -A "PSpinnerPokedex/1.0 (Android; practica escolar)" \
  --data-urlencode "action=query" \
  --data-urlencode "format=json" \
  --data-urlencode "formatversion=2" \
  --data-urlencode "generator=templates" \
  --data-urlencode "titles=Lista de Pokémon" \
  --data-urlencode "gtlnamespace=0" \
  --data-urlencode "gtllimit=50" \
  --data-urlencode "prop=revisions" \
  --data-urlencode "rvprop=content" \
  --data-urlencode "rvslots=main" \
  -o lista_pokemon.json
$ ls -lh lista_pokemon.json
-rw-r--r--. 1 moko moko 146K nov 25 16:38 lista_pokemon.json
$ jq -r '.query.pages[].title' lista_pokemon.json
Lista de Pokémon de la primera generación
Lista de Pokémon de la tercera generación
Lista de Pokémon de la segunda generación
Lista de Pokémon de la cuarta generación
Lista de Pokémon de la quinta generación
Lista de Pokémon de la sexta generación
Lista de Pokémon de la séptima generación
Lista de Pokémon de la octava generación
Lista de Pokémon de la novena generación
Lista de Pokémon de la décima generación
$ jq -r '.query.pages[] | select(.title | test("primera")) | .revisions[0].slots.main.content' lista_pokemon.json | grep -A4 '^| 0025'
| 0025
<noinclude>| {{I|Pikachu|HOME}}</noinclude>
| [[Pikachu]]
| {{t2|Eléctrico}}
| ピカチュウ
$ jq -r '.query.pages[] | select(.title | test("primera")) | .revisions[0].slots.main.content' lista_pokemon.json | grep -A10 'rowspan="2" | 0019'
| rowspan="2" | 0019
<noinclude>| {{I|Rattata|HOME}}</noinclude>
| [[Rattata]]
| {{t2|Normal}}
| コラッタ
|-
<noinclude>| {{I|Rattata de Alola|HOME}}</noinclude>
| [[Rattata de Alola]]
| {{t2|Siniestro}} {{t2|Normal}}
| アローラコラッタ
|-
```

| Parámetro | Significado |
|---|---|
| `-G` y `--data-urlencode "clave=valor"` | `curl` arma la URL de un GET con cada parámetro **codificado** (espacios, acentos y «\|» se convierten en `%XX`), como hace `URLEncoder.encode()` en Java. |
| `-A "PSpinnerPokedex/1.0 (…)"` | User-Agent: la política de la API de MediaWiki pide identificar al cliente con un nombre descriptivo. La app envía el mismo. |
| `generator=templates&titles=Lista de Pokémon` | Usa como páginas de trabajo las plantillas/páginas que transcluye «Lista de Pokémon». |
| `gtlnamespace=0&gtllimit=50` | Solo páginas de artículos (espacio de nombres 0) y hasta 50 resultados. |
| `prop=revisions&rvprop=content&rvslots=main` | Devuelve el contenido (wikitexto) de la revisión actual de cada página. |
| `-o lista_pokemon.json` | Guarda la respuesta en un archivo (146 KB) para examinarla con `jq`. |
| `jq -r '.query.pages[].title'` | Muestra el título de cada página recibida; `-r` imprime texto sin comillas. |
| `select(.title \| test("primera"))` | Filtra la página de la primera generación para ver su wikitexto. |
| `grep -A4 '^\| 0025'` | Muestra la fila que empieza con «\| 0025» y las 4 líneas siguientes. |

Cada Pokémon es una **fila** de una tabla en wikitexto: las filas se separan con `|-`, la celda del número es `| 0025` y la del nombre es un enlace `| [[Pikachu]]`; los tipos son plantillas `{{t2|Eléctrico}}`. Las **formas regionales** (como «Rattata de Alola») son filas sin número (el número se comparte con `rowspan="2"`), por lo que el analizador las descarta. `WikiDexCliente.extraerPokemon()` aplica tres expresiones regulares por fila:

| Constante | Expresión regular (Java) | Reconoce |
|---|---|---|
| `NUMERO` | `^\\|(?:[^\|\n]*\\|)?\s*(\d{4})\s*$` | `\| 0025` y `\| rowspan="2" \| 0019`; el grupo 1 es el número. |
| `NOMBRE` | `^\\|(?:[^\|\n\[]*\\|)?\s*\[\[([^\]\|]+)` | `\| [[Pikachu]]` y `\| rowspan="4" \| [[Castform]]`; el grupo 1 es el nombre. |
| `TIPO` | `\{\{t2\\|([^}\|]+)\}\}` | Cada `{{t2\|Tipo}}` de la fila. |

Con este análisis la app obtiene **1025** especies, el mismo total que declara WikiDex en el artículo («Actualmente existen un total de 1025 especies de Pokémon conocidas»).

#### Petición 2: la ficha del Pokémon elegido

WikiDex tiene instaladas las extensiones **TextExtracts** (`prop=extracts`: introducción del artículo en texto plano) y **PageImages** (`prop=pageimages`: imagen principal), comprobadas en `meta=siteinfo&siprop=extensions`. Con ellas una sola consulta trae todo lo que muestra la ficha:

```bash
$ curl -s -G "https://www.wikidex.net/api.php" \
  -A "PSpinnerPokedex/1.0 (Android; practica escolar)" \
  --data-urlencode "action=query" \
  --data-urlencode "format=json" \
  --data-urlencode "formatversion=2" \
  --data-urlencode "redirects=1" \
  --data-urlencode "prop=extracts|pageimages|info" \
  --data-urlencode "exintro=1" \
  --data-urlencode "explaintext=1" \
  --data-urlencode "exsentences=4" \
  --data-urlencode "piprop=thumbnail" \
  --data-urlencode "pithumbsize=480" \
  --data-urlencode "inprop=url" \
  --data-urlencode "titles=Pikachu" \
  | jq ".query.pages[0] | {title, extract, imagen: .thumbnail.source, fullurl}"
{
  "title": "Pikachu",
  "extract": "Pikachu (ピカチュウ Pikachu en japonés) es un Pokémon de tipo Eléctrico introducido en la primera generación. Es el Pokémon más conocido de la historia, mayormente por ser el acompañante del protagonista del anime, Ash Ketchum, y la mascota representante de la franquicia Pokémon. Es el Pokémon inicial que usan los entrenadores que empiezan su aventura en la región de Kanto en Pokémon Amarillo y Pokémon: Let's Go, Pikachu!. A partir de la segunda generación es la evolución de Pichu.",
  "imagen": "https://images.wikidexcdn.net/mwuploads/wikidex/thumb/7/77/latest/20150621181250/Pikachu.png/480px-Pikachu.png",
  "fullurl": "https://www.wikidex.net/wiki/Pikachu"
}
$ curl -s -o /dev/null -w "HTTP %{http_code}  %{content_type}  %{size_download} bytes\n" \
  -A "PSpinnerPokedex/1.0 (Android; practica escolar)" \
  "$(curl -s -G "https://www.wikidex.net/api.php" --data-urlencode "action=query" --data-urlencode "format=json" --data-urlencode "formatversion=2" --data-urlencode "prop=pageimages" --data-urlencode "piprop=thumbnail" --data-urlencode "pithumbsize=480" --data-urlencode "titles=Pikachu" | jq -r ".query.pages[0].thumbnail.source")"
HTTP 200  image/png  106629 bytes
```

| Parámetro | Significado |
|---|---|
| `redirects=1` | Sigue redirecciones si el título escrito redirige a otro artículo. |
| `prop=extracts\|pageimages\|info` | Tres módulos en una consulta: extracto, imagen e información de la página. |
| `exintro=1&explaintext=1&exsentences=4` | Solo la introducción, en texto plano (sin HTML), limitada a 4 oraciones. |
| `piprop=thumbnail&pithumbsize=480` | Miniatura de la imagen principal de 480 px de ancho. |
| `inprop=url` | Agrega `fullurl`, la dirección del artículo (botón «Ver en WikiDex»). |
| `curl -o /dev/null -w "HTTP %{http_code} …"` | Descarga la imagen descartando su contenido y muestra solo el código HTTP, el tipo y el tamaño: comprueba que el servidor de imágenes responde. |
| `"$(…)"` | Sustitución de comandos: la URL de la imagen se obtiene con otra consulta y se pasa como argumento. |

---

## 7. Modelo de datos: Pokemon y DetallePokemon

Las clases de **modelo** representan los datos sin depender de la interfaz. Ambas son **inmutables** (campos `final`, sin métodos `set`): una vez creadas no cambian, lo que las hace seguras para pasar entre el hilo de fondo y el hilo principal.

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/Pokemon.java` · CREADO · completo, 59 líneas

```java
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
```

| Miembro | Explicación |
|---|---|
| `Collections.unmodifiableList(new ArrayList<>(tipos))` | Copia defensiva: nadie puede modificar los tipos desde fuera. |
| `marcador(String)` / `esMarcador()` | Elemento especial «Selecciona un Pokémon» (número 0) para la posición 0 del Spinner. |
| `getNumeroFormateado()` | `String.format(Locale.ROOT, "#%04d", numero)`: cuatro dígitos con ceros a la izquierda (#0025). `Locale.ROOT` evita que la configuración regional cambie los dígitos. |
| `toString()` | Devuelve el nombre: `ArrayAdapter` y los servicios de accesibilidad lo usan como texto del elemento. |

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/DetallePokemon.java` · CREADO · completo, 37 líneas

```java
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
```

---

## 8. Acceso a Internet: permisos, hilos y WikiDexCliente

Para usar la red, la guía «Connect to the network» de Android indica que el manifiesto debe declarar `INTERNET` y `ACCESS_NETWORK_STATE`, y aclara que ambos son permisos **normales**: «they're granted at install time and don't need to be requested at runtime». El manifiesto completo se mostró en el paso «Activar Material You»; estas son las líneas que agrega la práctica:

`app/src/main/AndroidManifest.xml` · MODIFICADO · líneas 5–9 de 34

```xml
    <!-- Permisos «normales»: Android los concede al instalar, sin preguntar -->
    <!-- INTERNET: abrir conexiones HTTP(S) hacia la API de WikiDex -->
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- ACCESS_NETWORK_STATE: consultar si hay red antes de hacer la petición -->
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

> **La red nunca en el hilo principal.** «By default, Android requires you to perform network operations on a thread other than the main UI thread. If you try to perform network operations on the main thread, a NetworkOnMainThreadException is thrown.» (guía «Connect to the network»). El hilo principal dibuja la interfaz y atiende los toques; si esperara a la red, la app se congelaría.

#### Cómo trabaja WikiDexCliente

1. `ejecutar(tarea, respuesta)` envía la tarea a un `ExecutorService` de 2 hilos (`Executors.newFixedThreadPool(2)`): la red se usa fuera del hilo principal.
2. La tarea abre la conexión con `HttpURLConnection` (tiempos de espera de 15 s y el User-Agent de la app), verifica el código HTTP 200 y lee el cuerpo como texto UTF-8.
3. El texto se interpreta con `org.json` (`JSONObject`, `JSONArray`), incluido en Android: no hace falta otra dependencia.
4. El resultado (o la excepción) se publica en el hilo principal con `Handler(Looper.getMainLooper()).post(…)`, y allí se llama a `Respuesta.exito()` o `Respuesta.error()`, que sí pueden tocar las vistas.
5. `cerrar()` (desde `onDestroy()`) detiene los hilos con `shutdownNow()` y borra los mensajes pendientes del `Handler`: ninguna respuesta tardía llega a una Activity destruida.

<details>
<summary><code>app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/WikiDexCliente.java</code> · CREADO · completo, 235 líneas</summary>

```java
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
```

</details>

| Elemento | Explicación |
|---|---|
| `interface Respuesta<T>` | Callback genérico: `exito(T)` recibe una lista, un `DetallePokemon` o un `Bitmap` según la petición. |
| `TreeMap<Integer, Pokemon>` | Ordena por número y evita duplicados aunque las páginas lleguen en otro orden (la API devolvió la tercera generación antes que la segunda). |
| `optJSONArray("revisions")` | Devuelve `null` en lugar de lanzar excepción si una página no tiene contenido. |
| `URI.create(url).toURL()` | Convierte el texto en `URL` validando su sintaxis. |
| `URLEncoder.encode(valor, "UTF-8")` | Codifica los parámetros: «Nidoran♀» → `Nidoran%E2%99%80`, «Lista de Pokémon» → `Lista+de+Pok%C3%A9mon`. |
| `BitmapFactory.decodeStream()` | Convierte los bytes PNG de la imagen en un `Bitmap` para `ImageView`. |
| `try (…) { } finally { disconnect(); }` | «try-with-resources» cierra el flujo automáticamente; `disconnect()` libera la conexión. |

---

## 9. El adaptador del Spinner y sus layouts

El Spinner pide al adaptador **dos vistas distintas**: la del elemento elegido (Spinner cerrado) y la de cada fila de la lista. Cada una tiene su layout.

`app/src/main/res/layout/item_spinner_seleccion.xml` · CREADO · completo, 17 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  item_spinner_seleccion.xml — Elemento elegido, visible con el Spinner cerrado.
  Lo infla PokemonSpinnerAdapter.getView(). El contorno y la flecha los dibuja
  el fondo del Spinner (@drawable/bg_spinner_outlined); aquí va el texto con su
  espacio interior: 16 dp a la izquierda y 48 dp a la derecha (la flecha).
-->
<TextView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/textoSeleccion"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:ellipsize="end"
    android:maxLines="1"
    android:paddingStart="16dp"
    android:paddingEnd="48dp"
    android:textAppearance="?attr/textAppearanceBodyLarge"
    android:textColor="?attr/colorOnSurface" />
```

El texto usa `textAppearanceBodyLarge` y `colorOnSurface`. Los rellenos de 16 dp (izquierda) y 48 dp (derecha) están **aquí** y no en el fondo del Spinner: si el fondo tuviera padding, `AppCompatSpinner` lo restaría al ancho de la lista desplegable y la desplazaría.

`app/src/main/res/layout/item_spinner_lista.xml` · CREADO · completo, 47 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  item_spinner_lista.xml — Fila de la lista desplegable del Spinner.
  La infla PokemonSpinnerAdapter.getDropDownView(): número, nombre y tipos.
  ?attr/selectableItemBackground dibuja la onda (ripple) del tema al tocar la fila.
-->
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="?attr/selectableItemBackground"
    android:gravity="center_vertical"
    android:minHeight="56dp"
    android:orientation="horizontal"
    android:paddingHorizontal="16dp"
    android:paddingVertical="8dp">

    <!-- Número nacional (#0025) con el rol primario -->
    <TextView
        android:id="@+id/textoNumeroFila"
        android:layout_width="64dp"
        android:layout_height="wrap_content"
        android:textAppearance="?attr/textAppearanceLabelLarge"
        android:textColor="?attr/colorPrimary" />

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:orientation="vertical">

        <!-- Nombre del Pokémon -->
        <TextView
            android:id="@+id/textoNombreFila"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textAppearance="?attr/textAppearanceBodyLarge"
            android:textColor="?attr/colorOnSurface" />

        <!-- Tipos: texto secundario -->
        <TextView
            android:id="@+id/textoTiposFila"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textAppearance="?attr/textAppearanceBodySmall"
            android:textColor="?attr/colorOnSurfaceVariant" />
    </LinearLayout>
</LinearLayout>
```

Cada fila mide al menos 56 dp de alto (`minHeight`), cómodo para el dedo. `?attr/selectableItemBackground` dibuja la onda («ripple») del tema al tocarla. El número usa `colorPrimary`, el nombre `colorOnSurface` y los tipos `colorOnSurfaceVariant` (texto secundario).

<details>
<summary><code>app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/PokemonSpinnerAdapter.java</code> · CREADO · completo, 111 líneas</summary>

```java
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
```

</details>

| Técnica | Explicación |
|---|---|
| Reciclado de vistas (`vistaReciclada`) | La lista solo crea las filas visibles; al desplazarse reutiliza las que salen de pantalla. Inflar 1025 filas sería lento y gastaría memoria. |
| Patrón ViewHolder (`FilaHolder` + `setTag`) | Guarda las referencias de las vistas de una fila para no repetir `findViewById()` cada vez que se recicla. |
| `MaterialColors.getColor(vista, attr)` | Lee un rol de color **del tema actual** desde Java: el marcador usa `colorOnSurfaceVariant` (como un texto de sugerencia) y los Pokémon `colorOnSurface`. Así no se escribe ningún color fijo. |
| `isEnabled(posicion)` / `areAllItemsEnabled()` | La posición 0 (marcador) queda deshabilitada: aparece en la lista pero no se puede elegir. |
| `super(contexto, R.layout.item_spinner_seleccion, pokemon)` | `ArrayAdapter` guarda la **misma** lista: los cambios de la Activity se reflejan con `notifyDataSetChanged()`. |

---

## 10. Aspecto Material 3 del Spinner y de la ficha

Como no existe un estilo M3 para `Spinner`, su fondo se construye con los **mismos valores** que Material Components 1.14.0 usa para el campo de texto Outlined, los menús y los diálogos. En la biblioteca esos valores son «macros» y dimensiones cuyos nombres empiezan con `m3_comp_outlined_text_field_` (campo Outlined), `m3_comp_menu_` (menú) y `m3_comp_dialog_` (diálogo); la tabla muestra solo la parte final del nombre:

| Componente | Valor (final del nombre) | Resuelve a | Uso en la práctica |
|---|---|---|---|
| Campo Outlined | `outline_color` | `?attr/colorOutline` | Contorno normal del Spinner (`borde_spinner.xml`). |
| Campo Outlined | `focus_outline_color` | `?attr/colorPrimary` | Contorno al presionar el Spinner. |
| Campo Outlined | `outline_width`, `focus_outline_width` | 1 dp y 2 dp | Grosor del contorno normal y presionado. |
| Campo Outlined | `disabled_outline_color` | `?attr/colorOnSurface` (al 12 %) | Contorno deshabilitado mientras carga la lista. |
| Campo Outlined | `container_shape` | `shapeAppearanceCornerExtraSmall` (4 dp) | Esquinas del Spinner. |
| Menú | `container_color` (vía `?attr/popupMenuBackground`) | `?attr/colorSurfaceContainer`; esquinas de 4 dp | Fondo de la lista desplegable. |
| Diálogo | `container_color`, `container_shape` | `?attr/colorSurfaceContainerHigh`; `shapeAppearanceCornerExtraLarge` (28 dp) | Fondo de la ficha flotante (`bg_ficha_flotante.xml`). |

```bash
$ scripts/verificar_material.sh buscar 'name="m3_comp_outlined_text_field_' | grep -E 'focus_outline_color|"m3_comp_outlined_text_field_outline_color|outline_width|disabled_outline_color|container_shape' | sed 's|.*values.xml:[0-9]*: *||'
<dimen name="m3_comp_outlined_text_field_focus_outline_width">2dp</dimen>
<dimen name="m3_comp_outlined_text_field_outline_width">1dp</dimen>
<macro name="m3_comp_outlined_text_field_container_shape">?attr/shapeAppearanceCornerExtraSmall</macro>
<macro name="m3_comp_outlined_text_field_disabled_outline_color">?attr/colorOnSurface</macro>
<macro name="m3_comp_outlined_text_field_focus_outline_color">?attr/colorPrimary</macro>
<macro name="m3_comp_outlined_text_field_outline_color">?attr/colorOutline</macro>
$ scripts/verificar_material.sh buscar 'name="m3_comp_menu_container_color"' | sed 's|.*values.xml:[0-9]*: *||'
<macro name="m3_comp_menu_container_color">?attr/colorSurfaceContainer</macro>
$ scripts/verificar_material.sh buscar 'name="m3_comp_dialog_container_' | sed 's|.*values.xml:[0-9]*: *||'
<macro name="m3_comp_dialog_container_color">?attr/colorSurfaceContainerHigh</macro>
<macro name="m3_comp_dialog_container_shape">?attr/shapeAppearanceCornerExtraLarge</macro>
$ scripts/verificar_material.sh buscar 'name="spinnerStyle"' | wc -l
0
```

`app/src/main/res/color/borde_spinner.xml` · CREADO · completo, 14 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  borde_spinner.xml — Color del contorno del Spinner según su estado.
  Mismos roles que el campo de texto Outlined de Material 3 (m3_textfield_stroke_color):
  deshabilitado = colorOnSurface al 12 %; normal = colorOutline.
  Android evalúa los <item> de arriba hacia abajo y usa el primero que coincide.
-->
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:alpha="0.12"
        android:color="?attr/colorOnSurface"
        android:state_enabled="false" />
    <item android:color="?attr/colorOutline" />
</selector>
```

Un **color state list** (`res/color/`) es un color que depende del estado de la vista. Cada `<item>` puede llevar un rol `?attr/…` y una opacidad `android:alpha`; Android usa el primero cuyo estado coincide.

`app/src/main/res/drawable/bg_spinner_outlined.xml` · CREADO · completo, 48 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  bg_spinner_outlined.xml — Fondo del Spinner con el aspecto del campo «Outlined»
  de Material 3: esquinas de 4 dp (forma ExtraSmall), contorno de 1 dp con
  colorOutline y, al presionarlo, contorno de 2 dp con colorPrimary. La flecha se
  dibuja como segunda capa a la derecha.
  Sin <padding>: el espacio interior lo pone item_spinner_seleccion.xml; así el
  Spinner no tiene padding y la lista desplegable (dropDownWidth="match_parent")
  mide lo mismo que el Spinner.
-->
<selector xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Presionado: contorno de 2 dp con el rol primario -->
    <item android:state_pressed="true">
        <layer-list>
            <item>
                <shape android:shape="rectangle">
                    <corners android:radius="4dp" />
                    <stroke
                        android:width="2dp"
                        android:color="?attr/colorPrimary" />
                </shape>
            </item>
            <item
                android:drawable="@drawable/ic_arrow_drop_down"
                android:end="12dp"
                android:gravity="end|center_vertical" />
        </layer-list>
    </item>

    <!-- Normal o deshabilitado: el color lo decide @color/borde_spinner -->
    <item>
        <layer-list>
            <item>
                <shape android:shape="rectangle">
                    <corners android:radius="4dp" />
                    <stroke
                        android:width="1dp"
                        android:color="@color/borde_spinner" />
                </shape>
            </item>
            <item
                android:drawable="@drawable/ic_arrow_drop_down"
                android:end="12dp"
                android:gravity="end|center_vertical" />
        </layer-list>
    </item>
</selector>
```

| Elemento del drawable | Explicación |
|---|---|
| `<selector>` | Elige un dibujo según el estado: presionado (`state_pressed`) o cualquier otro. |
| `<layer-list>` | Apila capas: primero el rectángulo, encima la flecha. |
| `<shape>` con `<corners>` y `<stroke>` | Rectángulo redondeado sin relleno, solo contorno. |
| `android:gravity="end\|center_vertical"` + `android:end="12dp"` | La flecha se ancla a la derecha, centrada en vertical y a 12 dp del borde. |

`app/src/main/res/drawable/ic_arrow_drop_down.xml` · CREADO · completo, 14 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  Icono «arrow_drop_down»: la flecha del Spinner.
  Material Icons (licencia Apache 2.0). Color: rol del tema, nunca un color fijo.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?attr/colorOnSurfaceVariant"
        android:pathData="M7,10l5,5 5,-5z" />
</vector>
```

`app/src/main/res/drawable/bg_ficha_flotante.xml` · CREADO · completo, 13 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  bg_ficha_flotante.xml — Fondo de la ventana flotante (PopupWindow) con la ficha
  del Pokémon. Usa los mismos valores que el contenedor de un diálogo Material 3:
  color colorSurfaceContainerHigh y esquinas de 28 dp (forma ExtraLarge).
  La forma del fondo también define el contorno de la ventana: con setElevation()
  Android dibuja la sombra siguiendo estas esquinas redondeadas.
-->
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="?attr/colorSurfaceContainerHigh" />
    <corners android:radius="28dp" />
</shape>
```

`app/src/main/res/values/dimens.xml` · CREADO · completo, 17 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- dimens.xml — Medidas reutilizables de la pantalla y de la ficha flotante. -->
<resources>
    <!-- Margen de la pantalla y separación entre bloques -->
    <dimen name="margen_pantalla">16dp</dimen>

    <!-- Altura del Spinner: la misma que un campo de texto de Material 3 -->
    <dimen name="alto_spinner">56dp</dimen>
    <!-- Separación entre el Spinner y su lista desplegable -->
    <dimen name="separacion_lista_spinner">4dp</dimen>

    <!-- Ficha flotante: margen lateral, ancho máximo (tabletas) y elevación -->
    <dimen name="margen_ficha">24dp</dimen>
    <dimen name="ancho_maximo_ficha">480dp</dimen>
    <dimen name="elevacion_ficha">6dp</dimen>
    <dimen name="tamano_imagen_ficha">112dp</dimen>
</resources>
```

---

## 11. Estructura de la pantalla (activity_main.xml)

La raíz es un `LinearLayout` vertical con tres hijos: la barra superior (fija), un `NestedScrollView` con `layout_weight="1"` que ocupa el espacio restante y permite desplazar el contenido cuando aparece el teclado, y el pie con los créditos (también fijo). El pie (sección 5) se incluye aquí porque es texto estático: muestra la **atribución** que exige la licencia CC BY-SA 3.0 de los textos de WikiDex.

<p align="center">
  <img src="docs/img/s05_creditos.png" width="640" alt="Figura 5. Captura real: pie con la atribución a WikiDex (sección 5).">
  <br><em>Figura 5. Captura real: pie con la atribución a WikiDex (sección 5).</em>
</p>

El inicio de `activity_main.xml` declara la raíz y los contenedores generales; cada sección marcada con un comentario `<!-- ===== -->` se explica en su propio paso.

`app/src/main/res/layout/activity_main.xml` · MODIFICADO · líneas 1–16 de 192

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  activity_main.xml — Pantalla principal: Pokédex con un Spinner llenado desde
  WikiDex. Raíz: LinearLayout vertical con la barra superior, un contenido
  desplazable (NestedScrollView) y el pie con los créditos. Cada sección marcada
  corresponde a un método configurarX() de MainActivity.java.
-->
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    tools:context=".MainActivity">

```

`app/src/main/res/layout/activity_main.xml` · MODIFICADO · líneas 179–192 de 192

```xml
    <!-- =========================================================
         5. PIE: CRÉDITOS DE WIKIDEX
         ========================================================= -->
    <!-- Atribución que pide la licencia CC BY-SA 3.0 de los textos de WikiDex -->
    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center"
        android:padding="12dp"
        android:text="@string/creditos_wikidex"
        android:textAppearance="?attr/textAppearanceBodySmall"
        android:textColor="?attr/colorOnSurfaceVariant" />

</LinearLayout>
```

<p align="center">
  <img src="docs/img/pantalla_completa.png" width="250" alt="Figura 6. Captura real: pantalla completa tras buscar «Pikachu» y cerrar su ficha.">
  <br><em>Figura 6. Captura real: pantalla completa tras buscar «Pikachu» y cerrar su ficha.</em>
</p>

---

## 12. BARRA SUPERIOR

Como el tema es `NoActionBar`, la pantalla dibuja su propia barra con `MaterialToolbar` (estilo por defecto `toolbarStyle` → `Widget.Material3.Toolbar`). `app:title` y `app:subtitle` muestran el título y el total de Pokémon cargados; el subtítulo cambia desde Java con un recurso **plurals** (`getQuantityString`), que elige la forma singular o plural según la cantidad. `app:menu` infla `menu_principal.xml` con la acción **Recargar**; su listener vuelve a llamar a `cargarPokedex()`.

`app/src/main/res/layout/activity_main.xml` · MODIFICADO · líneas 17–39 de 192

```xml
    <!-- =========================================================
         1. BARRA SUPERIOR
         ========================================================= -->
    <!-- MaterialToolbar: título, subtítulo con el total y acción «Recargar» -->
    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/barraSuperior"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:menu="@menu/menu_principal"
        app:subtitle="@string/subtitulo_cargando"
        app:title="@string/titulo_pokedex" />

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/margen_pantalla">

```

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 134–145 de 480

```java
    // ------------------------------------------------------------------ Barra superior
    private void configurarBarraSuperior() {
        // La acción del menú (app:menu) vuelve a descargar la lista
        barraSuperior.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.accion_recargar) {
                cargarPokedex();
                return true;
            }
            return false;
        });
    }

```

<p align="center">
  <img src="docs/img/s01_barra_superior.png" width="460" alt="Figura 7. Captura real: MaterialToolbar con el total de Pokémon cargados y la acción Recargar.">
  <br><em>Figura 7. Captura real: MaterialToolbar con el total de Pokémon cargados y la acción Recargar.</em>
</p>

---

## 13. BUSCADOR

El buscador combina un **campo de texto Material 3** y un botón. `TextInputLayout` sin `style` recibe del tema `textInputStyle` → `Widget.Material3.TextInputLayout.OutlinedBox` (contorno `colorOutline` de 1 dp, que pasa a `colorPrimary` de 2 dp al enfocarse). `app:startIconDrawable` muestra la lupa, `app:endIconMode="clear_text"` agrega el botón para borrar, `app:helperText` da la ayuda y `setError()` muestra el error con el rol `colorError`.

| Atributo / método | Efecto en la búsqueda |
|---|---|
| `android:imeOptions="actionSearch"` | La tecla de acción del teclado muestra una lupa; `setOnEditorActionListener` recibe `IME_ACTION_SEARCH` y ejecuta la misma búsqueda que el botón. |
| `android:inputType="text\|textNoSuggestions"` | Teclado de texto sin sugerencias ni autocorrección (los nombres de Pokémon no están en el diccionario). |
| `TextWatcher.onTextChanged()` | Al escribir de nuevo se borra el error y se restablece el texto de ayuda. |
| `normalizar()` | Quita acentos (`Normalizer` NFD + `\p{M}`), pasa a minúsculas y deja solo letras y dígitos: «Flabébé» → «flabebe», «Mr. Mime» → «mrmime». |
| `coincide()` | Si la consulta tiene solo dígitos compara con el número nacional («025» = 25); si no, busca la consulta **dentro** del nombre normalizado (coincidencia parcial). |
| Búsqueda repetida | Avanza a la siguiente coincidencia posterior a la selección actual y vuelve a la primera al llegar al final; el texto de ayuda indica «Coincidencia N de M». |
| `seleccionarYMostrar()` | Llama a `setSelection()` del Spinner, que provoca `onItemSelected()` y abre la ficha; si la coincidencia ya estaba seleccionada abre la ficha directamente. |

El botón no lleva `style`: el tema aplica `materialButtonStyle` → `Widget.Material3.Button` (Filled, el de mayor énfasis, porque es la acción principal). `android:insetTop` e `insetBottom` en `0dp` quitan los 6 dp de margen interno que el estilo reserva arriba y abajo, de modo que el botón mide 56 dp como la caja del campo. Empieza deshabilitado (`android:enabled="false"`) y se habilita cuando la lista termina de cargar.

`app/src/main/res/layout/activity_main.xml` · MODIFICADO · líneas 40–83 de 192

```xml
            <!-- =========================================================
                 2. BUSCADOR
                 ========================================================= -->
            <!-- Campo Outlined (estilo por defecto: textInputStyle) + botón Filled -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:baselineAligned="false"
                android:orientation="horizontal">

                <com.google.android.material.textfield.TextInputLayout
                    android:id="@+id/campoBusqueda"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:hint="@string/hint_busqueda"
                    app:endIconMode="clear_text"
                    app:helperText="@string/ayuda_busqueda"
                    app:startIconDrawable="@drawable/ic_search">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/textoBusqueda"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:imeOptions="actionSearch"
                        android:inputType="text|textNoSuggestions"
                        android:maxLines="1" />
                </com.google.android.material.textfield.TextInputLayout>

                <!-- Sin style: el tema aplica Widget.Material3.Button (Filled).
                     insetTop/insetBottom = 0: mide 56 dp, como la caja del campo -->
                <Button
                    android:id="@+id/botonBuscar"
                    android:layout_width="wrap_content"
                    android:layout_height="56dp"
                    android:layout_marginStart="8dp"
                    android:layout_marginTop="8dp"
                    android:enabled="false"
                    android:insetTop="0dp"
                    android:insetBottom="0dp"
                    android:text="@string/accion_buscar"
                    app:icon="@drawable/ic_search" />
            </LinearLayout>

```

<details>
<summary><code>app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java</code> · MODIFICADO · líneas 146–230 de 480</summary>

```java
    // ------------------------------------------------------------------ Buscador
    private void configurarBuscador() {
        botonBuscar.setOnClickListener(v -> buscarPokemon());

        // La tecla «Buscar» del teclado (imeOptions="actionSearch") equivale al botón
        textoBusqueda.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscarPokemon();
                return true;
            }
            return false;
        });

        // Al escribir de nuevo se borran el error y el contador anteriores
        textoBusqueda.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int c, int d) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int a, int c) {
                campoBusqueda.setError(null);
                campoBusqueda.setHelperText(getString(R.string.ayuda_busqueda));
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /**
     * Busca por nombre (completo o parcial, sin distinguir mayúsculas ni acentos)
     * o por número. Selecciona la coincidencia en el Spinner y abre su ficha. Si
     * se vuelve a pulsar Buscar con el mismo texto, avanza a la siguiente
     * coincidencia (de forma cíclica).
     */
    private void buscarPokemon() {
        Editable editable = textoBusqueda.getText();
        String escrito = editable != null ? editable.toString().trim() : "";
        String consulta = normalizar(escrito);
        if (consulta.isEmpty()) {
            campoBusqueda.setError(getString(R.string.error_busqueda_vacia));
            return;
        }

        // Posiciones del Spinner que coinciden (la 0 es el marcador y se omite)
        List<Integer> coincidencias = new ArrayList<>();
        for (int i = 1; i < pokedex.size(); i++) {
            if (coincide(pokedex.get(i), consulta)) {
                coincidencias.add(i);
            }
        }
        if (coincidencias.isEmpty()) {
            campoBusqueda.setError(
                    getString(R.string.error_sin_coincidencias, escrito));
            return;
        }

        // Primera coincidencia posterior a la selección actual; si no hay, la primera
        int actual = spinnerPokemon.getSelectedItemPosition();
        int indice = 0;
        for (int k = 0; k < coincidencias.size(); k++) {
            if (coincidencias.get(k) > actual) {
                indice = k;
                break;
            }
        }

        campoBusqueda.setError(null);
        campoBusqueda.setHelperText(getString(R.string.ayuda_coincidencia,
                indice + 1, coincidencias.size()));
        ocultarTeclado();
        seleccionarYMostrar(coincidencias.get(indice));
    }

    /** Solo dígitos: compara con el número; si no, busca el texto en el nombre. */
    private static boolean coincide(Pokemon pokemon, String consulta) {
        if (consulta.matches("\\d+")) {
            String sinCeros = consulta.replaceFirst("^0+(?!$)", ""); // «025» → «25»
            return String.valueOf(pokemon.getNumero()).equals(sinCeros);
        }
        return normalizar(pokemon.getNombre()).contains(consulta);
    }

```

</details>

<p align="center">
  <img src="docs/img/s02_buscador.png" width="460" alt="Figura 8. Captura real: arriba, búsqueda con coincidencia («Coincidencia 1 de 1»); abajo, búsqueda sin coincidencias con el error del TextInputLayout.">
  <br><em>Figura 8. Captura real: arriba, búsqueda con coincidencia («Coincidencia 1 de 1»); abajo, búsqueda sin coincidencias con el error del TextInputLayout.</em>
</p>

---

## 14. SPINNER DE LA POKÉDEX

El Spinner va dentro de una `MaterialCardView` (sin `style`, el tema aplica `Widget.Material3.CardView.Outlined`). Al inflarse con `AppCompatActivity`, la etiqueta `<Spinner>` se convierte en `AppCompatSpinner` (método `createSpinner()` de `AppCompatViewInflater`, verificado en el AAR de AppCompat 1.6.1).

| Atributo | Valor | Por qué |
|---|---|---|
| `android:spinnerMode` | `dropdown` | La lista se abre anclada al Spinner. La alternativa `dialog` la muestra en un diálogo centrado (con título `android:prompt`). |
| `android:background` | `@drawable/bg_spinner_outlined` | Contorno y flecha con el aspecto del campo Outlined de M3 (reemplaza `abc_spinner_mtrl_am_alpha` de `Widget.AppCompat.Spinner`). |
| `android:popupBackground` | `?attr/popupMenuBackground` | El fondo de menú del tema M3: `?attr/colorSurfaceContainer`, esquinas de 4 dp y 8 dp de relleno vertical. |
| `android:dropDownWidth` | `match_parent` | La lista mide lo mismo que el Spinner (el estilo AppCompat usa `wrap_content`). |
| `app:overlapAnchor` | `false` | La lista se abre **debajo** del Spinner; `Widget.AppCompat.Spinner` declara `overlapAnchor=true` y la superpone. |
| `android:layout_height` | `@dimen/alto_spinner` (56 dp) | Misma altura que un campo de texto de M3: el Spinner y el buscador se ven del mismo sistema. |
| `android:enabled` | `false` | Hasta que la lista llega de WikiDex el Spinner no se puede abrir; el contorno usa el estado deshabilitado de `borde_spinner.xml`. |

#### Flujo de selección

1. `configurarSpinner()` agrega a la lista el **marcador** «Selecciona un Pokémon» en la posición 0, crea el adaptador y registra la Activity como `OnItemSelectedListener`.
2. Al asignar el adaptador, el Spinner selecciona la posición 0 y llama a `onItemSelected(…, 0, …)`; como es el marcador, no se abre ninguna ficha.
3. Cuando el usuario elige otro elemento (o el buscador llama a `setSelection()`), `onItemSelected()` recibe la nueva posición, habilita **Ver ficha** y llama a `mostrarFicha()`.
4. La documentación de `OnItemSelectedListener` indica que el método «is invoked only when the newly selected position is different from the previously selected position». Por eso, para volver a ver la ficha del mismo Pokémon, existe el botón tonal **Ver ficha** (`Widget.Material3.Button.TonalButton`, énfasis medio).

#### La lista ya no tapa al Spinner: compensación de la barra de navegación

Con 1025 elementos la lista llega hasta el fondo de la pantalla. Al revisar el bytecode de AppCompat se comprobó que `AppCompatSpinner.DropdownPopup.show()` llama a `setInputMethodMode(2)` (`INPUT_METHOD_NOT_NEEDED`) y que, en ese modo, `ListPopupWindow` calcula la altura disponible con `getMaxAvailableHeight(anchor, offset, true)`: **ignora las decoraciones inferiores**, es decir, la barra de navegación. En una app de borde a borde (edge-to-edge), la ventana resultante no cabe y Android la sube la altura de esa barra, de modo que tapaba el Spinner unos 20 dp. `onCreate()` lo compensa en el listener de insets: `setDropDownVerticalOffset(separación + altura de la barra de navegación)`.

_Ejemplo (no incluido en el proyecto): Ejemplo (no incluido en el proyecto): verificación en appcompat-1.6.1.aar_

```bash
javap -c -p -cp classes.jar 'androidx.appcompat.widget.AppCompatSpinner$DropdownPopup' | grep setInputMethodMode
        11: invokevirtual #40   // Method setInputMethodMode:(I)V   (precedido de iconst_2)
```

<details>
<summary><code>app/src/main/res/layout/activity_main.xml</code> · MODIFICADO · líneas 84–146 de 192</summary>

```xml
            <!-- =========================================================
                 3. SPINNER DE LA POKÉDEX
                 ========================================================= -->
            <!-- MaterialCardView sin style: el tema aplica la variante Outlined -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/margen_pantalla">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/margen_pantalla">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/titulo_spinner"
                        android:textAppearance="?attr/textAppearanceTitleMedium" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="@string/descripcion_spinner"
                        android:textAppearance="?attr/textAppearanceBodyMedium"
                        android:textColor="?attr/colorOnSurfaceVariant" />

                    <!--
                      Spinner: se infla como AppCompatSpinner. Sus elementos los
                      crea PokemonSpinnerAdapter; background y popupBackground le
                      dan el aspecto M3. overlapAnchor="false": la lista se abre
                      DEBAJO del Spinner (Widget.AppCompat.Spinner la superpone) y
                      dropDownWidth la iguala al Spinner. La separación vertical
                      de la lista se asigna en Java (ver MainActivity).
                    -->
                    <Spinner
                        android:id="@+id/spinnerPokemon"
                        android:layout_width="match_parent"
                        android:layout_height="@dimen/alto_spinner"
                        android:layout_marginTop="12dp"
                        android:background="@drawable/bg_spinner_outlined"
                        android:dropDownWidth="match_parent"
                        android:enabled="false"
                        android:popupBackground="?attr/popupMenuBackground"
                        android:spinnerMode="dropdown"
                        app:overlapAnchor="false" />

                    <!-- Botón tonal (énfasis medio): reabre la ficha elegida -->
                    <Button
                        android:id="@+id/botonVerFicha"
                        style="@style/Widget.Material3.Button.TonalButton"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_gravity="end"
                        android:layout_marginTop="12dp"
                        android:enabled="false"
                        android:text="@string/accion_ver_ficha"
                        app:icon="@drawable/ic_info" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

```

</details>

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 231–275 de 480

```java
    // ------------------------------------------------------------------ Spinner
    private void configurarSpinner() {
        // La posición 0 es un marcador: la selección inicial no abre ninguna ficha
        pokedex.add(Pokemon.marcador(getString(R.string.spinner_marcador)));
        adaptador = new PokemonSpinnerAdapter(this, pokedex);
        spinnerPokemon.setAdapter(adaptador);
        spinnerPokemon.setOnItemSelectedListener(this);

        // onItemSelected no se repite si se elige la MISMA posición:
        // este botón reabre la ficha del Pokémon elegido
        botonVerFicha.setOnClickListener(v -> {
            Pokemon elegido = (Pokemon) spinnerPokemon.getSelectedItem();
            if (elegido != null && !elegido.esMarcador()) {
                mostrarFicha(elegido);
            }
        });
    }

    /** Se invoca al elegir un elemento distinto del anterior (dedo o setSelection). */
    @Override
    public void onItemSelected(AdapterView<?> padre, View vista,
                               int posicion, long id) {
        Pokemon pokemon = adaptador.getItem(posicion);
        boolean esPokemon = pokemon != null && !pokemon.esMarcador();
        botonVerFicha.setEnabled(esPokemon);
        if (esPokemon) {
            mostrarFicha(pokemon);
        }
    }

    /** Se invoca si la selección desaparece, por ejemplo si el adaptador se vacía. */
    @Override
    public void onNothingSelected(AdapterView<?> padre) {
        botonVerFicha.setEnabled(false);
    }

    /** Selecciona una posición; si ya estaba elegida, abre la ficha directamente. */
    private void seleccionarYMostrar(int posicion) {
        if (spinnerPokemon.getSelectedItemPosition() == posicion) {
            mostrarFicha(pokedex.get(posicion));
        } else {
            spinnerPokemon.setSelection(posicion); // → onItemSelected → mostrarFicha
        }
    }

```

<p align="center">
  <img src="docs/img/s03_spinner_lista.png" width="460" alt="Figura 9. Captura real: lista desplegable del Spinner, debajo del Spinner y del mismo ancho, con fondo colorSurfaceContainer.">
  <br><em>Figura 9. Captura real: lista desplegable del Spinner, debajo del Spinner y del mismo ancho, con fondo colorSurfaceContainer.</em>
</p>

---

## 15. ESTADO DE LA CARGA

Una descarga por red puede tardar o fallar, así que la pantalla siempre informa su estado. `LinearProgressIndicator` (estilo por defecto `Widget.Material3.LinearProgressIndicator`) con `android:indeterminate="true"` anima mientras no se conoce el avance; `show()` y `hide()` lo muestran u ocultan con animación. Debajo, un texto con el rol `colorOnSurfaceVariant` y un botón **Outlined** (`Widget.Material3.Button.OutlinedButton`, énfasis medio) para reintentar, visible solo si hubo error.

| Estado | Indicador | Mensaje | Spinner y Buscar | Reintentar |
|---|---|---|---|---|
| Cargando | visible | «Descargando la lista de Pokémon desde WikiDex…» | deshabilitados | oculto |
| Sin red | oculto | «Sin conexión a Internet…» | deshabilitados | visible |
| Error de WikiDex | oculto | «No se pudo descargar la lista: <causa>» | deshabilitados | visible |
| Lista cargada | oculto | «Lista cargada: 1025 Pokémon…» | habilitados | oculto |

`hayConexion()` consulta `ConnectivityManager.getNetworkCapabilities(getActiveNetwork())` y comprueba `NET_CAPABILITY_INTERNET`; requiere el permiso `ACCESS_NETWORK_STATE`. Si hay red, `obtenerPokedex()` trabaja en segundo plano y, en `exito()`, se reemplaza el contenido de la lista (conservando el marcador) y se llama a `notifyDataSetChanged()`: el adaptador guarda la **misma** lista, así que el Spinner se redibuja con los datos nuevos.

`app/src/main/res/layout/activity_main.xml` · MODIFICADO · líneas 147–178 de 192

```xml
            <!-- =========================================================
                 4. ESTADO DE LA CARGA
                 ========================================================= -->
            <!-- Indicador indeterminado, mensaje y botón Outlined para reintentar -->
            <com.google.android.material.progressindicator.LinearProgressIndicator
                android:id="@+id/indicadorCarga"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/margen_pantalla"
                android:indeterminate="true" />

            <TextView
                android:id="@+id/textoEstado"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="@string/estado_cargando"
                android:textAppearance="?attr/textAppearanceBodyMedium"
                android:textColor="?attr/colorOnSurfaceVariant" />

            <Button
                android:id="@+id/botonReintentar"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="@string/accion_reintentar"
                android:visibility="gone"
                app:icon="@drawable/ic_refresh" />
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

```

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 276–325 de 480

```java
    // ------------------------------------------------------------------ Carga
    private void configurarCarga() {
        botonReintentar.setOnClickListener(v -> cargarPokedex());
    }

    /** Descarga la lista de WikiDex en segundo plano y llena el Spinner. */
    private void cargarPokedex() {
        cerrarFicha();
        if (!hayConexion()) {
            mostrarError(getString(R.string.error_sin_conexion));
            return;
        }
        indicadorCarga.show();
        textoEstado.setText(R.string.estado_cargando);
        botonReintentar.setVisibility(View.GONE);
        spinnerPokemon.setEnabled(false);
        botonBuscar.setEnabled(false);

        wikidex.obtenerPokedex(new WikiDexCliente.Respuesta<List<Pokemon>>() {
            @Override
            public void exito(List<Pokemon> lista) {
                // Se conserva el marcador y se reemplaza el resto de la lista
                Pokemon marcador = pokedex.get(0);
                pokedex.clear();
                pokedex.add(marcador);
                pokedex.addAll(lista);
                adaptador.notifyDataSetChanged();
                spinnerPokemon.setSelection(0);

                spinnerPokemon.setEnabled(true);
                botonBuscar.setEnabled(true);
                indicadorCarga.hide();
                textoEstado.setText(getString(R.string.estado_listo, lista.size()));
                barraSuperior.setSubtitle(getResources().getQuantityString(
                        R.plurals.subtitulo_total, lista.size(), lista.size()));
            }

            @Override
            public void error(Exception causa) {
                mostrarError(getString(R.string.error_carga, causa.getMessage()));
            }
        });
    }

    private void mostrarError(String mensaje) {
        indicadorCarga.hide();
        textoEstado.setText(mensaje);
        botonReintentar.setVisibility(View.VISIBLE);
    }

```

<p align="center">
  <img src="docs/img/s04_estado_carga.png" width="460" alt="Figura 10. Captura real: izquierda, descarga en curso (indicador indeterminado; Spinner con contorno deshabilitado); derecha, sin red, con el botón Reintentar.">
  <br><em>Figura 10. Captura real: izquierda, descarga en curso (indicador indeterminado; Spinner con contorno deshabilitado); derecha, sin red, con el botón Reintentar.</em>
</p>

---

## 16. Estructura de la pantalla (popup_pokemon.xml)

La ficha es el **contenedor flotante** de la práctica. La documentación de `PopupWindow` la define así: «This class represents a popup window that can be used to display an arbitrary view. The popup window is a floating container that appears on top of the current activity.» Su contenido es un layout normal (`popup_pokemon.xml`) que se infla en Java; el fondo redondeado, la sombra y el comportamiento de cierre los aporta la ventana.

| Llamada en mostrarFicha() | Qué hace |
|---|---|
| `new PopupWindow(contenido, ancho, WRAP_CONTENT, true)` | Crea la ventana con el contenido, el ancho calculado (pantalla menos 2 × 24 dp, máximo 480 dp) y el alto de su contenido. El último argumento la hace **enfocable**: recibe el foco y la tecla Atrás la cierra. |
| `setOutsideTouchable(true)` | La ventana recibe los toques que ocurren fuera de ella; junto con el foco, un toque fuera de la ficha la **cierra** (comprobado en el emulador, ver «Pruebas funcionales»). |
| `setBackgroundDrawable(bg_ficha_flotante)` | Fondo con los valores del contenedor de diálogo M3: `?attr/colorSurfaceContainerHigh` y esquinas de 28 dp (forma ExtraLarge). |
| `setElevation(6 dp)` | Sombra de la ventana; sigue el contorno redondeado del fondo. 6 dp equivale a `m3_sys_elevation_level3`. |
| `setAnimationStyle(android.R.style.Animation_Dialog)` | Animación de entrada y salida de los diálogos del sistema. |
| `setOnDismissListener()` | Al cerrarse, olvida la ficha e incrementa `solicitudActual` para descartar respuestas de red que lleguen tarde. |
| `showAtLocation(raiz, Gravity.CENTER, 0, 0)` | Muestra la ventana centrada respecto de la ventana de la Activity. |

> **¿Por qué PopupWindow?.** Un `Dialog` o un `BottomSheetDialog` también se cierran al tocar fuera. Se eligió `PopupWindow` porque la práctica pide un **contenedor flotante** sobre la pantalla actual: la Activity sigue visible alrededor de la ficha y basta tocar cualquier otro espacio para regresar a ella.

El inicio de `popup_pokemon.xml` declara la raíz y los contenedores generales; cada sección marcada con un comentario `<!-- ===== -->` se explica en su propio paso.

`app/src/main/res/layout/popup_pokemon.xml` · CREADO · líneas 1–15 de 118

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  popup_pokemon.xml — Contenido de la ficha flotante (PopupWindow) del Pokémon elegido.
  MainActivity lo infla y lo coloca dentro de un PopupWindow: el fondo redondeado
  (@drawable/bg_ficha_flotante) y la sombra los pone la ventana, no este layout.
  Un toque fuera de la ficha la cierra. Sus secciones continúan la numeración de
  activity_main.xml (1 a 5): 6, 7 y 8.
-->
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp">

```

---

## 17. CABECERA DE LA FICHA

La cabecera se llena **al instante** con lo que ya trae la lista (número, nombre y tipos), sin esperar a la red. La imagen usa `ShapeableImageView` con `app:shapeAppearance="?attr/shapeAppearanceCornerLarge"` (forma Large del tema) y fondo `?attr/colorSurfaceContainerHighest`; mientras llega la imagen muestra el icono genérico `ic_image`. Los tipos son **Chips** creados en Java con `new Chip(this)`: sin `style`, toman `chipStyle` → `Widget.Material3.Chip.Assist`; `setClickable(false)` los deja como etiquetas informativas.

Los textos usan la escala tipográfica M3: el número `textAppearanceLabelLarge` con `colorPrimary` y el nombre `textAppearanceHeadlineSmall` con `colorOnSurface`.

`app/src/main/res/layout/popup_pokemon.xml` · CREADO · líneas 16–68 de 118

```xml
    <!-- =========================================================
         6. CABECERA DE LA FICHA
         ========================================================= -->
    <!-- Imagen del artículo + número, nombre y tipos (los tipos van como Chips) -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <!-- ShapeableImageView: imagen con forma Large del tema (esquinas de 16 dp) -->
        <com.google.android.material.imageview.ShapeableImageView
            android:id="@+id/imagenPokemon"
            android:layout_width="@dimen/tamano_imagen_ficha"
            android:layout_height="@dimen/tamano_imagen_ficha"
            android:background="?attr/colorSurfaceContainerHighest"
            android:contentDescription="@string/descripcion_imagen"
            android:padding="8dp"
            android:scaleType="fitCenter"
            android:src="@drawable/ic_image"
            app:shapeAppearance="?attr/shapeAppearanceCornerLarge" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="16dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/textoNumero"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textAppearance="?attr/textAppearanceLabelLarge"
                android:textColor="?attr/colorPrimary" />

            <TextView
                android:id="@+id/textoNombre"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textAppearance="?attr/textAppearanceHeadlineSmall"
                android:textColor="?attr/colorOnSurface" />

            <!-- Los Chips de tipo se agregan desde Java (uno por tipo) -->
            <com.google.android.material.chip.ChipGroup
                android:id="@+id/grupoTipos"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                app:chipSpacingHorizontal="8dp" />
        </LinearLayout>
    </LinearLayout>

```

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 326–377 de 480

```java
    // ------------------------------------------------------------------ Ficha flotante
    /**
     * Abre la ficha del Pokémon en un PopupWindow: un contenedor flotante sobre
     * la Activity. La cabecera se llena al instante con los datos de la lista; la
     * descripción y la imagen llegan después desde WikiDex (cargarDescripcion).
     */
    private void mostrarFicha(Pokemon pokemon) {
        cerrarFicha();

        // El contenido aún no tiene padre: lo tendrá dentro de la ventana flotante
        View contenido = getLayoutInflater().inflate(R.layout.popup_pokemon, null);
        TextView textoNumero = contenido.findViewById(R.id.textoNumero);
        TextView textoNombre = contenido.findViewById(R.id.textoNombre);
        textoNumero.setText(pokemon.getNumeroFormateado());
        textoNombre.setText(pokemon.getNombre());

        // Un Chip por tipo; sin style, el tema aplica Widget.Material3.Chip.Assist
        ChipGroup grupoTipos = contenido.findViewById(R.id.grupoTipos);
        for (String tipo : pokemon.getTipos()) {
            Chip chip = new Chip(this);
            chip.setText(tipo);
            chip.setClickable(false);
            grupoTipos.addView(chip);
        }

        // Ancho: pantalla menos los márgenes, sin pasar del máximo (tabletas)
        int margen = getResources().getDimensionPixelSize(R.dimen.margen_ficha);
        int ancho = Math.min(
                getResources().getDisplayMetrics().widthPixels - 2 * margen,
                getResources().getDimensionPixelSize(R.dimen.ancho_maximo_ficha));

        // focusable = true (4.º argumento): la ventana recibe el foco; con
        // setOutsideTouchable(true) un toque fuera de ella la cierra (y Atrás)
        PopupWindow ficha = new PopupWindow(contenido, ancho,
                ViewGroup.LayoutParams.WRAP_CONTENT, true);
        ficha.setOutsideTouchable(true);
        ficha.setBackgroundDrawable(
                AppCompatResources.getDrawable(this, R.drawable.bg_ficha_flotante));
        ficha.setElevation(getResources().getDimension(R.dimen.elevacion_ficha));
        ficha.setAnimationStyle(android.R.style.Animation_Dialog);
        ficha.setOnDismissListener(() -> {
            if (fichaFlotante == ficha) {
                fichaFlotante = null;
                solicitudActual++; // las respuestas que lleguen tarde ya no se aplican
            }
        });
        fichaFlotante = ficha;
        ficha.showAtLocation(raiz, Gravity.CENTER, 0, 0);

        cargarDescripcion(pokemon, contenido);
    }

```

<p align="center">
  <img src="docs/img/s06_ficha_flotante.png" width="460" alt="Figura 11. Captura real: ficha flotante de Pikachu (PopupWindow) sobre la pantalla principal.">
  <br><em>Figura 11. Captura real: ficha flotante de Pikachu (PopupWindow) sobre la pantalla principal.</em>
</p>

---

## 18. DESCRIPCIÓN DE WIKIDEX

`cargarDescripcion()` asigna a la petición un número (`++solicitudActual`). Cuando llega la respuesta solo se aplica si ese número sigue siendo el actual: si el usuario cerró la ficha o abrió otra, la respuesta se descarta y no se escribe en vistas que ya no se ven. Con el detalle llega la URL de la imagen, que `cargarImagen()` descarga en una segunda petición; si falla, se conserva el icono y el error se registra en Logcat con `Log.w`.

El indicador se oculta con `setVisibility(View.GONE)` y no con `hide()`: `hide()` lo deja invisible pero ocupando su espacio, lo que dejaba un hueco en la ficha.

`app/src/main/res/layout/popup_pokemon.xml` · CREADO · líneas 69–88 de 118

```xml
    <!-- =========================================================
         7. DESCRIPCIÓN DE WIKIDEX
         ========================================================= -->
    <!-- Indicador mientras llega la respuesta y texto de la introducción -->
    <com.google.android.material.progressindicator.LinearProgressIndicator
        android:id="@+id/progresoDetalle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:indeterminate="true" />

    <TextView
        android:id="@+id/textoDescripcion"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:text="@string/ficha_cargando"
        android:textAppearance="?attr/textAppearanceBodyMedium"
        android:textColor="?attr/colorOnSurfaceVariant" />

```

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 378–433 de 480

```java
    // ------------------------------------------------------------------ Descripción
    private void cargarDescripcion(Pokemon pokemon, View contenido) {
        final int solicitud = ++solicitudActual;
        LinearProgressIndicator progreso = contenido.findViewById(R.id.progresoDetalle);
        TextView descripcion = contenido.findViewById(R.id.textoDescripcion);
        ImageView imagen = contenido.findViewById(R.id.imagenPokemon);
        Button botonWikidex = contenido.findViewById(R.id.botonAbrirWikidex);

        wikidex.obtenerDetalle(pokemon.getNombre(),
                new WikiDexCliente.Respuesta<DetallePokemon>() {
            @Override
            public void exito(DetallePokemon detalle) {
                if (solicitud != solicitudActual) {
                    return; // la ficha se cerró o ya se abrió otra
                }
                progreso.setVisibility(View.GONE); // GONE: no deja hueco en la ficha
                descripcion.setText(detalle.getDescripcion().isEmpty()
                        ? getString(R.string.ficha_sin_descripcion)
                        : detalle.getDescripcion());
                configurarAcciones(botonWikidex, detalle.getUrlPagina());
                if (detalle.getUrlImagen() != null) {
                    cargarImagen(pokemon, detalle.getUrlImagen(), imagen, solicitud);
                }
            }

            @Override
            public void error(Exception causa) {
                if (solicitud == solicitudActual) {
                    progreso.setVisibility(View.GONE);
                    descripcion.setText(
                            getString(R.string.ficha_error, causa.getMessage()));
                }
            }
        });
    }

    /** Segunda petición: la miniatura del artículo. */
    private void cargarImagen(Pokemon pokemon, String url, ImageView imagen,
                              int solicitud) {
        wikidex.descargarImagen(url, new WikiDexCliente.Respuesta<Bitmap>() {
            @Override
            public void exito(Bitmap bitmap) {
                if (solicitud == solicitudActual) {
                    imagen.setPadding(0, 0, 0, 0);
                    imagen.setImageBitmap(bitmap);
                }
            }

            @Override
            public void error(Exception causa) {
                // Se conserva el icono genérico y el fallo queda en Logcat
                Log.w(TAG, "Sin imagen para " + pokemon.getNombre(), causa);
            }
        });
    }

```

<p align="center">
  <img src="docs/img/s07_descripcion.png" width="460" alt="Figura 12. Captura real: la descripción llegó y la imagen aún se descarga (icono genérico).">
  <br><em>Figura 12. Captura real: la descripción llegó y la imagen aún se descarga (icono genérico).</em>
</p>

---

## 19. ACCIONES DE LA FICHA

La fila final recuerda cómo cerrar la ficha y ofrece un botón de texto (`Widget.Material3.Button.TextButton`, el de menor énfasis). `configurarAcciones()` lo habilita cuando se conoce la URL del artículo y, al pulsarlo, cierra la ficha y abre el artículo con un **Intent implícito** `ACTION_VIEW`; si no hay navegador, `startActivity()` lanza `ActivityNotFoundException` y se informa con un `Snackbar`.

`app/src/main/res/layout/popup_pokemon.xml` · CREADO · líneas 89–118 de 118

```xml
    <!-- =========================================================
         8. ACCIONES DE LA FICHA
         ========================================================= -->
    <!-- Indicación de cierre y botón de texto (mínimo énfasis) -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="@string/ficha_como_cerrar"
            android:textAppearance="?attr/textAppearanceBodySmall"
            android:textColor="?attr/colorOnSurfaceVariant" />

        <Button
            android:id="@+id/botonAbrirWikidex"
            style="@style/Widget.Material3.Button.TextButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:enabled="false"
            android:text="@string/accion_abrir_wikidex"
            app:icon="@drawable/ic_open_in_new" />
    </LinearLayout>

</LinearLayout>
```

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 434–454 de 480

```java
    // ------------------------------------------------------------------ Acciones
    /** Habilita «Ver en WikiDex»: abre el artículo con un Intent implícito. */
    private void configurarAcciones(Button botonWikidex, String urlPagina) {
        botonWikidex.setEnabled(true);
        botonWikidex.setOnClickListener(v -> {
            cerrarFicha();
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(urlPagina)));
            } catch (ActivityNotFoundException sinNavegador) {
                Snackbar.make(raiz, R.string.error_sin_navegador,
                        Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void cerrarFicha() {
        if (fichaFlotante != null) {
            fichaFlotante.dismiss(); // dispara el OnDismissListener
        }
    }

```

<p align="center">
  <img src="docs/img/s08_acciones.png" width="460" alt="Figura 13. Captura real: indicación de cierre y botón de texto «Ver en WikiDex».">
  <br><em>Figura 13. Captura real: indicación de cierre y botón de texto «Ver en WikiDex».</em>
</p>

---

## 20. La Activity: MainActivity.java

Cabecera, campos, ciclo de vida y utilidades de la Activity. Los demás tramos de `MainActivity.java` se mostraron junto con la sección del layout que controlan.

| Elemento | Explicación |
|---|---|
| `implements AdapterView.OnItemSelectedListener` | La Activity misma atiende las selecciones del Spinner (`onItemSelected`, `onNothingSelected`). |
| `WindowCompat.enableEdgeToEdge()` + listener de insets | La app dibuja detrás de las barras del sistema; la raíz agrega como relleno el alto de las barras **y del teclado** (`systemBars() \| ime()`), y el Spinner compensa la barra de navegación. |
| `onDestroy()` | Cierra la ficha abierta (evita el error «Activity … has leaked window») y detiene los hilos del cliente descartando respuestas pendientes. |
| `ocultarTeclado()` | Oculta el teclado con `WindowInsetsControllerCompat.hide(ime())` y quita el foco del campo para que la ficha quede a la vista. |

`AppCompatActivity` usa el inflador Material del tema. `onCreate()` infla el layout con `setContentView()` (el color dinámico ya se aplicó en `onActivityPreCreated`) y engancha los listeners de cada componente.

<details>
<summary><code>app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java</code> · MODIFICADO · líneas 1–77 de 480</summary>

```java
package mx.edu.tesoem.g7s12.p_spinner;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla principal de la Pokédex.
 *
 * Flujo: al iniciar descarga de WikiDex la lista de Pokémon y llena el Spinner.
 * Al elegir un Pokémon en el Spinner (o encontrarlo con el buscador) abre una
 * ficha flotante (PopupWindow) y descarga en ella la descripción y la imagen del
 * artículo. Un toque fuera de la ficha la cierra.
 */
public class MainActivity extends AppCompatActivity
        implements AdapterView.OnItemSelectedListener {

    private static final String TAG = "Pokedex"; // etiqueta de los mensajes en Logcat

    // Vistas de activity_main.xml
    private View raiz;
    private MaterialToolbar barraSuperior;
    private TextInputLayout campoBusqueda;
    private TextInputEditText textoBusqueda;
    private Button botonBuscar;
    private Spinner spinnerPokemon;
    private Button botonVerFicha;
    private LinearProgressIndicator indicadorCarga;
    private TextView textoEstado;
    private Button botonReintentar;

    // Datos: lista que muestra el Spinner (posición 0 = marcador) y su adaptador
    private final List<Pokemon> pokedex = new ArrayList<>();
    private PokemonSpinnerAdapter adaptador;
    private WikiDexCliente wikidex;

    // Ficha flotante abierta (null si no hay) y número de la petición vigente
    private PopupWindow fichaFlotante;
    private int solicitudActual = 0;

```

</details>

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 78–133 de 480

```java
    // ------------------------------------------------------------------ Ciclo de vida
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        wikidex = new WikiDexCliente();
        enlazarVistas();

        // Borde a borde: la raíz deja espacio para las barras del sistema y el teclado
        int separacionLista =
                getResources().getDimensionPixelSize(R.dimen.separacion_lista_spinner);
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            int tipos = WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime();
            Insets barras = insets.getInsets(tipos);
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);

            // El Spinner calcula el alto de su lista ignorando la barra de
            // navegación; como la lista de 1025 Pokémon llega al fondo, Android la
            // sube esa altura y tapa el Spinner. Se compensa sumando la altura de
            // la barra al desplazamiento vertical de la lista.
            int barraNavegacion =
                    insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            spinnerPokemon.setDropDownVerticalOffset(separacionLista + barraNavegacion);
            return insets;
        });

        configurarBarraSuperior();
        configurarBuscador();
        configurarSpinner();
        configurarCarga();
        cargarPokedex();
    }

    @Override
    protected void onDestroy() {
        cerrarFicha();      // evita «window leaked» si la ficha sigue abierta
        wikidex.cerrar();   // detiene hilos y descarta respuestas pendientes
        super.onDestroy();
    }

    private void enlazarVistas() {
        raiz = findViewById(R.id.main);
        barraSuperior = findViewById(R.id.barraSuperior);
        campoBusqueda = findViewById(R.id.campoBusqueda);
        textoBusqueda = findViewById(R.id.textoBusqueda);
        botonBuscar = findViewById(R.id.botonBuscar);
        spinnerPokemon = findViewById(R.id.spinnerPokemon);
        botonVerFicha = findViewById(R.id.botonVerFicha);
        indicadorCarga = findViewById(R.id.indicadorCarga);
        textoEstado = findViewById(R.id.textoEstado);
        botonReintentar = findViewById(R.id.botonReintentar);
    }

```

`app/src/main/java/mx/edu/tesoem/g7s12/p_spinner/MainActivity.java` · MODIFICADO · líneas 455–480 de 480

```java
    // ------------------------------------------------------------------ Utilidades
    /**
     * Minúsculas, sin acentos y solo letras o dígitos:
     * «Flabébé» → «flabebe», «Mr. Mime» → «mrmime».
     */
    private static String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
    }

    /** true si la red activa ofrece Internet (requiere ACCESS_NETWORK_STATE). */
    private boolean hayConexion() {
        ConnectivityManager red = getSystemService(ConnectivityManager.class);
        NetworkCapabilities capacidades =
                red.getNetworkCapabilities(red.getActiveNetwork());
        return capacidades != null && capacidades.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void ocultarTeclado() {
        WindowCompat.getInsetsController(getWindow(), textoBusqueda)
                .hide(WindowInsetsCompat.Type.ime());
        textoBusqueda.clearFocus();
    }
}
```

---

## 21. Recursos y clases de la práctica

Textos, menú, fondo de la ficha e iconos. Todos los textos de la interfaz están en `strings.xml` (con argumentos `%1$s` / `%1$d` y un recurso `plurals`); los iconos vectoriales usan `android:fillColor="?attr/colorOnSurfaceVariant"`, de modo que no hay colores fijos y cambian con el modo oscuro y Material You. Los botones con `app:icon` además los tiñen con su propio `iconTint`.

Archivos creados o modificados que completan la práctica. Los recursos de color usan roles del tema (`?attr/…`) para adaptarse al modo oscuro y a Material You.

`app/src/main/res/drawable/ic_image.xml` · CREADO · completo, 14 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  Icono «image»: se muestra mientras llega la imagen.
  Material Icons (licencia Apache 2.0). Color: rol del tema, nunca un color fijo.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?attr/colorOnSurfaceVariant"
        android:pathData="M21,19V5c0,-1.1 -0.9,-2 -2,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2zM8.5,13.5l2.5,3.01L14.5,12l4.5,6H5l3.5,-4.5z" />
</vector>
```

`app/src/main/res/drawable/ic_info.xml` · CREADO · completo, 14 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  Icono «info».
  Material Icons (licencia Apache 2.0). Color: rol del tema, nunca un color fijo.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?attr/colorOnSurfaceVariant"
        android:pathData="M11,7h2v2h-2zM11,11h2v6h-2zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8z" />
</vector>
```

`app/src/main/res/drawable/ic_open_in_new.xml` · CREADO · completo, 14 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  Icono «open_in_new».
  Material Icons (licencia Apache 2.0). Color: rol del tema, nunca un color fijo.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?attr/colorOnSurfaceVariant"
        android:pathData="M19,19H5V5h7V3H5c-1.11,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2v-7h-2v7zM14,3v2h3.59l-9.83,9.83 1.41,1.41L19,6.41V10h2V3h-7z" />
</vector>
```

`app/src/main/res/drawable/ic_refresh.xml` · CREADO · completo, 14 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  Icono «refresh».
  Material Icons (licencia Apache 2.0). Color: rol del tema, nunca un color fijo.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?attr/colorOnSurfaceVariant"
        android:pathData="M17.65,6.35C16.2,4.9 14.21,4 12,4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08c-0.82,2.33 -3.04,4 -5.65,4 -3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z" />
</vector>
```

`app/src/main/res/drawable/ic_search.xml` · CREADO · completo, 14 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  Icono «search».
  Material Icons (licencia Apache 2.0). Color: rol del tema, nunca un color fijo.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="?attr/colorOnSurfaceVariant"
        android:pathData="M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z" />
</vector>
```

`app/src/main/res/menu/menu_principal.xml` · CREADO · completo, 15 líneas

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
  menu_principal.xml — Acciones de la barra superior (MaterialToolbar, app:menu).
  showAsAction="ifRoom": el icono aparece en la barra si cabe; si no, pasa al
  menú desbordado (tres puntos).
-->
<menu xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">

    <item
        android:id="@+id/accion_recargar"
        android:icon="@drawable/ic_refresh"
        android:title="@string/accion_recargar"
        app:showAsAction="ifRoom" />
</menu>
```

`app/src/main/res/values/strings.xml` · MODIFICADO · completo, 47 líneas

```xml
<resources>
    <!-- Nombre de la app en el lanzador -->
    <string name="app_name">Pokédex Spinner</string>

    <!-- 1. Barra superior -->
    <string name="titulo_pokedex">Pokédex</string>
    <string name="subtitulo_cargando">Datos en línea de WikiDex</string>
    <plurals name="subtitulo_total">
        <item quantity="one">%d Pokémon en la Pokédex Nacional</item>
        <item quantity="other">%d Pokémon en la Pokédex Nacional</item>
    </plurals>
    <string name="accion_recargar">Recargar lista</string>

    <!-- 2. Buscador -->
    <string name="hint_busqueda">Nombre o número</string>
    <string name="ayuda_busqueda">Escribe el nombre completo, una parte o el número</string>
    <string name="accion_buscar">Buscar</string>
    <string name="error_busqueda_vacia">Escribe un nombre o parte de él</string>
    <string name="error_sin_coincidencias">Ningún Pokémon coincide con «%1$s»</string>
    <string name="ayuda_coincidencia">Coincidencia %1$d de %2$d · pulsa Buscar para la siguiente</string>

    <!-- 3. Spinner -->
    <string name="titulo_spinner">Pokédex Nacional</string>
    <string name="descripcion_spinner">Elige un Pokémon para ver su ficha de WikiDex</string>
    <string name="spinner_marcador">Selecciona un Pokémon</string>
    <string name="formato_seleccion">%1$s  %2$s</string>
    <string name="accion_ver_ficha">Ver ficha</string>

    <!-- 4. Estado de la carga -->
    <string name="estado_cargando">Descargando la lista de Pokémon desde WikiDex…</string>
    <string name="estado_listo">Lista cargada: %1$d Pokémon. Elige uno o búscalo por nombre.</string>
    <string name="error_sin_conexion">Sin conexión a Internet. Revisa la red y pulsa Reintentar.</string>
    <string name="error_carga">No se pudo descargar la lista: %1$s</string>
    <string name="accion_reintentar">Reintentar</string>

    <!-- 5. Pie -->
    <string name="creditos_wikidex">Datos e imágenes: WikiDex (wikidex.net) · textos bajo licencia CC BY-SA 3.0</string>

    <!-- Ficha flotante -->
    <string name="descripcion_imagen">Imagen del Pokémon en WikiDex</string>
    <string name="ficha_cargando">Consultando WikiDex…</string>
    <string name="ficha_sin_descripcion">WikiDex no tiene una introducción para este artículo.</string>
    <string name="ficha_error">No se pudo obtener la ficha: %1$s</string>
    <string name="ficha_como_cerrar">Toca fuera de la ficha para cerrarla</string>
    <string name="accion_abrir_wikidex">Ver en WikiDex</string>
    <string name="error_sin_navegador">No hay un navegador instalado para abrir el artículo</string>
</resources>
```

---

## 22. Pruebas funcionales: búsqueda y cierre de la ficha

Las pruebas se hicieron en el emulador (Pixel 5, 1080 × 2340 px, Android 15 / API 35) con WikiDex en línea. Los toques se simulan con `adb shell input`, y el texto de la ficha abierta se lee del árbol de vistas con `uiautomator dump`. Las coordenadas corresponden a esa pantalla: en otro dispositivo cambian.

```bash
$ adb shell input tap 365 447
$ adb shell input text "mimikyu"
$ adb shell input tap 872 456
$ adb exec-out uiautomator dump /dev/tty | grep -o 'text="[^"]*" resource-id="[^"]*:id/textoNombre"'
text="Mimikyu" resource-id="mx.edu.tesoem.g7s12.p_spinner:id/textoNombre"
$ adb shell input tap 540 2050
$ adb shell input tap 365 447
$ adb shell input keycombination KEYCODE_CTRL_LEFT KEYCODE_A
$ adb shell input keyevent KEYCODE_DEL
$ adb shell input text "char"
$ adb shell input tap 872 456
$ adb exec-out uiautomator dump /dev/tty | grep -o 'text="[^"]*" resource-id="[^"]*:id/textoNombre"'
text="Charcadet" resource-id="mx.edu.tesoem.g7s12.p_spinner:id/textoNombre"
$ adb shell input tap 540 2050
$ adb shell input tap 872 456
$ adb exec-out uiautomator dump /dev/tty | grep -o 'text="[^"]*" resource-id="[^"]*:id/textoNombre"'
text="Pecharunt" resource-id="mx.edu.tesoem.g7s12.p_spinner:id/textoNombre"
$ adb shell input tap 540 2050
$ adb shell input tap 872 456
$ adb exec-out uiautomator dump /dev/tty | grep -o 'text="[^"]*" resource-id="[^"]*:id/textoNombre"'
text="Charmander" resource-id="mx.edu.tesoem.g7s12.p_spinner:id/textoNombre"
$ adb shell input tap 540 2050
```

| Comando / parámetro | Significado |
|---|---|
| `adb shell input tap X Y` | Simula un toque en la coordenada (X, Y) en píxeles: (365, 447) es el campo de búsqueda, (872, 456) el botón Buscar y (540, 2050) un espacio vacío fuera de la ficha. |
| `adb shell input text "mimikyu"` | Escribe el texto en la vista enfocada, como si se tecleara. |
| `input keycombination KEYCODE_CTRL_LEFT KEYCODE_A` | Ctrl+A: selecciona el texto del campo; después `keyevent KEYCODE_DEL` lo borra. |
| `adb exec-out uiautomator dump /dev/tty` | Vuelca el árbol de vistas de la ventana enfocada (la ficha) como XML hacia la salida estándar. |
| `grep -o 'text="…" resource-id="…:id/textoNombre"'` | Extrae solo el texto de la vista con id `textoNombre`: el nombre que muestra la ficha. |

La búsqueda «char» pulsada tres veces recorre las coincidencias a partir de la selección actual (Mimikyu, n.º 778): **Charcadet** (935), **Pecharunt** (1025, contiene «char» en medio) y, al terminar la lista, vuelve al principio con **Charmander** (4). La batería completa de búsquedas observadas en el emulador fue:

| Texto buscado | Resultado en la ficha | Qué demuestra |
|---|---|---|
| `Pikachu` | #0025 Pikachu | Nombre completo. |
| `charizard` | #0006 Charizard | No distingue mayúsculas. |
| `mimikyu` | #0778 Mimikyu | Pokémon de la séptima generación (la lista incluye todas). |
| `char` (6 veces) | Charcadet → Pecharunt → Charmander → Charmeleon → Charizard → Chimchar | Coincidencia parcial y recorrido cíclico. |
| `mime` (4 veces) | Mime Jr. → Mr. Mime → Mime Jr. → Mr. Mime | Ignora puntos y espacios del nombre. |
| `flabebe` | #0669 Flabébé | Ignora acentos. |
| `25` y `0006` | #0025 Pikachu y #0006 Charizard | Búsqueda por número, con o sin ceros. |
| `xyz` | Error «Ningún Pokémon coincide con «xyz»» | Sin coincidencias. |

#### Cierre al tocar fuera

`dumpsys window windows` lista las ventanas del sistema; con la ficha abierta aparece una ventana `PopupWindow` (varias líneas la mencionan). Tras tocar fuera de la ficha, ninguna línea la menciona: la ventana se cerró.

```bash
$ adb shell input tap 872 456
$ adb shell dumpsys window windows | grep -c 'PopupWindow'
6
$ adb shell input tap 540 2050
$ adb shell dumpsys window windows | grep -c 'PopupWindow'
0
```

| Comando / parámetro | Significado |
|---|---|
| `adb shell dumpsys window windows` | Estado del administrador de ventanas: todas las ventanas abiertas. |
| `grep -c 'PopupWindow'` | Cuenta las líneas que mencionan `PopupWindow`; con 0 coincidencias `grep` termina con código 1, lo normal cuando no encuentra nada. |

---

## 23. Compilación con Gradle

La tarea `assembleDebug` compila el código Java, enlaza los recursos con AAPT2, convierte el bytecode a DEX y firma el APK con la llave de depuración.

```bash
$ ./gradlew assembleDebug
Reusing configuration cache.
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:mergeDebugNativeDebugMetadata NO-SOURCE
> Task :app:generateDebugResources UP-TO-DATE
> Task :app:javaPreCompileDebug UP-TO-DATE
> Task :app:mapDebugSourceSetPaths UP-TO-DATE
> Task :app:generateDebugGlobalSynthetics UP-TO-DATE
> Task :app:desugarDebugFileDependencies UP-TO-DATE
> Task :app:checkDebugDuplicateClasses UP-TO-DATE
> Task :app:createDebugCompatibleScreenManifests UP-TO-DATE
> Task :app:mergeDebugAssets UP-TO-DATE
> Task :app:extractDeepLinksDebug UP-TO-DATE
> Task :app:packageDebugResources UP-TO-DATE
> Task :app:compressDebugAssets UP-TO-DATE
> Task :app:mergeDebugJniLibFolders UP-TO-DATE
> Task :app:mergeLibDexDebug UP-TO-DATE
> Task :app:validateSigningDebug UP-TO-DATE
> Task :app:writeDebugAppMetadata UP-TO-DATE
> Task :app:mergeExtDexDebug UP-TO-DATE
> Task :app:writeDebugSigningConfigVersions UP-TO-DATE
> Task :app:processDebugNavigationResources UP-TO-DATE
> Task :app:mergeDebugResources UP-TO-DATE
> Task :app:compileDebugNavigationResources UP-TO-DATE
> Task :app:parseDebugLocalResources UP-TO-DATE
> Task :app:generateDebugRFile UP-TO-DATE
> Task :app:checkDebugAarMetadata UP-TO-DATE
> Task :app:mergeDebugNativeLibs NO-SOURCE
> Task :app:stripDebugDebugSymbols NO-SOURCE
> Task :app:processDebugMainManifest UP-TO-DATE
> Task :app:processDebugManifest UP-TO-DATE
> Task :app:compileDebugKotlin NO-SOURCE
> Task :app:processDebugManifestForPackage UP-TO-DATE
> Task :app:compressDebugJavaRes NO-SOURCE
> Task :app:compileDebugJavaWithJavac UP-TO-DATE
> Task :app:mergeDebugJavaResource UP-TO-DATE
> Task :app:processDebugResources UP-TO-DATE
> Task :app:dexBuilderDebug UP-TO-DATE
> Task :app:mergeProjectDexDebug UP-TO-DATE
> Task :app:packageDebug UP-TO-DATE
> Task :app:assembleDebug UP-TO-DATE
> Task :app:createDebugApkListingFileRedirect UP-TO-DATE

BUILD SUCCESSFUL in 1s
33 actionable tasks: 33 up-to-date
Configuration cache entry reused.
$ ls -la app/build/outputs/apk/debug/
total 15376
drwxr-xr-x. 1 moko moko       66 nov 25 16:29 .
drwxr-xr-x. 1 moko moko       10 nov 25 16:29 ..
-rw-r--r--. 1 moko moko 15739220 nov 25 16:54 app-debug.apk
-rw-r--r--. 1 moko moko      411 nov 25 16:54 output-metadata.json
```

| Comando / parámetro | Significado |
|---|---|
| `./gradlew assembleDebug` | Construye la variante debug; el APK queda en `app/build/outputs/apk/debug/app-debug.apk`. |
| `ls -la <carpeta>` | Lista en formato largo (`-l`) incluyendo ocultos (`-a`); confirma que el APK existe y su tamaño. |

---

## 24. Prueba en el emulador

**ADB** (Android Debug Bridge) comunica el equipo con el dispositivo. Se comprueba que el emulador terminó de arrancar, se instala el APK y se inicia la Activity en frío; el búfer de fallos vacío confirma que no hubo cierres inesperados.

```bash
$ adb devices
List of devices attached
emulator-5554    device
$ adb shell getprop sys.boot_completed
1
$ adb shell getprop ro.build.version.release
15
$ adb shell getprop ro.build.version.sdk
35
```

```bash
$ adb install -r app/build/outputs/apk/debug/app-debug.apk
Performing Streamed Install
Success
```

```bash
$ adb shell am force-stop mx.edu.tesoem.g7s12.p_spinner
$ adb shell am start -W -n mx.edu.tesoem.g7s12.p_spinner/.MainActivity
Starting: Intent { cmp=mx.edu.tesoem.g7s12.p_spinner/.MainActivity }
Status: ok
LaunchState: COLD
Activity: mx.edu.tesoem.g7s12.p_spinner/.MainActivity
TotalTime: 998
WaitTime: 1002
Complete
$ adb logcat -d -b crash
```

| Comando / parámetro | Significado |
|---|---|
| `adb devices` | Lista dispositivos; el estado `device` indica que acepta comandos. |
| `adb shell getprop <propiedad>` | `sys.boot_completed` vale 1 al terminar el arranque; `ro.build.version.release` y `ro.build.version.sdk` dan la versión y el nivel de API. |
| `adb install -r` | Instala el APK; `-r` reemplaza la app conservando sus datos. |
| `am force-stop` / `am start -W -n paquete/.Clase` | Detiene el proceso e inicia la Activity esperando a que abra; `LaunchState: COLD` indica arranque en frío. |
| `adb logcat -d -b crash` | Vuelca el búfer de fallos; sin salida = sin cierres inesperados. |

#### Modo oscuro

Con un tema `DayNight`, al activar el modo oscuro Android toma los recursos de `values-night` y todos los roles de color cambian a su variante oscura sin otro layout:

```bash
$ adb shell cmd uimode night yes
Night mode: yes
$ adb exec-out screencap -p > manuales/capturas/modo_oscuro.png
$ adb shell cmd uimode night no
Night mode: no
```

<p align="center">
  <img src="docs/img/modo_oscuro.png" width="250" alt="Figura 14. Captura real en modo oscuro: mismos roles de color, valores oscuros del tema.">
  <br><em>Figura 14. Captura real en modo oscuro: mismos roles de color, valores oscuros del tema.</em>
</p>

#### Errores comunes y su solución

| Síntoma | Causa | Solución |
|---|---|---|
| `android.os.NetworkOnMainThreadException` | Se abrió la conexión HTTP en el hilo principal. | Hacer la petición en un `ExecutorService` y volver al hilo principal con un `Handler`. |
| `java.lang.SecurityException: Permission denied (missing INTERNET permission?)` | Falta `<uses-permission android:name="android.permission.INTERNET" />`. | Declararlo en el manifiesto y reinstalar la app. |
| `SecurityException` al llamar a `getActiveNetwork()` | Falta el permiso `ACCESS_NETWORK_STATE`. | Declararlo en el manifiesto. |
| `android.view.ViewRootImpl$CalledFromWrongThreadException` | Se modificó una vista desde el hilo de fondo. | Tocar vistas solo en `exito()` / `error()`, que se ejecutan en el hilo principal. |
| La lista desplegable tapa el Spinner | `overlapAnchor=true` del estilo AppCompat y, en edge-to-edge, el alto calculado sin la barra de navegación. | `app:overlapAnchor="false"` y `setDropDownVerticalOffset(separación + barra de navegación)`. |
| Al elegir otra vez el mismo Pokémon no se abre la ficha | `onItemSelected()` solo se invoca si la posición cambia. | Botón «Ver ficha» y `seleccionarYMostrar()` cuando la posición no cambia. |
| Se abre una ficha al iniciar la app | El Spinner llama a `onItemSelected()` con la posición 0 al asignar el adaptador. | Usar un marcador en la posición 0 que no abre ficha. |
| La ficha no se cierra al tocar fuera | El `PopupWindow` no es enfocable o `setOutsideTouchable` es `false`. | `new PopupWindow(vista, ancho, alto, true)` y `setOutsideTouchable(true)`. |
| «Activity … has leaked window …PopupWindow…» en Logcat | La Activity se destruyó (p. ej. al girar) con la ficha abierta. | Cerrar la ficha en `onDestroy()`. |
| La ficha queda con un hueco | `LinearProgressIndicator.hide()` deja la vista invisible pero ocupando espacio. | `setVisibility(View.GONE)`. |
| El texto «Selecciona un Pokémon» se ve con el color normal | El color se asignó fijo en el XML del elemento y no según el estado. | Asignarlo en `getView()` con `MaterialColors.getColor(vista, attr)`. |
| `IllegalArgumentException: The style on this component requires your app theme to be Theme.MaterialComponents (or a descendant)` | El tema de la app no es Material. | Heredar de `Theme.Material3.*`. |
| `AAPT: error: resource style/X ... not found` | Estilo con punto en el nombre (`X.Algo`) sin `parent`: hereda de un estilo inexistente. | Agregar `parent=""` o crear el estilo padre. |
| `<Button>` se ve como botón clásico | La Activity no hereda de `AppCompatActivity`. | Heredar de `AppCompatActivity`. |
| Los colores no cambian con el fondo de pantalla | Falta la clase Application con `DynamicColors` en `android:name`, el dispositivo es anterior a Android 12 o la vista usa un color fijo. | Registrar la clase y usar `?attr/…`. |
| La app no cambia de paleta tras `settings put` | El proceso seguía vivo con el tema anterior. | `adb shell am force-stop <paquete>` y volver a iniciarla. |
| `adb: no devices/emulators found` | El emulador no ha arrancado o ADB no lo detecta. | Esperar el arranque y verificar con `adb devices`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Hay una app con el mismo paquete y otra firma. | `adb uninstall <paquete>` y reinstalar. |

---

## Conclusiones

El **Spinner** resuelve la elección de un valor entre muchos ocupando una sola línea de la pantalla. Su funcionamiento se basa en el patrón AdapterView + Adapter: los datos viven en una lista, el adaptador crea dos tipos de vista (elemento elegido y filas de la lista) y el `OnItemSelectedListener` reacciona a los cambios de posición. Entender que `onItemSelected()` no se repite para la misma posición llevó a agregar el botón «Ver ficha» y un marcador en la posición 0.

Con una lista de 1025 elementos el Spinner por sí solo es incómodo; combinado con un **buscador** tolerante (sin acentos ni mayúsculas, por fragmento o por número) se vuelve una herramienta rápida. La búsqueda no reemplaza al Spinner: lo **controla** con `setSelection()`, de modo que ambos caminos terminan en el mismo flujo.

La API de MediaWiki permitió obtener datos estructurados de WikiDex con dos consultas: la lista completa en una sola petición (`generator=templates`) y la ficha con TextExtracts y PageImages. Hacer la red en hilos de fondo y entregar los resultados con un `Handler` mantiene la interfaz fluida y cumple la regla de Android que prohíbe la red en el hilo principal.

`PopupWindow` cumple la idea de **contenedor flotante**: muestra información contextual sobre la pantalla sin ocultarla y se cierra con un toque fuera. El número de solicitud evita que respuestas tardías escriban en fichas ya cerradas.

Aunque Material Components no ofrece un estilo M3 para `Spinner`, al construir su fondo con los mismos roles y medidas verificados en la biblioteca (campo Outlined, menú y diálogo) el control se integra con el resto de componentes y responde a Material You y al modo oscuro.

Material Design 3 se activó con tres piezas (dependencia, tema `Theme.Material3.*` y `AppCompatActivity`) y Material You con `DynamicColors` en la clase `Application`. Al usar roles de color del tema en lugar de colores fijos, la misma interfaz se adapta al modo oscuro y a la paleta del sistema sin recompilar.

El flujo de terminal (Gradle, ADB y screencap) permite compilar, probar y documentar la aplicación de forma reproducible; las salidas de este manual se registraron al ejecutar los comandos.

---

## Preguntas de reflexión

1. ¿Qué diferencia hay entre `getView()` y `getDropDownView()` en el adaptador de un Spinner? ¿Qué pasaría si solo se sobrescribiera `getView()`?
2. ¿Por qué la primera posición del Spinner es un marcador y no el primer Pokémon? ¿Qué ocurriría al iniciar la app sin él?
3. Según la guía de Android, ¿cuándo conviene usar botones de opción en lugar de un Spinner? Da dos ejemplos de cada uno.
4. ¿Por qué no se puede descargar la lista de WikiDex dentro de `onCreate()` directamente? ¿Qué papel cumple el `Handler` con `Looper.getMainLooper()`?
5. ¿Qué ventaja tiene `generator=templates` frente a escribir en el código los títulos de las diez páginas de generación?
6. ¿Qué hacen `setFocusable` (argumento `true` del constructor) y `setOutsideTouchable(true)` en el `PopupWindow` de la ficha?
7. ¿Para qué sirve el número `solicitudActual`? Describe una secuencia de toques en la que, sin él, la ficha mostraría datos de otro Pokémon.
8. ¿Cuáles son las tres piezas que activan Material 3 y qué falla si falta cada una?
9. ¿Por qué `DynamicColors` se llama en la clase `Application` y no después de `setContentView()`?
10. ¿Qué ventaja tiene `?attr/colorPrimaryContainer` frente a un color hexadecimal fijo?
11. ¿Qué diferencia hay entre aplicar `style` y aplicar `android:theme` a un contenedor con varios botones?

---

## Retos de mejora

1. Agrega un `Spinner` de **generación** (Primera a Novena) que filtre los Pokémon del Spinner principal; usa el número nacional para saber a qué generación pertenece cada uno.
2. Conserva la lista descargada al girar la pantalla usando un `ViewModel` (androidx.lifecycle) para no volver a consultar WikiDex.
3. Guarda la lista en un archivo JSON en `getCacheDir()` y úsala cuando no haya conexión, mostrando la fecha de la última actualización.
4. Sustituye el Spinner por un menú desplegable expuesto (`TextInputLayout` con `Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu` y `MaterialAutoCompleteTextView`) y compara su comportamiento con el del Spinner con buscador.
5. Colorea los Chips de tipo con `materialThemeOverlay` o `app:chipBackgroundColor` usando roles del tema (por ejemplo `colorTertiaryContainer` para Fuego) sin escribir colores fijos.
6. Sobrescribe `materialButtonStyle` en el tema para que todos los botones sin `style` sean tonales y explica qué cambia.
7. Aplica `android:theme="@style/ThemeOverlay.Material3.Dark"` a un contenedor y describe por qué afecta a sus hijos.
8. Usa `DynamicColorsOptions` con `setPrecondition` para activar el color dinámico solo si una preferencia del usuario lo permite.
