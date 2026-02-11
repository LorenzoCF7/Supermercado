package estadisticas;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import modelo.Cliente;

/**
 * Clase thread-safe que recopila y gestiona todas las estadísticas de la simulación.
 */
public class Estadisticas {
    private final AtomicInteger clientesGenerados;
    private final AtomicInteger clientesAtendidos;
    private final AtomicInteger clientesAbandonados;
    private final AtomicLong tiempoTotalEspera;
    private final AtomicLong tiempoTotalAtencion;
    private final ConcurrentHashMap<String, AtomicInteger> clientesPorCaja;
    private final long inicioSimulacion;

    public Estadisticas() {
        this.clientesGenerados = new AtomicInteger(0);
        this.clientesAtendidos = new AtomicInteger(0);
        this.clientesAbandonados = new AtomicInteger(0);
        this.tiempoTotalEspera = new AtomicLong(0);
        this.tiempoTotalAtencion = new AtomicLong(0);
        this.clientesPorCaja = new ConcurrentHashMap<>();
        this.inicioSimulacion = System.currentTimeMillis();
    }

    /**
     * Registra un cliente generado.
     */
    public void registrarClienteGenerado() {
        clientesGenerados.incrementAndGet();
    }

    /**
     * Registra un cliente que abandona por cola llena.
     */
    public void registrarClienteAbandonado() {
        clientesAbandonados.incrementAndGet();
    }

    /**
     * Registra un cliente atendido con sus tiempos y la caja que lo atendió.
     * 
     * @param cliente Cliente atendido
     * @param nombreCaja Nombre de la caja que atendió
     */
    public void registrarClienteAtendido(Cliente cliente, String nombreCaja) {
        clientesAtendidos.incrementAndGet();
        
        // Registrar tiempos (convertir a milisegundos)
        long tiempoEsperaMilis = (long) (cliente.getTiempoEspera() * 1000);
        long tiempoAtencionMilis = (long) (cliente.getTiempoAtencion() * 1000);
        
        tiempoTotalEspera.addAndGet(tiempoEsperaMilis);
        tiempoTotalAtencion.addAndGet(tiempoAtencionMilis);
        
        // Registrar cliente por caja
        clientesPorCaja.computeIfAbsent(nombreCaja, k -> new AtomicInteger(0)).incrementAndGet();
    }

    /**
     * Calcula el tiempo medio de espera en segundos.
     * 
     * @return Tiempo medio de espera
     */
    public double getTiempoMedioEspera() {
        int atendidos = clientesAtendidos.get();
        if (atendidos == 0) {
            return 0.0;
        }
        return tiempoTotalEspera.get() / 1000.0 / atendidos;
    }

    /**
     * Calcula el tiempo medio de atención en segundos.
     * 
     * @return Tiempo medio de atención
     */
    public double getTiempoMedioAtencion() {
        int atendidos = clientesAtendidos.get();
        if (atendidos == 0) {
            return 0.0;
        }
        return tiempoTotalAtencion.get() / 1000.0 / atendidos;
    }

    /**
     * Calcula el tiempo total de simulación en segundos.
     * 
     * @return Tiempo total de simulación
     */
    public double getTiempoTotalSimulacion() {
        return (System.currentTimeMillis() - inicioSimulacion) / 1000.0;
    }

    /**
     * Muestra el informe final de la simulación.
     */
    public void mostrarInformeFinal() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║        INFORME FINAL                   ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();
        System.out.printf("Clientes generados:       %d%n", clientesGenerados.get());
        System.out.printf("Clientes atendidos:       %d%n", clientesAtendidos.get());
        System.out.printf("Clientes abandonados:     %d%n", clientesAbandonados.get());
        System.out.printf("Tiempo medio de espera:   %.2f s%n", getTiempoMedioEspera());
        System.out.printf("Tiempo medio de atención: %.2f s%n", getTiempoMedioAtencion());
        System.out.printf("Tiempo total simulación:  %.2f s%n", getTiempoTotalSimulacion());
        System.out.println();
        System.out.println("Clientes atendidos por caja:");
        
        clientesPorCaja.entrySet().stream()
                .sorted((e1, e2) -> e1.getKey().compareTo(e2.getKey()))
                .forEach(entry -> {
                    System.out.printf("  %s -> %d clientes%n", entry.getKey(), entry.getValue().get());
                });
        
        System.out.println();
        System.out.println("════════════════════════════════════════");
    }

    // Getters para testing o uso adicional
    public int getClientesGenerados() {
        return clientesGenerados.get();
    }

    public int getClientesAtendidos() {
        return clientesAtendidos.get();
    }

    public int getClientesAbandonados() {
        return clientesAbandonados.get();
    }
}
