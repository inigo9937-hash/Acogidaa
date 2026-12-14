# Acogida Bilbao

> **Guía fácil y accesible de acogida para personas recién llegadas a Bilbao**: pasos clave,
> recursos locales, lectura fácil, frases útiles y traductor con IA.

**Acogida Bilbao** es una aplicación Android pensada para acompañar a quienes acaban de
llegar a Bilbao (Bizkaia, País Vasco). Reúne en un solo lugar los trámites esenciales
(empadronamiento, sanidad, transporte, empleo, asesoría jurídica…), un directorio de
servicios de acogida de la ciudad, frases de emergencia en cuatro idiomas y un traductor
potenciado por **Gemini** con voz y lectura fácil, para que la información sea comprensible
para cualquier persona, con independencia del idioma que hable.

---

## Índice

- [Características](#características)
- [La guía: 8 pasos clave](#la-guía-8-pasos-clave)
- [Recursos locales de Bilbao](#recursos-locales-de-bilbao)
- [Contactos de emergencia y frases SOS](#contactos-de-emergencia-y-frases-sos)
- [Idiomas e inteligencia artificial](#idiomas-e-inteligencia-artificial)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Puesta en marcha](#puesta-en-marcha)
- [Tests](#tests)
- [Stack tecnológico](#stack-tecnológico)

---

## Características

- **Guía de acogida paso a paso** con 8 trámites esenciales, cada uno con resumen, caja de
  *lectura fácil*, por qué es importante, documentación necesaria, instrucciones y consejos.
- **Lista de pasos interactiva**: búsqueda, filtros por categoría y opción de marcar cada
  paso como completado (progreso persistente).
- **Directorio de recursos locales** (Harreragune, Ayuntamiento, Osakidetza, Barik, Lanbide,
  Cruz Roja, CEAR, Cáritas…) con dirección, horario, teléfono, email, web y ubicación en el
  mapa, con acciones directas: **llamar**, **escribir**, **abrir en el mapa**.
- **Contactos de emergencia** (112, violencia de género, Osakidetza 24 h, 010, 092) con
  marcación directa y **frases SOS** útiles en español, euskera, inglés y francés.
- **Traductor con IA (Gemini)**: texto a texto con respuesta en *streaming*, intercambio de
  idiomas, historial y traducción de frases rápidas.
- **Traducción por voz**: dicta una frase y la app la transcribe, traduce y puede **leerla
  en voz alta** en el idioma de destino (TextToSpeech + SpeechRecognizer).
- **Lectura fácil** (*easy read*): modo global que simplifica los textos de toda la guía.
- **Multilingüe de serie**: interfaz en español, euskera, inglés y francés; contenido de la
  guía traducible a **15 idiomas** (árabe, chino, hindi, ruso, ucraniano, rumano, portugués,
  urdu, wolof, bengalí, italiano…) incluidos idiomas RTL y **cualquier idioma personalizado**
  vía IA.
- **Compartir con QR**: genera un código QR (con generador propio y corrección de errores
  Reed–Solomon) para compartir la guía, además del enlace por texto.
- **Datos actualizables con IA**: refresco del contenido cívico con fuentes verificadas y
  fecha de última actualización, con caché local para funcionar sin conexión.
- **Diseño adaptativo**: barra de navegación inferior en móvil y raíl lateral en pantallas
  anchas, tipografías propias (Outfit + Plus Jakarta Sans), mascota guía y tema Material 3.

## La guía: 8 pasos clave

| # | Paso | Categoría | Coste |
|---|---|---|---|
| 1 | **Empadronamiento en Bilbao** | Esenciales | Gratuito · Cita previa |
| 2 | **Harreragune (Primera Acogida)** | Esenciales | Gratuito · Primera acogida |
| 3 | **Centro de Salud y Tarjeta Sanitaria (TIS)** | Salud | Gratuito |
| 4 | **Tarjeta Barik y Transporte Público** | Transporte | Desde 3 € la tarjeta |
| 5 | **Orientación Jurídica y Extranjería** | Vivienda y legal | Gratuito |
| 6 | **Empleo y Formación en Lanbide** | Trabajo y social | Gratuito |
| 7 | **Servicios Sociales y Apoyo Básico** | Trabajo y social | Gratuito |
| 8 | **Idiomas, Colegio y Centros Cívicos** | Educación | Gratuito / Público |

Cada paso incluye además recursos enlazados del directorio local y está disponible
íntegramente en **español y euskera** de forma nativa.

## Recursos locales de Bilbao

El directorio incluye servicios como **Harreragune Bilbao** (primera acogida), la **OAC
San Agustín** del Ayuntamiento, **Osakidetza** y Salud Responde, el **Consorcio de
Transportes de Bizkaia (Barik)**, **Biltzen · Aholku-Sarea** (asesoría jurídica),
**Lanbide**, **Cruz Roja Bizkaia**, **CEAR Euskadi** (refugio y asilo) y **Cáritas
Bizkaia**, con su distrito, dirección, horario, si requiere cita previa y si es gratuito.

## Contactos de emergencia y frases SOS

| Teléfono | Servicio |
|---|---|
| **112** | Emergencias generales (SOS Deiak) — ambulancia, bomberos, policía, con soporte multilingüe |
| **900 840 111** | Violencia de género (Euskadi) — gratuito, confidencial, 24 h, más de 50 idiomas |
| **010** | Ayuntamiento de Bilbao — información y citas (desde fuera: 944 010 010) |
| **900 203 050** | Osakidetza — consejo médico 24/7 |
| **092** | Udaltzaingoa (Policía Municipal de Bilbao) |

La pantalla **SOS** reúne además frases de cortesía, saludo, padrón, salud, idiomas,
transporte y emergencias en **español, euskera, inglés y francés**, con reproducción por voz.

## Idiomas e inteligencia artificial

La app integra **Gemini a través de Firebase AI Logic** (protegido con **App Check**):

- **Traducción cívica** instruida específicamente para recién llegados a Bilbao: lenguaje
  claro y empático, conservando nombres propios locales (Harreragune, Osakidetza, Barik,
  Padrón…) para reconocer carteles y oficinas.
- **Salida estructurada** (JSON Schema) para traducir pasos completos de la guía sin perder
  la estructura, con reintentos y manejo de errores transitorios (429/503/504).
- **Streaming** de respuestas para traducciones de texto inmediatas.
- **Traducción de voz a voz**: transcripción con `SpeechRecognizer` → traducción → lectura
  con `TextToSpeech` en el idioma de destino.
- **Caché persistente** (DataStore) de traducciones y de los datos cívicos actualizados,
  con fuentes verificadas y fecha de refresco.

## Arquitectura

Aplicación nativa Android con **Kotlin + Jetpack Compose** bajo un patrón **MVVM**
reactivo:

```
UI (Compose + Navigation)  →  AcogidaViewModel (StateFlow)  →  Repositorios  →  Gemini / DataStore
```

- **`model/GuideModels`** — dominio de la guía: `GuideStep`, `BilbaoResource`,
  `EmergencyContact`, `UsefulPhrase`, idiomas y metadatos de actualización.
- **`data/BilbaoGuideContent`** y **`data/BilbaoResourcesData`** — contenido editorial de
  la guía y del directorio local (ES/EU nativos).
- **`data/GeminiTranslationRepository`** — cliente de Gemini (Firebase AI Logic): esquemas
  estructurados, streaming, timeouts y reintentos.
- **`data/PreferencesRepository`** — persistencia con **DataStore**: idioma, lectura fácil,
  pasos completados, recursos guardados, historial y caché de IA.
- **`data/LocalizedUiText`** — toda la interfaz localizada (ES/EU/EN/FR).
- **`ui/screens`** — Home, StepsList, StepDetail, Translator, Resources y SosPhrases.
- **`util/`** — `SpeechHelper` (TTS + reconocimiento de voz), `QrCodeGenerator` (QR propio
  con Reed–Solomon) y `AppCheckInit` (App Check reCAPTCHA).

## Estructura del proyecto

```
Acogidaa/
├── app/
│   ├── build.gradle.kts              # Módulo de la app (SDK 24–36, Compose, Firebase)
│   └── src/
│       ├── main/java/com/example/
│       │   ├── MainActivity.kt       # Entry point + navegación (5 pestañas)
│       │   ├── model/GuideModels.kt  # Modelo de dominio de la guía
│       │   ├── data/
│       │   │   ├── BilbaoGuideContent.kt        # Pasos de la guía (ES/EU)
│       │   │   ├── BilbaoResourcesData.kt       # Recursos, emergencias y frases
│       │   │   ├── GeminiTranslationRepository.kt  # Traducción IA con Gemini
│       │   │   ├── LocalizedUiText.kt           # UI localizada
│       │   │   └── PreferencesRepository.kt     # DataStore (prefs + caché IA)
│       │   ├── ui/
│       │   │   ├── AcogidaViewModel.kt          # Estado de la app (MVVM)
│       │   │   ├── screens/          # Home, Steps, StepDetail, Translator, Resources, SOS
│       │   │   ├── components/       # Componentes comunes + QrShareDialog
│       │   │   └── theme/            # Color, Theme, Type (Material 3)
│       │   └── util/                 # SpeechHelper, QrCodeGenerator, AppCheckInit
│       ├── test/                     # Tests unitarios (JUnit, Robolectric)
│       └── androidTest/              # Tests instrumentados (Espresso, Compose UI)
├── gradle/libs.versions.toml         # Catálogo de versiones
├── google-services.json              # Configuración de Firebase
├── metadata.json                     # Metadatos del proyecto (AI Studio)
├── .env.example                      # Variables de entorno
└── build.gradle.kts / settings.gradle.kts
```

## Puesta en marcha

### Requisitos

- **Android Studio** (Hedgehog o superior recomendado) con **JDK 11+**
- Dispositivo o emulador con **Android 7.0 (API 24)** o superior
- Un proyecto de **Firebase** con **Firebase AI Logic** (Gemini) y **App Check** habilitados

### 1. Clonar el repositorio

```bash
git clone https://github.com/inigo9937-hash/Acogidaa.git
cd Acogidaa
```

### 2. Configurar Firebase

1. Crea un proyecto en la [consola de Firebase](https://console.firebase.google.com/) y
   añade una app Android con el `applicationId` `com.aistudio.acogidabilbao.bzk48w`.
2. Habilita **Firebase AI Logic** (Gemini) y **App Check** con el proveedor reCAPTCHA.
3. Descarga tu `google-services.json` y colócalo en la raíz del proyecto (o actualiza el
   incluido si usas tu propio proyecto).

> No se necesita ninguna `GEMINI_API_KEY`: las llamadas a Gemini se realizan a través de
> Firebase AI Logic con App Check (ver `.env.example`).

### 3. Compilar y ejecutar

Desde Android Studio, o por línea de comandos:

```bash
./gradlew assembleDebug      # compilar
./gradlew installDebug       # instalar en el dispositivo/emulador
```

> **Nota sobre firmas:** la configuración de *signing* del `build.gradle.kts` está pensada
> para entornos de AI Studio (keystore de subida vía variables de entorno
> `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`). Para desarrollo local basta con la
> variante `debug`, ya configurada.

## Tests

- **Tests unitarios** — JUnit + Robolectric + `kotlinx-coroutines-test`:

  ```bash
  ./gradlew testDebugUnitTest
  ```

- **Tests instrumentados** — Espresso y Compose UI Testing (requieren dispositivo/emulador):

  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Arquitectura | MVVM, Kotlin Coroutines, Flow/StateFlow |
| IA | Gemini vía Firebase AI Logic (JSON Schema, streaming), App Check (reCAPTCHA) |
| Persistencia | DataStore Preferences (preferencias + caché de traducciones) |
| Voz | TextToSpeech + SpeechRecognizer |
| Imágenes | Coil |
| QR | Generador propio (Reed–Solomon, sin dependencias externas) |
| Build | Gradle (Kotlin DSL), Version Catalog, Secrets Plugin, Google Services Plugin |
| Tests | JUnit, Robolectric, Espresso, Compose UI Test |

---

*Guía fácil y accesible de acogida para personas recién llegadas a Bilbao — pasos clave,
recursos locales, lectura fácil y frases útiles.*
