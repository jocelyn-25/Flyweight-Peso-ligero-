package editormapas.aplicacion;

import editormapas.contexto.ElementoColocado;
import editormapas.flyweight.ElementoMapa;
import editormapas.flyweight.FabricaElementos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rol CLIENT.
 *
 * Es el editor de mapas: pide los tipos a la fábrica (nunca usa "new" sobre
 * ellos) y guarda los elementos colocados con su posición.
 */
public class EditorMapa {

    private final int ancho;
    private final int alto;
    private final FabricaElementos fabrica;
    private final List<ElementoColocado> elementos = new ArrayList<>();

    public EditorMapa(int ancho, int alto, FabricaElementos fabrica) {
        this.ancho = ancho;
        this.alto = alto;
        this.fabrica = fabrica;
    }

    /** Coloca un elemento: obtiene el flyweight compartido y le añade la posición. */
    public void colocar(String nombre, String textura, String color, int x, int y, int rotacionGrados) {
        if (x < 0 || x >= ancho || y < 0 || y >= alto) {
            throw new IllegalArgumentException("Posición fuera del mapa: (" + x + ", " + y + ")");
        }
        ElementoMapa tipo = fabrica.obtenerElemento(nombre, textura, color);
        elementos.add(new ElementoColocado(tipo, x, y, rotacionGrados));
    }

    /** Pide a cada elemento colocado que se dibuje; devuelve los mensajes generados. */
    public List<String> dibujarTodo() {
        List<String> mensajes = new ArrayList<>();
        for (ElementoColocado e : elementos) {
            mensajes.add(e.dibujar());
        }
        return mensajes;
    }

    /** Dibuja en la cuadrícula de consola; los elementos posteriores se pintan encima. */
    public String renderizarCuadricula() {
        char[][] cuadricula = new char[alto][ancho];
        for (char[] fila : cuadricula) {
            java.util.Arrays.fill(fila, '.');
        }
        for (ElementoColocado e : elementos) {
            cuadricula[e.getY()][e.getX()] = e.getTipo().getSimbolo();
        }
        StringBuilder sb = new StringBuilder();
        for (char[] fila : cuadricula) {
            sb.append("  ").append(new String(fila)).append(System.lineSeparator());
        }
        return sb.toString();
    }

    public List<ElementoColocado> getElementos() {
        return Collections.unmodifiableList(elementos);
    }

    public FabricaElementos getFabrica() {
        return fabrica;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }
}
