package editormapas.flyweight;

/**
 * Rol FLYWEIGHT (interfaz).
 *
 * Declara las operaciones que cualquier elemento del mapa puede realizar.
 * Los datos EXTRÍNSECOS (posición y rotación) NO se guardan en el objeto:
 * llegan como parámetros en cada operación.
 */
public interface ElementoMapa {

    /**
     * Dibuja el elemento en una posición concreta.
     *
     * @param x               posición horizontal (estado extrínseco)
     * @param y               posición vertical (estado extrínseco)
     * @param rotacionGrados  rotación en grados (estado extrínseco)
     * @return mensaje que describe el dibujado realizado
     */
    String dibujar(int x, int y, int rotacionGrados);

    /** Nombre del tipo de elemento (estado intrínseco). */
    String getNombre();

    /** Símbolo de un carácter usado para representar el tipo en la cuadrícula de consola. */
    char getSimbolo();
}
