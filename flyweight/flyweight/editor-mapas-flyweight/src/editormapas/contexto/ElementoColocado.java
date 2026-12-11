package editormapas.contexto;

import editormapas.flyweight.ElementoMapa;

/**
 * CONTEXTO (objeto ligero por cada elemento colocado en el mapa).
 *
 * Guarda el ESTADO EXTRÍNSECO (x, y, rotación) y una referencia al flyweight
 * compartido que contiene el estado intrínseco. Al dibujar, entrega sus datos
 * extrínsecos al flyweight como parámetros.
 */
public class ElementoColocado {

    private final ElementoMapa tipo;     // referencia compartida (intrínseco)
    private final int x;                 // extrínseco
    private final int y;                 // extrínseco
    private final int rotacionGrados;    // extrínseco

    public ElementoColocado(ElementoMapa tipo, int x, int y, int rotacionGrados) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.rotacionGrados = rotacionGrados;
    }

    public String dibujar() {
        return tipo.dibujar(x, y, rotacionGrados);
    }

    public ElementoMapa getTipo() {
        return tipo;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getRotacionGrados() {
        return rotacionGrados;
    }
}
