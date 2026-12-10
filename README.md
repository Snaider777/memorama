# Memorama

A memory card game for Android, written in Kotlin. Play solo against the clock with a personal and global leaderboard, or play a seven round local tournament with a friend on the same phone. The cards are an original numbered deck from 2 to 20, served through an internal REST style API so the game works fully offline.

[Leer en español](#español)

<p align="center">
  <img src="docs/screenshots/gameplay.gif" width="260" alt="Two players taking turns in round 2">
</p>

| Sign in | Menu | Difficulty with personal best |
|---|---|---|
| <img src="docs/screenshots/01-login.png" width="240" alt="Sign in screen"> | <img src="docs/screenshots/02-menu.png" width="240" alt="Main menu"> | <img src="docs/screenshots/03-difficulty.png" width="240" alt="Difficulty bottom sheet"> |

| Easy board | Hard board with 30 cards | Board completed |
|---|---|---|
| <img src="docs/screenshots/04-board-easy.png" width="240" alt="Easy board in progress"> | <img src="docs/screenshots/05-board-hard.png" width="240" alt="Hard board in progress"> | <img src="docs/screenshots/06-victory.png" width="240" alt="Victory dialog"> |

| Leaderboard | Player two signs in | Two player turns | Round summary |
|---|---|---|---|
| <img src="docs/screenshots/07-leaderboard.png" width="180" alt="Leaderboard"> | <img src="docs/screenshots/08-player-two.png" width="180" alt="Player two sign in"> | <img src="docs/screenshots/09-two-players.png" width="180" alt="Two player board"> | <img src="docs/screenshots/10-round-summary.png" width="180" alt="Round summary"> |

## Features

* **Accounts.** Sign up with name, email and password. Passwords are stored as PBKDF2 hashes with a random salt, never as plain text. The session is remembered until you sign out.
* **Single player.** Three levels with 6, 10 or 15 pairs. A timer and a move counter run during the game, and every finished board is saved as a record.
* **Personal best.** The difficulty picker shows your best time and moves for each level before you start.
* **Leaderboard.** Top ten per level, sorted by time and then by moves, with gold, silver and bronze badges.
* **Two players.** Both players sign in with their own accounts. Seven rounds that grow from 3 to 12 pairs, a random first turn every round, a point and an extra turn for every pair, and a final winner or draw.
* **A board that always fits.** The layout engine tries every column count and picks the one that gives the largest card at a 3 by 4 ratio, so even 30 cards fit without scrolling.
* **Small animations.** 3D flip with `rotationY`, staggered deal, a golden pulse on every pair and a highlight on the player whose turn it is.

## Tech stack

| Area | Tools |
|---|---|
| Language and build | Kotlin, Gradle with Kotlin DSL, Android Gradle Plugin 9, version catalog |
| UI | Android Views, ViewBinding, Material Design 3, ConstraintLayout, GridLayout, RecyclerView, BottomSheetDialog |
| Data | SQLite through `SQLiteOpenHelper`, SharedPreferences for the session |
| Networking | Retrofit, OkHttp interceptor that serves the card catalog, Gson |
| Images | Glide |
| Security | PBKDF2 with HMAC SHA 256, 12,000 iterations, 16 byte salt, constant time comparison |
| Tests | JUnit 4, 46 unit tests over game logic, board layout, internal API, validation and hashing |

Minimum SDK 26 (Android 8.0), target SDK 36.

## Architecture

The code is split in three layers. Each layer only talks to the one below it, and the game rules are plain Kotlin with no Android imports, which is why they can be tested on the JVM.

```mermaid
flowchart TD
    subgraph UI["ui (Activities, layouts, animations)"]
        Login[LoginActivity] --> Menu[MainActivity]
        Menu --> Board[TableroActivity]
        Menu --> Ranking[LeaderboardActivity]
        Menu --> P2[LoginJugador2Activity] --> Board
    end
    subgraph Game["juego (pure Kotlin)"]
        Partida[PartidaMemoria]
        Reglas[ReglasJuego]
        Calc[CalculadoraTablero]
    end
    subgraph Data["data"]
        Repo[RepositorioCartas] --> Api[CartasApi with Retrofit]
        Api --> Interceptor[ServidorCartasInterceptor]
        Interceptor --> Assets[(assets/api/cartas.json)]
        Db[DatabaseHelper] --> Sqlite[(SQLite users and records)]
        Session[SesionGuardada]
    end
    Board --> Partida
    Board --> Calc
    Board --> Repo
    Board --> Db
    Menu --> Db
    Login --> Session
```

**Internal card API.** The board asks the repository for N cards. The repository calls `GET /api/cartas?limite=N&aleatorio=true` through Retrofit. An OkHttp interceptor answers the request before it reaches the network, reads the JSON catalog from `assets` and returns proper HTTP codes (200, 400, 404, 405 and 500). The app keeps the shape of a real client and server integration while running offline, and the interceptor is covered by its own tests.

**Game state.** `PartidaMemoria` holds the shuffled deck, the current turn, moves and pairs per player. The Activity only asks it to flip a card and to resolve a pair, then renders the result.

**Storage.** Two tables, `usuarios` and `records`, linked by a foreign key with cascade delete. The ranking is a JOIN ordered by time and moves, backed by an index.

## Project structure

```
app/src/main/java/io/github/snaider777/memorama/
├── data/        DatabaseHelper, RepositorioCartas, SesionGuardada, models
│   └── api/     CartasApi, ClienteApiInterna, ServidorCartasInterceptor
├── juego/       PartidaMemoria, ReglasJuego, CalculadoraTablero, Carta
├── ui/          Activities, RankingAdapter, AnimacionesCarta, shared helpers
└── util/        Seguridad (PBKDF2), Validaciones
app/src/main/assets/
├── api/cartas.json
└── cartas/      carta_02.jpg to carta_20.jpg
```

## Run it

You need JDK 17 or newer and the Android SDK with platform 37.1 installed (Android Studio installs both). The Gradle wrapper downloads Gradle 9.5 on the first run.

```bash
git clone https://github.com/Snaider777/memorama.git
cd memorama
./gradlew assembleDebug          # APK in app/build/outputs/apk/debug/
./gradlew testDebugUnitTest      # 46 unit tests
./gradlew installDebug           # install on a running emulator or device
```

On Windows use `gradlew.bat`. If Gradle cannot find the SDK, create `local.properties` with `sdk.dir=` pointing to your Android SDK folder. You can also open the folder in Android Studio and press Run.

Create two accounts to try the two player mode. Any email with a valid format works because everything stays on the device.

## Background and my part

Memorama was the final project of a mobile development course in my Systems Engineering degree, made by a team of five students who presented it together in class.

Every commit in this repository comes from my account. Following that history, my part was

* the first complete version of the game, with accounts, the timed solo mode, the seven round two player mode, the leaderboard and SQLite storage
* the numbered card deck added to the app assets
* the internal card API with Retrofit and an OkHttp interceptor, sign in by email, PBKDF2 hashing and the Material 3 interface with its animations
* the 46 unit tests
* the class presentation material in [`docs/presentacion`](docs/presentacion), with screenshots and demo videos
* the polish after the course, with a remembered session, the difficulty picker with personal bests, a real application id and this documentation

## License

All rights reserved. The code is public so it can be read and reviewed, but it may not be copied, modified or redistributed without the author's permission.

## Español

Memorama es un juego de memoria para Android escrito en Kotlin. Puedes jugar solo contra el reloj y competir en la tabla de posiciones, o jugar un torneo local de siete rondas con otra persona en el mismo teléfono. Las cartas son un mazo propio numerado del 2 al 20 y se sirven con una API interna al estilo REST, así que el juego funciona sin internet.

### Qué incluye

* **Cuentas** con nombre, correo y contraseña. La contraseña se guarda como hash PBKDF2 con sal aleatoria y la sesión queda abierta hasta que la cierres.
* **Un jugador** con tres niveles de 6, 10 y 15 parejas, cronómetro y contador de movimientos. Cada tablero terminado se guarda como récord.
* **Récord personal** visible en el selector de dificultad antes de empezar.
* **Tabla de posiciones** con los diez mejores tiempos por nivel, ordenados por tiempo y luego por movimientos.
* **Dos jugadores** con cuentas propias, siete rondas de 3 a 12 parejas, turno inicial sorteado en cada ronda, punto y turno extra por cada pareja y un ganador o empate al final.
* **Tablero que siempre cabe.** El cálculo prueba todas las columnas posibles y elige la que da la carta más grande, así que hasta 30 cartas entran sin desplazamiento.

### Tecnologías

Kotlin, Gradle con Kotlin DSL, Material Design 3, ViewBinding, SQLite, SharedPreferences, Retrofit, OkHttp, Gson, Glide y JUnit con 46 pruebas unitarias.

### Arquitectura

El código está en tres capas. La interfaz (Activities y animaciones) usa la lógica del juego, escrita en Kotlin puro y probada sin teléfono, y la capa de datos con el repositorio de cartas, la API interna y SQLite. El interceptor de OkHttp responde a `GET /api/cartas` leyendo el catálogo de `assets` con códigos HTTP reales, de modo que el cliente funciona igual que con un servidor remoto.

### Cómo ejecutarlo

Necesitas JDK 17 o superior y el Android SDK con la plataforma 37.1 (Android Studio instala ambos). Luego ejecuta `./gradlew assembleDebug` para generar el APK, `./gradlew testDebugUnitTest` para las pruebas y `./gradlew installDebug` para instalarlo en un emulador o teléfono conectado. En Windows usa `gradlew.bat`.

### Contexto y mi parte

Memorama fue el proyecto final de un curso de desarrollo móvil de Ingeniería en Sistemas, hecho por un equipo de cinco estudiantes que lo presentamos juntos en clase. Todos los commits de este repositorio salen de mi cuenta. Según ese historial, hice la primera versión completa del juego (cuentas, modo un jugador, modo de dos jugadores, tabla de posiciones y SQLite), el mazo de cartas, la API interna con Retrofit y OkHttp, el inicio de sesión por correo con PBKDF2, la interfaz Material 3 con sus animaciones, las 46 pruebas unitarias, el material de la presentación y las mejoras posteriores al curso.

### Licencia

Todos los derechos reservados. El código es público para que se pueda leer y revisar, pero no se puede copiar, modificar ni redistribuir sin permiso del autor.
