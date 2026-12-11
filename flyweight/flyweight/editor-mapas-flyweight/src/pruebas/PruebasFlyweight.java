package pruebas;

import editormapas.aplicacion.EditorMapa;
import editormapas.flyweight.ElementoMapa;
import editormapas.flyweight.FabricaElementos;

/**
 * Pruebas mínimas sin dependencias externas. Termina con código 1 si alguna falla.
 */
public class PruebasFlyweight {

    private static int fallos = 0;

    public static void main(String[] args) {
        mismaClaveMismaInstancia();
        clavesDistintasInstanciasDistintas();
        dibujarNoModificaElEstadoCompartido();
        contadoresDeLaFabrica();
        editorReutilizaInstancias();
        rechazaColorInvalido();

        System.out.println();
        if (fallos == 0) {
            System.out.println("Todas las pruebas pasaron.");
        } else {
            System.out.println("Pruebas fallidas: " + fallos);
            System.exit(1);
        }
    }

    private static void mismaClaveMismaInstancia() {
        FabricaElementos f = new FabricaElementos(false);
        ElementoMapa a = f.obtenerElemento("Pino", "pino.png", "#2E7D32");
        ElementoMapa b = f.obtenerElemento("Pino", "pino.png", "#2E7D32");
        verificar(a == b, "Una misma clave devuelve la misma instancia");
    }

    private static void clavesDistintasInstanciasDistintas() {
        FabricaElementos f = new FabricaElementos(false);
        ElementoMapa a = f.obtenerElemento("Pino", "pino.png", "#2E7D32");
        ElementoMapa b = f.obtenerElemento("Roca", "roca.png", "#757575");
        ElementoMapa c = f.obtenerElemento("Pino", "pino_nevado.png", "#2E7D32");
        verificar(a != b && a != c && b != c, "Claves distintas devuelven instancias distintas");
    }

    private static void dibujarNoModificaElEstadoCompartido() {
        FabricaElementos f = new FabricaElementos(false);
        ElementoMapa pino = f.obtenerElemento("Pino", "pino.png", "#2E7D32");
        String m1 = pino.dibujar(1, 2, 0);
        String m2 = pino.dibujar(9, 8, 90);
        String m1Repetido = pino.dibujar(1, 2, 0);
        verificar(!m1.equals(m2), "Posiciones distintas producen dibujados distintos");
        verificar(m1.equals(m1Repetido), "dibujar() no conserva estado entre llamadas");
    }

    private static void contadoresDeLaFabrica() {
        FabricaElementos f = new FabricaElementos(false);
        for (int i = 0; i < 10; i++) {
            f.obtenerElemento("Agua", "agua.png", "#1565C0");
        }
        f.obtenerElemento("Roca", "roca.png", "#757575");
        verificar(f.getCantidadInstancias() == 2, "Existen 2 instancias en la caché");
        verificar(f.getTotalSolicitudes() == 11, "Se registraron 11 solicitudes");
        verificar(f.getReutilizaciones() == 9, "Se reutilizó la instancia 9 veces");
    }

    private static void editorReutilizaInstancias() {
        FabricaElementos f = new FabricaElementos(false);
        EditorMapa editor = new EditorMapa(10, 10, f);
        for (int i = 0; i < 10; i++) {
            editor.colocar("Pino", "pino.png", "#2E7D32", i, i, 0);
        }
        boolean todosIguales = editor.getElementos().stream()
                .allMatch(e -> e.getTipo() == editor.getElementos().get(0).getTipo());
        verificar(editor.getElementos().size() == 10 && f.getCantidadInstancias() == 1 && todosIguales,
                "10 elementos colocados comparten 1 sola instancia");
    }

    private static void rechazaColorInvalido() {
        FabricaElementos f = new FabricaElementos(false);
        boolean lanzo = false;
        try {
            f.obtenerElemento("Pino", "pino.png", "verde");
        } catch (IllegalArgumentException e) {
            lanzo = true;
        }
        verificar(lanzo, "Un color con formato inválido es rechazado");
    }

    private static void verificar(boolean condicion, String descripcion) {
        System.out.println((condicion ? "  [OK]    " : "  [FALLO] ") + descripcion);
        if (!condicion) {
            fallos++;
        }
    }
}
