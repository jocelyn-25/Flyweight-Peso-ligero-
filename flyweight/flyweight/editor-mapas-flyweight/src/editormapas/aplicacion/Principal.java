package editormapas.aplicacion;

import editormapas.contexto.ElementoColocado;
import editormapas.flyweight.ElementoMapa;
import editormapas.flyweight.FabricaElementos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Demostración del patrón Flyweight en un editor de mapas.
 * Coloca cientos de elementos y comprueba que solo existen 4 instancias de tipo.
 */
public class Principal {

    private static final int ANCHO = 60;
    private static final int ALTO = 16;

    public static void main(String[] args) {
        System.out.println("=== EDITOR DE MAPAS: PATRÓN FLYWEIGHT ===");
        System.out.println();

        FabricaElementos fabrica = new FabricaElementos(true);
        EditorMapa editor = new EditorMapa(ANCHO, ALTO, fabrica);
        Random azar = new Random(2026); // semilla fija: la ejecución es repetible

        System.out.println("1) Colocando elementos en el mapa (" + ANCHO + "x" + ALTO + ")...");
        // 200 pinos dispersos en la zona oeste
        for (int i = 0; i < 200; i++) {
            editor.colocar("Pino", "pino_verde.png", "#2E7D32",
                    azar.nextInt(40), azar.nextInt(ALTO), azar.nextInt(4) * 90);
        }
        // 60 rocas repartidas por todo el mapa
        for (int i = 0; i < 60; i++) {
            editor.colocar("Roca", "roca_gris.png", "#757575",
                    azar.nextInt(ANCHO), azar.nextInt(ALTO), azar.nextInt(4) * 90);
        }
        // un lago de 16x5 celdas = 80 elementos de agua
        for (int y = 9; y < 14; y++) {
            for (int x = 40; x < 56; x++) {
                editor.colocar("Agua", "agua_azul.png", "#1565C0", x, y, 0);
            }
        }
        // 5 cofres en posiciones fijas
        int[][] posicionesCofres = {{3, 2}, {12, 13}, {30, 7}, {45, 3}, {58, 14}};
        for (int[] p : posicionesCofres) {
            editor.colocar("Cofre", "cofre_madera.png", "#8D6E63", p[0], p[1], 0);
        }
        System.out.println();

        System.out.println("2) Muestra de ubicaciones por tipo (misma instancia, distinta posición):");
        mostrarMuestraPorTipo(editor, 3);
        System.out.println();

        System.out.println("3) Operación dibujar(): el estado extrínseco llega como parámetro:");
        List<ElementoColocado> elementos = editor.getElementos();
        List<String> dibujados = editor.dibujarTodo();
        for (int i : new int[]{0, 1, 2, 200, 201, 260, 261, 340}) {
            System.out.println("  " + dibujados.get(i));
        }
        System.out.println();

        System.out.println("4) Verificación de reutilización:");
        ElementoMapa primerPino = elementos.get(0).getTipo();
        ElementoMapa ultimoPino = elementos.get(199).getTipo();
        System.out.println("  ¿El primer y el último pino comparten instancia (==)? " + (primerPino == ultimoPino));
        ElementoMapa pedidoOtraVez = fabrica.obtenerElemento("Pino", "pino_verde.png", "#2E7D32");
        System.out.println("  ¿La fábrica devuelve esa misma instancia al pedirla otra vez? " + (pedidoOtraVez == primerPino));
        System.out.println();

        System.out.println("5) Estadísticas:");
        int totalElementos = elementos.size();
        int instancias = fabrica.getCantidadInstancias();
        long bytesSin = (long) totalElementos * fabrica.getBytesPorTipo();
        long bytesCon = fabrica.getBytesCompartidos();
        System.out.println("  Elementos colocados en el mapa : " + totalElementos);
        System.out.println("  Instancias de tipo creadas     : " + instancias);
        System.out.println("  Solicitudes a la fábrica       : " + fabrica.getTotalSolicitudes());
        System.out.println("  Reutilizaciones                : " + fabrica.getReutilizaciones());
        System.out.println("  Memoria de texturas SIN Flyweight (aprox.): " + bytesSin / 1024 + " KB");
        System.out.println("  Memoria de texturas CON Flyweight (aprox.): " + bytesCon / 1024 + " KB");
        System.out.println("  Ahorro aproximado: " + String.format("%.1f", 100.0 * (bytesSin - bytesCon) / bytesSin) + " %");
        System.out.println();

        System.out.println("6) Vista del mapa (P=Pino, R=Roca, A=Agua, C=Cofre):");
        System.out.print(editor.renderizarCuadricula());
    }

    /** Muestra, por cada tipo, algunas ubicaciones y la identidad de la instancia compartida. */
    private static void mostrarMuestraPorTipo(EditorMapa editor, int maximoPorTipo) {
        Map<ElementoMapa, List<ElementoColocado>> porTipo = new LinkedHashMap<>();
        for (ElementoColocado e : editor.getElementos()) {
            porTipo.computeIfAbsent(e.getTipo(), k -> new ArrayList<>()).add(e);
        }
        for (Map.Entry<ElementoMapa, List<ElementoColocado>> entrada : porTipo.entrySet()) {
            ElementoMapa tipo = entrada.getKey();
            List<ElementoColocado> lista = entrada.getValue();
            System.out.println("  " + tipo.getNombre() + " -> instancia @"
                    + Integer.toHexString(System.identityHashCode(tipo))
                    + " usada por " + lista.size() + " elementos");
            for (int i = 0; i < Math.min(maximoPorTipo, lista.size()); i++) {
                ElementoColocado e = lista.get(i);
                System.out.println("      posición (" + e.getX() + ", " + e.getY() + ") -> instancia @"
                        + Integer.toHexString(System.identityHashCode(e.getTipo())));
            }
        }
    }
}
