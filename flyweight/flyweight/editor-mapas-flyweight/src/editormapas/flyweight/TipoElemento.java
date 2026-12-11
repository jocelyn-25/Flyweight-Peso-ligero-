package editormapas.flyweight;

import java.util.Arrays;

/**
 * Rol CONCRETE FLYWEIGHT.
 *
 * Conserva ÚNICAMENTE el estado intrínseco compartido: nombre, textura, color y
 * los píxeles de la textura (el dato "pesado" que conviene no duplicar).
 * Es inmutable: todos los campos son finales y no existen setters, de modo que
 * compartir la instancia entre miles de elementos es seguro.
 *
 * El constructor es de paquete: solo la fábrica puede crear instancias.
 */
public final class TipoElemento implements ElementoMapa {

    private static final int LADO_TEXTURA = 64;
    private static final int BYTES_POR_PIXEL = 4;

    private final ClaveTipo clave;          // estado intrínseco
    private final int[] pixelesTextura;     // estado intrínseco (dato pesado)

    TipoElemento(ClaveTipo clave) {
        this.clave = clave;
        this.pixelesTextura = cargarTextura(clave);
    }

    /** Simula la carga costosa de una textura de 64x64 píxeles. */
    private static int[] cargarTextura(ClaveTipo clave) {
        int[] pixeles = new int[LADO_TEXTURA * LADO_TEXTURA];
        int colorBase = Integer.parseInt(clave.color().substring(1), 16);
        Arrays.fill(pixeles, colorBase);
        return pixeles;
    }

    @Override
    public String dibujar(int x, int y, int rotacionGrados) {
        // x, y y rotacionGrados son estado EXTRÍNSECO: se usan, pero no se almacenan.
        return String.format("Dibujando %-5s [textura=%s, color=%s] en (%2d, %2d) con rotación %3d°",
                clave.nombre(), clave.textura(), clave.color(), x, y, rotacionGrados);
    }

    @Override
    public String getNombre() {
        return clave.nombre();
    }

    @Override
    public char getSimbolo() {
        return Character.toUpperCase(clave.nombre().charAt(0));
    }

    public ClaveTipo getClave() {
        return clave;
    }

    /** Tamaño aproximado (solo la textura) que ocuparía una copia de este tipo. */
    public int getTamanoAproximadoBytes() {
        return pixelesTextura.length * BYTES_POR_PIXEL;
    }
}
