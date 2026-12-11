# Flujo de trabajo asistido (agéntico)

Este documento describe cómo se construyó el repositorio con ayuda de un asistente de IA (Claude, de Anthropic, en un entorno con acceso a terminal y herramientas de archivos) y qué debe validar una persona antes de entregarlo.

## 1. Objetivo

Implementar en Java el patrón **Flyweight** para un editor de mapas / videojuego con muchos elementos repetidos, de forma que:

- el flyweight concreto conserve solo el **estado intrínseco** compartido (nombre, textura, color);
- el **estado extrínseco** (posición, rotación) se reciba como parámetro al operar;
- una **fábrica con caché** devuelva la misma instancia para la misma clave;
- la ejecución muestre varias ubicaciones que reutilizan una instancia por tipo;
- se entreguen README, UML (SVG), infografía y este documento.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Caso de uso | Editor de mapas o videojuego con muchos elementos repetidos; aplicar Flyweight en Java. |
| Criterios de aceptación | Flyweight concreto solo con estado intrínseco; fábrica con caché por clave; ejecución con múltiples ubicaciones reutilizando instancias; README con estado intrínseco/extrínseco, función de la fábrica y limitaciones. |
| Entregables obligatorios | URL del repositorio, código en carpetas con nombres y mensajes en español, `README.md`, `docs/flujo_agentico.md`, UML en SVG (clases y secuencia) y `docs/infografia_patron.png` con imágenes. |
| Restricciones | Nombres, variables y mensajes en español; UML solo en `.svg`; infografía con definición, funcionamiento, cuándo usarlo, ventajas y limitaciones. |

## 3. Pasos

1. **Análisis del caso.** Se decidió qué es intrínseco (`nombre`, `textura`, `color`, píxeles de la textura) y qué es extrínseco (`x`, `y`, `rotacionGrados`), y se eligieron los roles: `ElementoMapa` (Flyweight), `TipoElemento` (concreto), `FabricaElementos` (fábrica), `ClaveTipo` (clave), `ElementoColocado` (contexto) y `EditorMapa` (cliente).
2. **Diseño de la estructura de carpetas** por responsabilidad (`flyweight`, `contexto`, `aplicacion`, `pruebas`) sin dependencias externas.
3. **Implementación del código Java.** Flyweight inmutable, constructor de paquete, caché `Map<ClaveTipo, TipoElemento>` con `synchronized`, contadores de reutilización.
4. **Programa de demostración** (`Principal`) con semilla fija: 345 elementos, 4 instancias, muestra de posiciones por tipo con la identidad de la instancia, verificación con `==`, estadísticas y mapa en consola.
5. **Pruebas** sin librerías (`PruebasFlyweight`): misma clave → misma instancia, claves distintas → instancias distintas, `dibujar()` sin estado, contadores, validación de color.
6. **Compilación y ejecución reales** del código; la salida obtenida se copió al README.
7. **Diagramas UML en SVG** (clases y secuencia) generados con un script que escribe el SVG a mano; se renderizaron a imagen para revisarlos visualmente y se corrigieron solapamientos.
8. **Infografía PNG** dibujada con un script de Python (Pillow) usando ilustraciones propias (pino, roca, agua, cofre) y el mapa real producido por el programa; se revisó visualmente y se corrigió la maquetación.
9. **Documentación** (`README.md` y este archivo).
10. **Inicialización del repositorio Git** con un commit inicial (sin publicación remota; ver sección 6).

## 4. Agentes y herramientas utilizados

| Agente / herramienta | Uso |
|---|---|
| Asistente de IA (Claude) | Diseño, generación de código, documentación y revisión de resultados. |
| Terminal del entorno (bash) | Creación de archivos, compilación, ejecución y empaquetado. |
| OpenJDK 21 (módulo `jdk.compiler`) | Compilación y ejecución del programa y de las pruebas. En el entorno no existía el comando `javac`, por lo que se invocó el compilador mediante `java -m jdk.compiler/com.sun.tools.javac.Main`. |
| Python 3 + Pillow | Generación de la infografía PNG. |
| Python 3 + CairoSVG | Solo para renderizar los SVG a imagen y revisarlos visualmente; los entregables UML siguen siendo SVG. |
| Git | Control de versiones local. |

## 5. Archivos generados

```
README.md
ejecutar.sh
ejecutar.bat
.gitignore
src/editormapas/flyweight/ElementoMapa.java
src/editormapas/flyweight/ClaveTipo.java
src/editormapas/flyweight/TipoElemento.java
src/editormapas/flyweight/FabricaElementos.java
src/editormapas/contexto/ElementoColocado.java
src/editormapas/aplicacion/EditorMapa.java
src/editormapas/aplicacion/Principal.java
src/pruebas/PruebasFlyweight.java
docs/flujo_agentico.md
docs/infografia_patron.png
docs/uml/diagrama_clases.svg
docs/uml/diagrama_secuencia.svg
```

## 6. Validación

### 6.1 Verificaciones ya realizadas durante la generación

| Verificación | Resultado |
|---|---|
| El código compila con `-encoding UTF-8` | Correcto |
| `Principal` se ejecuta y muestra 4 instancias para 345 elementos | Correcto |
| `PruebasFlyweight`: 9 comprobaciones | Todas correctas |
| Los dos SVG son XML válido y se renderizan sin errores | Correcto |
| Revisión visual de los SVG y de la infografía (por el asistente, sobre imágenes renderizadas) | Correcto tras corregir solapamientos |

Limitación: estas verificaciones las hizo el propio asistente en su entorno. No sustituyen la revisión de una persona.

### 6.2 Validación humana (a completar por quien entrega)

Marca cada punto cuando lo hayas comprobado personalmente:

- [ ] Cloné/abrí el repositorio en mi equipo y ejecuté `ejecutar.sh` o `ejecutar.bat` con mi JDK; la salida muestra 4 instancias y todas las pruebas pasan.
- [ ] Leí el código y puedo explicar por qué `TipoElemento` solo guarda estado intrínseco y por qué `x`, `y` y `rotacionGrados` llegan por parámetro.
- [ ] Puedo explicar qué hace la fábrica cuando la clave existe y cuando no existe.
- [ ] Abrí los dos SVG en el navegador y coinciden con el código (nombres de clases, métodos y secuencia de llamadas).
- [ ] Revisé la infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones son correctos y legibles.
- [ ] Revisé que el README sea fiel a lo que hace el programa (incluidas las cifras de ahorro, que son **estimaciones** de texturas simuladas, no mediciones de memoria de la JVM).
- [ ] Completé mi nombre, curso y la URL del repositorio en el README.
- [ ] Publiqué el repositorio (GitHub/GitLab) y comprobé que la URL abre sin iniciar sesión (o con los permisos que pide el curso).
- [ ] Entregué la URL en Classroom.

**Validado por:** ____________________  **Fecha:** ____________

### 6.3 Aspectos que conviene revisar con criterio humano

- Que el nivel de detalle y los nombres en español cumplan lo que pide el curso.
- Que la cifra de ahorro (≈ 98,8 %) se presente como estimación, tal como aclara el README.
- Que los hashes de instancia (`@...`) de la salida cambien entre ejecuciones es normal: los asigna la JVM.
