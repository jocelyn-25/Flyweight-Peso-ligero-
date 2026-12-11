package editormapas.flyweight;

/**
 * Clave que identifica de forma única un estado INTRÍNSECO.
 *
 * Dos solicitudes con el mismo nombre, textura y color producen la misma clave
 * (los "record" generan equals/hashCode por valor), por lo que la fábrica
 * devuelve la misma instancia compartida.
 */
public record ClaveTipo(String nombre, String textura, String color) {

    public ClaveTipo {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del tipo no puede estar vacío.");
        }
        if (textura == null || textura.isBlank()) {
            throw new IllegalArgumentException("La textura no puede estar vacía.");
        }
        if (color == null || !color.matches("#[0-9A-Fa-f]{6}")) {
            throw new IllegalArgumentException("El color debe tener formato #RRGGBB: " + color);
        }
    }

    @Override
    public String toString() {
        return nombre + "|" + textura + "|" + color;
    }
}
