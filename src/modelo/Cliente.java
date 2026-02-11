package modelo;

/**
 * Representa un cliente del supermercado con toda su información de tiempos y artículos.
 */
public class Cliente {
    private static int contadorId = 0;
    private final int id;
    private final int numeroArticulos;
    private final long instanteLlegada;
    private long instanteInicioAtencion;
    private long instanteSalida;

    public Cliente(int minArticulos, int maxArticulos) {
        this.id = ++contadorId;
        this.numeroArticulos = minArticulos + (int) (Math.random() * (maxArticulos - minArticulos + 1));
        this.instanteLlegada = System.currentTimeMillis();
        this.instanteInicioAtencion = 0;
        this.instanteSalida = 0;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getNumeroArticulos() {
        return numeroArticulos;
    }

    public long getInstanteLlegada() {
        return instanteLlegada;
    }

    public long getInstanteInicioAtencion() {
        return instanteInicioAtencion;
    }

    public long getInstanteSalida() {
        return instanteSalida;
    }

    // Setters
    public void setInstanteInicioAtencion(long instanteInicioAtencion) {
        this.instanteInicioAtencion = instanteInicioAtencion;
    }

    public void setInstanteSalida(long instanteSalida) {
        this.instanteSalida = instanteSalida;
    }

    /**
     * Calcula el tiempo de espera en cola en segundos.
     * 
     * @return Tiempo de espera en segundos
     */
    public double getTiempoEspera() {
        if (instanteInicioAtencion == 0) {
            return 0;
        }
        return (instanteInicioAtencion - instanteLlegada) / 1000.0;
    }

    /**
     * Calcula el tiempo de atención en segundos.
     * 
     * @return Tiempo de atención en segundos
     */
    public double getTiempoAtencion() {
        if (instanteSalida == 0 || instanteInicioAtencion == 0) {
            return 0;
        }
        return (instanteSalida - instanteInicioAtencion) / 1000.0;
    }

    @Override
    public String toString() {
        return String.format("Cliente #%d (%d artículos)", id, numeroArticulos);
    }
}
