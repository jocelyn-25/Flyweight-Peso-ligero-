# Editor de mapas con el patrón Flyweight (Peso Ligero)

Implementación en **Java** del patrón de diseño **Flyweight** aplicada a un editor de mapas / videojuego donde se repiten cientos de elementos (pinos, rocas, agua, cofres). Todo el código, los nombres, las variables y los mensajes están en español.

> **Autor:** _[tu nombre]_ · **Curso:** _[nombre del curso]_ · **Repositorio:** _[URL del repositorio Git]_

---

## 1. Problema y caso de uso

Un editor de mapas necesita representar miles de elementos repetidos: 200 pinos, 60 rocas, 80 celdas de agua, etc. Si cada elemento fuera un objeto independiente con su **propia textura cargada en memoria**, se duplicaría la misma información una y otra vez:

| Enfoque | Objetos con textura | Memoria de texturas (aprox.) |
|---|---|---|
| Sin Flyweight | 345 (uno por elemento) | ≈ 5520 KB |
| Con Flyweight | 4 (uno por tipo) | ≈ 64 KB |

*(Estimación basada en una textura simulada de 64×64 píxeles × 4 bytes = 16 KB por tipo; ver `TipoElemento`.)*

**Caso de uso:** el usuario coloca elementos en un mapa de 60×16 celdas. Cada elemento tiene un tipo (con textura y color) y una ubicación. El programa debe permitir repetir un mismo tipo en muchas posiciones **sin duplicar** la textura y el color.

## 2. Patrón aplicado: Flyweight

Flyweight permite manejar una gran cantidad de objetos pequeños **compartiendo el estado que tienen en común** y **recibiendo por parámetro el estado que es distinto** en cada uso.

### Estado intrínseco y estado extrínseco

| | Estado **intrínseco** | Estado **extrínseco** |
|---|---|---|
| Qué es | Lo que es igual en todos los elementos del mismo tipo | Lo que cambia en cada elemento colocado |
| En este proyecto | `nombre`, `textura`, `color` y los píxeles de la textura | posición `x`, `y` y `rotacionGrados` |
| Dónde vive | Dentro del flyweight (`TipoElemento`), **inmutable y compartido** | Fuera del flyweight (`ElementoColocado`, que pertenece al cliente) |
| Cómo se usa | La fábrica lo identifica con una clave (`ClaveTipo`) | Se **pasa como parámetro** en `dibujar(x, y, rotacionGrados)` |

### Roles del patrón

| Rol del patrón | Clase | Responsabilidad |
|---|---|---|
| Flyweight (interfaz) | `ElementoMapa` | Declara `dibujar(x, y, rotacionGrados)`; el estado extrínseco entra como parámetro. |
| Flyweight concreto | `TipoElemento` | Conserva **solo** el estado intrínseco; es inmutable (`final`) y su constructor es de paquete para que únicamente la fábrica lo cree. |
| Fábrica de Flyweights | `FabricaElementos` | Mantiene una caché `Map<ClaveTipo, TipoElemento>`; devuelve **la misma instancia** para una misma clave. |
| Clave intrínseca | `ClaveTipo` (`record`) | Identifica el estado intrínseco por valor (`nombre`, `textura`, `color`). |
| Contexto | `ElementoColocado` | Guarda el estado extrínseco (x, y, rotación) y una referencia al flyweight compartido. |
| Cliente | `EditorMapa` | Pide los tipos a la fábrica (nunca usa `new TipoElemento`) y administra los elementos colocados. |

### Función de la fábrica

`FabricaElementos.obtenerElemento(nombre, textura, color)`:

1. Construye la `ClaveTipo` con los datos intrínsecos.
2. Busca la clave en la caché.
3. Si **no existe**, crea el `TipoElemento`, lo guarda y lo devuelve.
4. Si **ya existe**, devuelve **la misma instancia** (reutilización).

El método es `synchronized` para que dos hilos no creen instancias duplicadas de una misma clave. Además lleva contadores (`getCantidadInstancias`, `getTotalSolicitudes`, `getReutilizaciones`) que se muestran en la ejecución.

### Limitaciones de separar y administrar ambos estados

- **Decidir la frontera no siempre es evidente.** Hay que analizar qué datos son realmente iguales en todos los objetos (intrínseco) y cuáles varían (extrínseco). Si se coloca en el flyweight un dato que sí cambia, se rompe el compartir; si se saca uno que es común, se pierde ahorro.
- **El cliente asume más trabajo.** Alguien debe **guardar** el estado extrínseco (aquí `ElementoColocado`) y **pasarlo** en cada llamada. Con millones de elementos, ese estado extrínseco sigue ocupando memoria (por eso conviene mantenerlo muy pequeño).
- **El flyweight debe ser inmutable.** Cualquier cambio en el estado compartido afectaría a todos los elementos que lo usan.
- **Se cambia memoria por CPU.** Cada elemento exige una búsqueda en la caché al crearse y un paso de parámetros al operar.
- **Complejidad innecesaria con pocos objetos.** Si hay pocas instancias o poca repetición, el patrón añade código sin aportar ahorro.
- **La caché puede crecer** si el número de claves distintas es grande y requiere cuidado en entornos multihilo (aquí se resuelve con `synchronized`; una versión de producción podría usar `ConcurrentHashMap`).

## 3. Estructura de carpetas

```
editor-mapas-flyweight/
├── README.md
├── ejecutar.sh                      # compila y ejecuta (Linux / macOS / Git Bash)
├── ejecutar.bat                     # compila y ejecuta (Windows)
├── .gitignore
├── src/
│   ├── editormapas/
│   │   ├── flyweight/               # Flyweight, Flyweight concreto, Fábrica y Clave
│   │   │   ├── ElementoMapa.java
│   │   │   ├── ClaveTipo.java
│   │   │   ├── TipoElemento.java
│   │   │   └── FabricaElementos.java
│   │   ├── contexto/                # Contexto con el estado extrínseco
│   │   │   └── ElementoColocado.java
│   │   └── aplicacion/              # Cliente y programa principal
│   │       ├── EditorMapa.java
│   │       └── Principal.java
│   └── pruebas/
│       └── PruebasFlyweight.java    # pruebas sin dependencias externas
└── docs/
    ├── flujo_agentico.md            # flujo de trabajo asistido por IA
    ├── infografia_patron.png        # infografía del patrón
    └── uml/
        ├── diagrama_clases.svg
        └── diagrama_secuencia.svg
```

## 4. Requisitos

- **JDK 17 o superior** (se usa `record`; desarrollado y probado con OpenJDK 21).
- No requiere Maven, Gradle ni librerías externas.
- Terminal con soporte UTF-8 para ver bien las tildes (en Windows, `ejecutar.bat` ya ejecuta `chcp 65001`).

Verifica tu versión con `javac -version`.

## 5. Cómo ejecutar

**Opción A: script (recomendada)**

```bash
# Linux / macOS / Git Bash
./ejecutar.sh

# Windows (cmd o PowerShell)
ejecutar.bat
```

**Opción B: comandos manuales**

```bash
# desde la raíz del repositorio
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")     # Linux/macOS
java -cp out editormapas.aplicacion.Principal                 # programa
java -cp out pruebas.PruebasFlyweight                         # pruebas
```

En Windows (cmd) la compilación manual sería:

```bat
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
```

### Salida esperada

Se generan 345 elementos con una semilla fija, por lo que las posiciones se repiten en cada ejecución. Solo cambian los códigos hexadecimales `@...` de las instancias (los asigna la JVM).

```text
=== EDITOR DE MAPAS: PATRÓN FLYWEIGHT ===

1) Colocando elementos en el mapa (60x16)...
  [Fábrica] Instancia NUEVA creada para la clave: Pino|pino_verde.png|#2E7D32
  [Fábrica] Instancia NUEVA creada para la clave: Roca|roca_gris.png|#757575
  [Fábrica] Instancia NUEVA creada para la clave: Agua|agua_azul.png|#1565C0
  [Fábrica] Instancia NUEVA creada para la clave: Cofre|cofre_madera.png|#8D6E63

2) Muestra de ubicaciones por tipo (misma instancia, distinta posición):
  Pino -> instancia @448139f0 usada por 200 elementos
      posición (39, 3) -> instancia @448139f0
      posición (10, 12) -> instancia @448139f0
      posición (13, 9) -> instancia @448139f0
  Roca -> instancia @7cca494b usada por 60 elementos
      posición (59, 4) -> instancia @7cca494b
      posición (2, 2) -> instancia @7cca494b
      posición (6, 13) -> instancia @7cca494b
  Agua -> instancia @7ba4f24f usada por 80 elementos
      posición (40, 9) -> instancia @7ba4f24f
      posición (41, 9) -> instancia @7ba4f24f
      posición (42, 9) -> instancia @7ba4f24f
  Cofre -> instancia @3b9a45b3 usada por 5 elementos
      posición (3, 2) -> instancia @3b9a45b3
      posición (12, 13) -> instancia @3b9a45b3
      posición (30, 7) -> instancia @3b9a45b3

3) Operación dibujar(): el estado extrínseco llega como parámetro:
  Dibujando Pino  [textura=pino_verde.png, color=#2E7D32] en (39,  3) con rotación 270°
  Dibujando Pino  [textura=pino_verde.png, color=#2E7D32] en (10, 12) con rotación   0°
  Dibujando Pino  [textura=pino_verde.png, color=#2E7D32] en (13,  9) con rotación 270°
  Dibujando Roca  [textura=roca_gris.png, color=#757575] en (59,  4) con rotación   0°
  Dibujando Roca  [textura=roca_gris.png, color=#757575] en ( 2,  2) con rotación 270°
  Dibujando Agua  [textura=agua_azul.png, color=#1565C0] en (40,  9) con rotación   0°
  Dibujando Agua  [textura=agua_azul.png, color=#1565C0] en (41,  9) con rotación   0°
  Dibujando Cofre [textura=cofre_madera.png, color=#8D6E63] en ( 3,  2) con rotación   0°

4) Verificación de reutilización:
  ¿El primer y el último pino comparten instancia (==)? true
  ¿La fábrica devuelve esa misma instancia al pedirla otra vez? true

5) Estadísticas:
  Elementos colocados en el mapa : 345
  Instancias de tipo creadas     : 4
  Solicitudes a la fábrica       : 346
  Reutilizaciones                : 342
  Memoria de texturas SIN Flyweight (aprox.): 5520 KB
  Memoria de texturas CON Flyweight (aprox.): 64 KB
  Ahorro aproximado: 98.8 %

6) Vista del mapa (P=Pino, R=Roca, A=Agua, C=Cofre):
  R....P...RP.......R..PP......PP.............................
  ..P....P..P.P...PP..P..R.R.P......R..PP.....................
  .RRC..PP.P.PP...R.P.P...P.PR..P.PPPRP.......................
  PP.P.R.R..........P.....P.........PP.PPP.....C..............
  ....P.P.PRP.RP..P.PP........P...P.P..PP.............R......R
  R.P..RP...P...PP..P.......PP..P.....................R.......
  ...RRP.PPP.....P...P...P....PPP.....P............R..........
  ....PPP.........R..P......R...CP.R.P..........R......R......
  .PPP.R.RP...R....PP.P....P.P.P...RP................R......R.
  R....P....P..PP..........P.P..R.........AAAAAAAAAAAAAAAA....
  ...P.....R.P..P.PP...........P...PPP....AAAAAAAAAAAAAAAA....
  .PP.P...R.P.P.....P..P..P.P.....PP...P..AAAAAAAAAAAAAAAA....
  ..P.PPP...P.PPP...P..PPP......P....P....AAAAAAAAAAAAAAAA....
  ......RP....C...PP...P.R.P.PP.P.........AAAAAAAAAAAAAAAA....
  PR......R...PPR.PPPP..P.P.P..P..P.PRPP.......R.R..........C.
  PP....P..R...PP.PRP.....P.RP..PP..P..P......R...............
```

Lo importante en esa salida:

- La fábrica crea **solo 4 instancias** (una por clave) y atiende **342 solicitudes reutilizando** una existente.
- En el punto 2 cada tipo muestra **varias posiciones distintas apuntando a la misma instancia** (`@...` idéntico).
- En el punto 3, `dibujar(x, y, rotación)` recibe el estado extrínseco como parámetro: la misma instancia de `Pino` dibuja en `(39, 3)`, `(10, 12)`, `(13, 9)`…
- El punto 4 confirma con `==` que se trata del mismo objeto.

### Pruebas

```text
  [OK]    Una misma clave devuelve la misma instancia
  [OK]    Claves distintas devuelven instancias distintas
  [OK]    Posiciones distintas producen dibujados distintos
  [OK]    dibujar() no conserva estado entre llamadas
  [OK]    Existen 2 instancias en la caché
  [OK]    Se registraron 11 solicitudes
  [OK]    Se reutilizó la instancia 9 veces
  [OK]    10 elementos colocados comparten 1 sola instancia
  [OK]    Un color con formato inválido es rechazado

Todas las pruebas pasaron.
```

## 6. Diagramas e infografía

- Diagrama de clases: [`docs/uml/diagrama_clases.svg`](docs/uml/diagrama_clases.svg)
- Diagrama de secuencia: [`docs/uml/diagrama_secuencia.svg`](docs/uml/diagrama_secuencia.svg)
- Infografía del patrón: [`docs/infografia_patron.png`](docs/infografia_patron.png)
- Flujo de trabajo asistido por IA: [`docs/flujo_agentico.md`](docs/flujo_agentico.md)

![Diagrama de clases](docs/uml/diagrama_clases.svg)

![Diagrama de secuencia](docs/uml/diagrama_secuencia.svg)
