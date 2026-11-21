# Guion de la exposición · Memorama

Duración total: 10 minutos · 13 diapositivas · 5 integrantes (2 minutos cada uno).
El texto de cada diapositiva también está en las notas del orador del PowerPoint.

| Integrante | Tiempo | Diapositivas | Tema |
|---|---|---|---|
| 1 | 0:00 – 2:00 | 1 – 3 | Portada, agenda y qué es Memorama |
| 2 | 2:00 – 4:00 | 4 – 5 | Herramientas y arquitectura |
| 3 | 4:00 – 6:00 | 6 – 7 | API interna, base de datos y seguridad |
| 4 | 6:00 – 8:00 | 8 – 10 | Lógica del juego, tablero adaptable y pruebas |
| 5 | 8:00 – 10:00 | 11 – 13 | Interfaz, demo en video y conclusiones |

## 1. Portada

INTEGRANTE 1 (0:00 – 0:30). Buenos días. Somos el equipo de Memorama, un juego de memoria para Android que desarrollamos en Kotlin. Las cartas que ven son diseño propio del equipo: diecinueve cartas numeradas del 2 al 20. En los próximos diez minutos cada integrante explicará una parte del proyecto.

## 2. Agenda y distribución del equipo

INTEGRANTE 1 (0:30 – 1:00). Así nos dividimos la exposición: cinco bloques de dos minutos. Primero la introducción; luego herramientas y arquitectura; después los datos y la API interna; la lógica del juego con sus pruebas; y para cerrar, la interfaz con una demo en video.

## 3. ¿Qué es Memorama?

INTEGRANTE 1 (1:00 – 2:00). Memorama tiene cuatro funcionalidades principales. Primero, cuentas: cada jugador se registra con correo y contraseña, y la contraseña nunca se guarda en texto plano. Segundo, el modo un jugador, contra el reloj, con tres dificultades. Tercero, el modo dos jugadores: un torneo de siete rondas por turnos. Y cuarto, la tabla de posiciones con los mejores tiempos. A la derecha ven el menú principal real de la aplicación. Le doy la palabra al integrante 2.

## 4. Herramientas utilizadas

INTEGRANTE 2 (2:00 – 3:00). Estas son las herramientas. Programamos todo en Kotlin con Android Studio y Gradle. La interfaz usa Material Design 3 y ViewBinding para acceder a las vistas sin findViewById. Para las cartas usamos Retrofit, OkHttp y Gson, igual que con una API real, y Glide para cargar las imágenes. Los usuarios y récords se guardan en SQLite. Tenemos 46 pruebas con JUnit y todo el trabajo está versionado en GitHub con ramas.

## 5. Arquitectura en capas

INTEGRANTE 2 (3:00 – 4:00). El código está organizado en tres capas. Arriba la presentación: las Activities con sus layouts, el adaptador del ranking y las animaciones. En medio el dominio: la partida, las reglas y el cálculo del tablero, escritos en Kotlin puro. Abajo los datos: el repositorio de cartas, la API interna y SQLite. Cada capa solo conoce a la de abajo. Gracias a eso pudimos cambiar Picsum por nuestras propias cartas sin tocar la interfaz, y probar la lógica sin un teléfono. Paso la palabra al integrante 3.

## 6. API interna de cartas

INTEGRANTE 3 (4:00 – 5:00). En lugar de descargar imágenes de Picsum, servimos nuestras propias cartas con una API interna. El tablero pide N cartas al repositorio; el repositorio usa Retrofit con el endpoint GET /api/cartas. La clave está en el Interceptor de OkHttp: atrapa la petición antes de que salga a la red y responde como si fuera un servidor, leyendo el catálogo JSON de la carpeta assets. Abajo ven una respuesta real. Así el juego funciona sin internet y conservamos la misma estructura de una API profesional.

## 7. Base de datos y seguridad

INTEGRANTE 3 (5:00 – 6:00). Los datos viven en SQLite con dos tablas relacionadas uno a muchos: usuarios y records. Cada récord apunta al usuario por su id, y el ranking se arma con un JOIN ordenado por tiempo y movimientos. En seguridad: el inicio de sesión es con correo, y la contraseña se transforma con PBKDF2 y una sal aleatoria; en la base solo queda el hash. Los formularios validan en línea, como ven en la captura, y ante un error de acceso mostramos un mensaje genérico. Le paso la palabra al integrante 4.

## 8. Lógica del juego

INTEGRANTE 4 (6:00 – 7:00). Toda la lógica vive en la clase PartidaMemoria, sin código de Android. Al tocar una carta llamamos a voltear. Cuando hay dos cartas visibles, el tablero espera 700 milisegundos y llama a resolver. Si coinciden, el jugador suma un punto y repite turno; si no, se ocultan y el turno pasa al rival. En dos jugadores hay siete rondas que crecen de 3 a 12 parejas, como muestra el gráfico; en un jugador se elige entre 6, 10 o 15 parejas.

## 9. Un tablero que siempre encaja

INTEGRANTE 4 (7:00 – 7:40). Un requisito era que el tablero no se saliera de la pantalla. La clase CalculadoraTablero prueba todas las cantidades de columnas, calcula qué tamaño de carta cabe a lo ancho y a lo alto respetando la proporción 3 a 4, y elige la que da la carta más grande. Por eso Fácil queda en 3 por 4, Medio en 4 por 5 y Difícil en 5 por 6, siempre sin scroll. Estas capturas son del emulador.

## 10. Calidad y pruebas

INTEGRANTE 4 (7:40 – 8:00). Para asegurar la calidad escribimos 46 pruebas unitarias en siete clases, y todas pasan. La más grande prueba la partida: turnos, parejas, fallos y fin del tablero. También probamos la API interna con todos sus códigos de respuesta, la seguridad y el cálculo del tablero. Además revisamos el código y jugamos partidas completas en el emulador. Le doy la palabra al integrante 5.

## 11. Diseño de interfaz y animaciones

INTEGRANTE 5 (8:00 – 8:50). El diseño parte de las propias cartas: tomamos su vino, crema y dorado para todo el tema Material 3, con títulos en serif como los números de las cartas. Agregamos animaciones discretas: el volteo en 3D con rotationY, la entrada escalonada del tablero, un pulso con borde dorado al encontrar pareja y el resaltado del jugador en turno. La animación del centro es una grabación real del emulador.

## 12. Demo: el juego en acción

INTEGRANTE 5 (8:50 – 9:30). Ahora lo vemos funcionando. Haz clic en el video de la izquierda: modo un jugador en Fácil, con el volteo de cartas, el cronómetro y el récord al final. Luego el de la derecha: dos jugadores, con sorteo de turno, puntos por pareja y el resumen de fin de ronda. Los videos están acelerados para que entren en el tiempo.

## 13. Conclusiones

INTEGRANTE 5 (9:30 – 10:00). En conclusión: logramos servir nuestras propias cartas con una API interna que funciona sin internet, separamos la lógica de la interfaz y la respaldamos con 46 pruebas, y diseñamos una interfaz coherente con la identidad de las cartas. Como próximos pasos proponemos un ViewModel para conservar la partida, un modo en línea, más mazos y sonido. Muchas gracias, ¿tienen alguna pregunta?

## Consejos

- Las animaciones de cada diapositiva arrancan solas al entrar; no hace falta hacer clic para que aparezca el contenido.
- En la diapositiva 12, haz clic sobre cada video para reproducirlo.
- Cambia los textos «Integrante 1…5» de la portada por los nombres reales del equipo.
