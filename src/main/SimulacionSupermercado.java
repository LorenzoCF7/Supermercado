package main;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import modelo.Cliente;
import estadisticas.Estadisticas;
import concurrencia.GeneradorClientes;
import concurrencia.Caja;

/**
 * Clase principal que coordina la simulación del supermercado.
 * Configura y ejecuta todos los componentes de forma concurrente usando ExecutorService.
 */
public class SimulacionSupermercado {
    
    // ===== PARÁMETROS DE CONFIGURACIÓN =====
    
    // Configuración de la simulación
    private static final int DURACION_SIMULACION_SEGUNDOS = 30;
    
    // Configuración de clientes
    private static final int MIN_ARTICULOS = 1;
    private static final int MAX_ARTICULOS = 20;
    private static final int INTERVALO_MIN_LLEGADA_MS = 500;   // 0.5 segundos
    private static final int INTERVALO_MAX_LLEGADA_MS = 2000;  // 2 segundos
    
    // Configuración de cajas
    private static final int NUMERO_CAJAS = 3;
    private static final int TIEMPO_ATENCION_POR_ARTICULO_MS = 100; // 0.1 segundos por artículo
    
    // Configuración de la cola
    private static final int CAPACIDAD_COLA = 10;

    // ===== MÉTODO PRINCIPAL =====
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║  SIMULACIÓN SUPERMERCADO - PROGRAMACIÓN MULTIHILO     ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println();
        mostrarConfiguracion();
        System.out.println();

        // Crear componentes compartidos
        BlockingQueue<Cliente> colaClientes = new ArrayBlockingQueue<>(CAPACIDAD_COLA);
        Estadisticas estadisticas = new Estadisticas();

        // Crear ExecutorService para gestionar los hilos
        ExecutorService executorGenerador = Executors.newSingleThreadExecutor();
        ExecutorService executorCajas = Executors.newFixedThreadPool(NUMERO_CAJAS);

        // Crear generador de clientes
        GeneradorClientes generador = new GeneradorClientes(
            colaClientes,
            estadisticas,
            INTERVALO_MIN_LLEGADA_MS,
            INTERVALO_MAX_LLEGADA_MS,
            MIN_ARTICULOS,
            MAX_ARTICULOS,
            DURACION_SIMULACION_SEGUNDOS * 1000L
        );

        // Crear cajas
        List<Caja> cajas = new ArrayList<>();
        for (int i = 1; i <= NUMERO_CAJAS; i++) {
            Caja caja = new Caja(i, colaClientes, estadisticas, TIEMPO_ATENCION_POR_ARTICULO_MS);
            cajas.add(caja);
        }

        // Iniciar simulación
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("INICIO DE SIMULACIÓN");
        System.out.println("═══════════════════════════════════════════════════════\n");

        try {
            // Ejecutar generador de clientes
            executorGenerador.execute(generador);
            
            // Ejecutar cajas de forma concurrente
            for (Caja caja : cajas) {
                executorCajas.execute(caja);
            }

            // Iniciar shutdown del generador (no acepta más tareas)
            executorGenerador.shutdown();

            // Esperar a que el generador termine (tiempo máximo de simulación + 5 segundos de margen)
            if (executorGenerador.awaitTermination(DURACION_SIMULACION_SEGUNDOS + 5, TimeUnit.SECONDS)) {
                System.out.println("\n[SISTEMA] Generador finalizado. Esperando que las cajas terminen...");
            } else {
                System.out.println("\n[SISTEMA] Timeout esperando al generador.");
                executorGenerador.shutdownNow();
            }

            // Dar tiempo para que las cajas procesen los clientes restantes
            Thread.sleep(2000);

            // Cerrar todas las cajas
            for (Caja caja : cajas) {
                caja.cerrar();
            }

            // Iniciar shutdown del executor de cajas
            executorCajas.shutdown();

            // Esperar a que todas las cajas terminen
            if (executorCajas.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("[SISTEMA] Todas las cajas cerradas.");
            } else {
                System.out.println("[SISTEMA] Timeout esperando a las cajas. Forzando cierre...");
                executorCajas.shutdownNow();
            }

        } catch (InterruptedException e) {
            System.err.println("Error: La simulación fue interrumpida.");
            executorGenerador.shutdownNow();
            executorCajas.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // Mostrar informe final
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("FIN DE SIMULACIÓN");
        System.out.println("═══════════════════════════════════════════════════════");
        estadisticas.mostrarInformeFinal();
    }

    /**
     * Muestra la configuración de la simulación.
     */
    private static void mostrarConfiguracion() {
        System.out.println("CONFIGURACIÓN DE LA SIMULACIÓN:");
        System.out.println("─────────────────────────────────────────────────────");
        System.out.printf("Duración:                  %d segundos%n", DURACION_SIMULACION_SEGUNDOS);
        System.out.printf("Número de cajas:           %d%n", NUMERO_CAJAS);
        System.out.printf("Capacidad de cola:         %d clientes%n", CAPACIDAD_COLA);
        System.out.printf("Artículos por cliente:     %d - %d%n", MIN_ARTICULOS, MAX_ARTICULOS);
        System.out.printf("Intervalo de llegada:      %.1f - %.1f segundos%n", 
                         INTERVALO_MIN_LLEGADA_MS / 1000.0, 
                         INTERVALO_MAX_LLEGADA_MS / 1000.0);
        System.out.printf("Tiempo por artículo:       %.2f segundos%n", 
                         TIEMPO_ATENCION_POR_ARTICULO_MS / 1000.0);
        System.out.printf("Gestión de hilos:          ExecutorService%n");
    }
}
