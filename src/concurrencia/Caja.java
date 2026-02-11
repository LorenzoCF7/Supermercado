package concurrencia;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import modelo.Cliente;
import estadisticas.Estadisticas;

/**
 * Representa una caja del supermercado que funciona como consumidor.
 * Atiende clientes de la cola compartida de forma concurrente.
 */
public class Caja implements Runnable {
    private final int numeroCaja;
    private final BlockingQueue<Cliente> colaClientes;
    private final Estadisticas estadisticas;
    private final int tiempoAtencionPorArticulo; // En milisegundos
    private volatile boolean activa;
    private int clientesAtendidos;

    
    public Caja(int numeroCaja, 
                BlockingQueue<Cliente> colaClientes, 
                Estadisticas estadisticas,
                int tiempoAtencionPorArticulo) {
        this.numeroCaja = numeroCaja;
        this.colaClientes = colaClientes;
        this.estadisticas = estadisticas;
        this.tiempoAtencionPorArticulo = tiempoAtencionPorArticulo;
        this.activa = true;
        this.clientesAtendidos = 0;
    }

    @Override
    public void run() {
        String nombreCaja = "Caja " + numeroCaja;
        System.out.printf("[%s] Abierta y lista para atender%n", nombreCaja);

        try {
            while (activa) {
                // Intentar tomar un cliente de la cola (con timeout para poder verificar si seguir activo)
                Cliente cliente = colaClientes.poll(500, TimeUnit.MILLISECONDS);

                if (cliente != null) {
                    atenderCliente(cliente, nombreCaja);
                }
            }

            // Atender clientes restantes en la cola antes de cerrar
            while (!colaClientes.isEmpty()) {
                Cliente cliente = colaClientes.poll();
                if (cliente != null) {
                    atenderCliente(cliente, nombreCaja);
                }
            }

        } catch (InterruptedException e) {
            System.out.printf("[%s] Interrumpida%n", nombreCaja);
            Thread.currentThread().interrupt();
        } finally {
            System.out.printf("[%s] CERRADA. Total atendidos: %d%n", nombreCaja, clientesAtendidos);
        }
    }

    /**
     * Atiende a un cliente: registra tiempos, simula la atención y actualiza estadísticas.
     * 
     * @param cliente Cliente a atender
     * @param nombreCaja Nombre de esta caja
     * @throws InterruptedException Si el hilo es interrumpido durante la atención
     */
    private void atenderCliente(Cliente cliente, String nombreCaja) throws InterruptedException {
        // Registrar inicio de atención
        cliente.setInstanteInicioAtencion(System.currentTimeMillis());
        
        System.out.printf("[%s] Atendiendo %s (%d artículos)%n", 
                        nombreCaja, cliente, cliente.getNumeroArticulos());

        // Simular tiempo de atención (depende del número de artículos)
        int tiempoAtencion = cliente.getNumeroArticulos() * tiempoAtencionPorArticulo;
        Thread.sleep(tiempoAtencion);

        // Registrar salida
        cliente.setInstanteSalida(System.currentTimeMillis());
        
        clientesAtendidos++;
        estadisticas.registrarClienteAtendido(cliente, nombreCaja);

        System.out.printf("[%s] %s atendido (espera: %.2fs, atención: %.2fs)%n", 
                        nombreCaja, cliente, 
                        cliente.getTiempoEspera(), 
                        cliente.getTiempoAtencion());
    }

    /**
     * Desactiva la caja para que finalice su ejecución.
     */
    public void cerrar() {
        activa = false;
    }

    /**
     * Verifica si la caja está activa.
     * 
     * @return true si está activa, false en caso contrario
     */
    public boolean estaActiva() {
        return activa;
    }

    public int getClientesAtendidos() {
        return clientesAtendidos;
    }

    public String getNombre() {
        return "Caja " + numeroCaja;
    }
}
