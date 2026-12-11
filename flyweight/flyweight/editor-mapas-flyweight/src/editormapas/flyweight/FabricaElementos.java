package editormapas.flyweight;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Rol FLYWEIGHT FACTORY.
 *
 * Mantiene una caché (Map) de instancias compartidas indexadas por la clave
 * intrínseca. Si la clave ya existe devuelve la MISMA instancia; si no,
 * la crea, la guarda y la devuelve.
 */
public class FabricaElementos {

    private final Map<ClaveTipo, TipoElemento> cache = new HashMap<>();
    private final boolean mostrarMensajes;
    private int totalSolicitudes = 0;

    public FabricaElementos(boolean mostrarMensajes) {
        this.mostrarMensajes = mostrarMensajes;
    }

    /**
     * Devuelve el flyweight asociado a la clave intrínseca indicada.
     * Es synchronized para que dos hilos no creen instancias duplicadas.
     */
    public synchronized ElementoMapa obtenerElemento(String nombre, String textura, String color) {
        ClaveTipo clave = new ClaveTipo(nombre, textura, color);
        totalSolicitudes++;

        TipoElemento tipo = cache.get(clave);
        if (tipo == null) {
            tipo = new TipoElemento(clave);
            cache.put(clave, tipo);
            if (mostrarMensajes) {
                System.out.println("  [Fábrica] Instancia NUEVA creada para la clave: " + clave);
            }
        }
        return tipo;
    }

    /** Cantidad de instancias distintas que viven en la caché. */
    public synchronized int getCantidadInstancias() {
        return cache.size();
    }

    public synchronized int getTotalSolicitudes() {
        return totalSolicitudes;
    }

    /** Solicitudes atendidas con una instancia ya existente. */
    public synchronized int getReutilizaciones() {
        return totalSolicitudes - cache.size();
    }

    public synchronized Set<ClaveTipo> getClaves() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(cache.keySet()));
    }

    /** Tamaño aproximado de todas las texturas compartidas actualmente en la caché. */
    public synchronized long getBytesCompartidos() {
        long total = 0;
        for (TipoElemento tipo : cache.values()) {
            total += tipo.getTamanoAproximadoBytes();
        }
        return total;
    }

    /** Tamaño aproximado de una textura (todas pesan lo mismo en esta simulación). */
    public synchronized int getBytesPorTipo() {
        return cache.values().stream().findFirst().map(TipoElemento::getTamanoAproximadoBytes).orElse(0);
    }
}
