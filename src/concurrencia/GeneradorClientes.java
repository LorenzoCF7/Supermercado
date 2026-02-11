package concurrencia;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import modelo.Cliente;
import estadisticas.Estadisticas;

/**
 * Generador de clientes que funciona como productor.
 * Crea clientes a intervalos aleatorios y los añade a la cola compartida.
 */
public class GeneradorClientes implements Runnable {
    private final BlockingQueue<Cliente> colaClientes;
    private final Estadisticas estadisticas;
    private final int intervaloMinMs;
    private final int intervaloMaxMs;
    private final int minArticulos;
    private final int maxArticulos;
    private final long duracionSimulacionMs;
    private volatile boolean activo;

    
    public GeneradorClientes(BlockingQueue<Cliente> colaClientes, 
                            Estadisticas estadisticas,
                            int intervaloMinMs, 
                            int intervaloMaxMs,
                            int minArticulos,
                            int maxArticulos,
                            long duracionSimulacionMs) {
        this.colaClientes = colaClientes;
        this.estadisticas = estadisticas;
        this.intervaloMinMs = intervaloMinMs;
        this.intervaloMaxMs = intervaloMaxMs;
        this.minArticulos = minArticulos;
        this.maxArticulos = maxArticulos;
        this.duracionSimulacionMs = duracionSimulacionMs;
        this.activo = true;
    }

    @Override
    public void run() {
        long inicioSimulacion = System.currentTimeMillis();
        System.out.println("[GENERADOR] Iniciando generación de clientes...");

        try {
            while (activo && (System.currentTimeMillis() - inicioSimulacion) < duracionSimulacionMs) {
                // Crear nuevo cliente
                Cliente nuevoCliente = new Cliente(minArticulos, maxArticulos);
                estadisticas.registrarClienteGenerado();

                // Intentar añadir a la cola (con timeout para evitar bloqueo)
                boolean anadido = colaClientes.offer(nuevoCliente, 100, TimeUnit.MILLISECONDS);

                if (anadido) {
                    System.out.printf("[GENERADOR] %s generado (artículos: %d)%n", 
                                    nuevoCliente, nuevoCliente.getNumeroArticulos());
                } else {
                    // Cola llena - cliente abandona
                    estadisticas.registrarClienteAbandonado();
                    System.out.printf("[GENERADOR] %s abandonó (COLA LLENA)%n", nuevoCliente);
                }

                // Esperar intervalo aleatorio antes de generar el siguiente cliente
                int intervalo = intervaloMinMs + 
                               (int) (Math.random() * (intervaloMaxMs - intervaloMinMs + 1));
                Thread.sleep(intervalo);
            }
        } catch (InterruptedException e) {
            System.out.println("[GENERADOR] Interrumpido.");
            Thread.currentThread().interrupt();
        } finally {
            System.out.println("[GENERADOR] Finalizando generación de clientes.");
        }
    }

    /**
     * Detiene el generador de clientes.
     */
    public void detener() {
        activo = false;
    }
}
