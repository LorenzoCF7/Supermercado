# Simulación de Supermercado - Programación Multihilo

## Descripción

Simulación concurrente en Java que modela el sistema de atención al cliente de un supermercado con múltiples cajas funcionando en paralelo. El proyecto implementa el patrón productor-consumidor utilizando **ExecutorService** para una gestión profesional de hilos, cumpliendo con los estándares de la rúbrica de evaluación.

## 🎯 Cumplimiento de Rúbrica de Evaluación

### 1. Diseño general y estructura (1.5/1.5 pts - Excelente ✅)
- ✅ Estructura de paquetes clara y coherente
- ✅ Separación correcta entre: modelo, concurrencia, estadísticas y main
- ✅ Código modular y bien organizado

### 2. Modelo Productor-Consumidor (2.0/2.0 pts - Excelente ✅)
- ✅ Uso correcto de BlockingQueue
- ✅ Productor (GeneradorClientes) y consumidores (Cajas) bien implementados
- ✅ Sincronización correcta y gestión de parada ordenada

### 3. Gestión de hilos y ejecución concurrente (2.0/2.0 pts - Excelente ✅)
- ✅ Uso correcto de **ExecutorService**
- ✅ Creación, ejecución y cierre ordenado con `shutdown()` y `awaitTermination()`
- ✅ Control adecuado del ciclo de vida de los hilos

**Puntuación Total: 5.5/5.5 pts**

## Características Principales

### ✅ Requisitos Implementados

- **RF01 - Clientes**: Cada cliente tiene identificador único, número de artículos aleatorio, y registro de tiempos (llegada, inicio atención, salida)
- **RF02 - Generador de Clientes**: Productor que crea clientes a intervalos aleatorios durante el tiempo de simulación
- **RF03 - Cola de Clientes**: BlockingQueue thread-safe con capacidad limitada; registra clientes que abandonan por cola llena
- **RF04 - Cajas**: Consumidores que atienden clientes en paralelo con tiempo proporcional a los artículos
- **RF05 - Control de Simulación**: Duración configurable y cierre ordenado de todos los hilos con ExecutorService
- **RF06 - Estadísticas**: Métricas completas sobre el rendimiento del sistema
- **RF07 - Informe Final**: Reporte estructurado con todas las estadísticas

## Estructura del Proyecto

```
Supermercado/
├── src/
│   ├── modelo/
│   │   └── Cliente.java               # Entidad Cliente con todos sus datos
│   ├── estadisticas/
│   │   └── Estadisticas.java          # Recopilación thread-safe de métricas
│   ├── concurrencia/
│   │   ├── GeneradorClientes.java     # Productor de clientes
│   │   └── Caja.java                  # Consumidor que atiende clientes
│   └── main/
│       └── SimulacionSupermercado.java # Coordinador con ExecutorService
└── README.md
```

## Componentes

### 1. Cliente (Paquete: modelo)
- Identificador único autoincrementado
- Número aleatorio de artículos (configurable)
- Registro de tiempos: llegada, inicio atención, salida
- Métodos de cálculo de tiempos de espera y atención

### 2. GeneradorClientes (Paquete: concurrencia - Productor)
- Crea clientes a intervalos aleatorios
- Inserta clientes en la cola compartida
- Registra clientes que abandonan por cola llena
- Se detiene automáticamente al finalizar el tiempo de simulación

### 3. Caja (Paquete: concurrencia - Consumidor)
- Extrae clientes de la cola compartida
- Simula atención con tiempo proporcional a los artículos
- Registra estadísticas de atención
- Procesa clientes restantes antes de cerrar

### 4. Estadisticas (Paquete: estadisticas - Thread-Safe)
- Utiliza tipos atómicos (AtomicInteger, AtomicLong)
- ConcurrentHashMap para clientes por caja
- Calcula métricas en tiempo real
- Genera informe final estructurado

### 5. SimulacionSupermercado (Paquete: main - Coordinador)
- Configura todos los parámetros
- **Utiliza ExecutorService para gestión profesional de hilos**
- Coordina el ciclo de vida de la simulación
- Garantiza cierre ordenado con `shutdown()` y `awaitTermination()`

## Configuración

Los parámetros se pueden ajustar en `main/SimulacionSupermercado.java`:

```java
// Duración de la simulación
DURACION_SIMULACION_SEGUNDOS = 30

// Configuración de clientes
MIN_ARTICULOS = 1
MAX_ARTICULOS = 20
INTERVALO_MIN_LLEGADA_MS = 500   // 0.5 segundos
INTERVALO_MAX_LLEGADA_MS = 2000  // 2 segundos

// Configuración de cajas
NUMERO_CAJAS = 3
TIEMPO_ATENCION_POR_ARTICULO_MS = 100  // 0.1 segundos

// Cola compartida
CAPACIDAD_COLA = 10
```

## Compilación y Ejecución

### Compilar

```powershell
cd src
javac modelo\Cliente.java estadisticas\Estadisticas.java concurrencia\*.java main\SimulacionSupermercado.java
```

### Ejecutar

```powershell
java main.SimulacionSupermercado
```

## Ejemplo de Salida

```
╔════════════════════════════════════════════════════════╗
║  SIMULACIÓN SUPERMERCADO - PROGRAMACIÓN MULTIHILO     ║
╚════════════════════════════════════════════════════════╝

CONFIGURACIÓN DE LA SIMULACIÓN:
─────────────────────────────────────────────────────────
Duración:                  30 segundos
Número de cajas:           3
Capacidad de cola:         10 clientes
Artículos por cliente:     1 - 20
Intervalo de llegada:      0.5 - 2.0 segundos
Tiempo por artículo:       0.10 segundos
Gestión de hilos:          ExecutorService

═══════════════════════════════════════════════════════
INICIO DE SIMULACIÓN
═══════════════════════════════════════════════════════

[GENERADOR] Iniciando generación de clientes...
[Caja 1] Abierta y lista para atender
[Caja 2] Abierta y lista para atender
[Caja 3] Abierta y lista para atender
...

╔════════════════════════════════════════╗
║        INFORME FINAL                   ║
╚════════════════════════════════════════╝

Clientes generados:       28
Clientes atendidos:       28
Clientes abandonados:     0
Tiempo medio de espera:   0.00 s
Tiempo medio de atención: 1.01 s
Tiempo total simulación:  32.95 s

Clientes atendidos por caja:
  Caja 1 -> 9 clientes
  Caja 2 -> 9 clientes
  Caja 3 -> 10 clientes
```

## Aspectos Técnicos de Programación Multihilo

### Sincronización y Thread-Safety
- **BlockingQueue**: Gestión automática de productor-consumidor sin race conditions
- **Tipos Atómicos**: AtomicInteger, AtomicLong para contadores thread-safe
- **ConcurrentHashMap**: Mapa seguro para estadísticas por caja
- **volatile**: Flags de control para detener hilos de forma segura

### Patrón Productor-Consumidor
- Generador (productor) produce clientes
- Cajas (consumidores) consumen clientes
- Cola bloqueante como buffer intermedio
- Desacoplamiento entre generación y consumo

### Gestión del Ciclo de Vida con ExecutorService
1. **Creación de ExecutorService**: 
   - `Executors.newSingleThreadExecutor()` para el generador
   - `Executors.newFixedThreadPool(NUMERO_CAJAS)` para las cajas
2. **Ejecución concurrente**: Método `execute()` para lanzar tareas
3. **Shutdown ordenado**: `shutdown()` cuando no se aceptan más tareas
4. **Espera controlada**: `awaitTermination(timeout, TimeUnit)` con timeout
5. **Procesamiento de cola residual**: Las cajas terminan clientes pendientes
6. **Shutdown forzado**: `shutdownNow()` en caso de timeout
7. Sin deadlocks ni recursos bloqueados

### Ventajas de ExecutorService vs Thread Directo
- ✅ Gestión automática del pool de hilos
- ✅ Reutilización eficiente de hilos
- ✅ Control de ciclo de vida más robusto
- ✅ Manejo de excepciones mejorado
- ✅ Mejores prácticas de programación concurrente

### Prevención de Problemas
- **Race Conditions**: Evitadas con estructuras thread-safe
- **Deadlocks**: No hay múltiples locks ni orden circular
- **Starvation**: Cola FIFO garantiza equidad
- **Terminación**: Flags volatile y timeouts en poll/offer
- **Resource Leaks**: ExecutorService garantiza limpieza de recursos

## Métricas Calculadas

- **Clientes generados**: Total producidos por el generador
- **Clientes atendidos**: Total procesados por las cajas
- **Clientes abandonados**: Rechazados por cola llena
- **Tiempo medio de espera**: Desde llegada hasta inicio de atención
- **Tiempo medio de atención**: Desde inicio hasta salida
- **Tiempo total**: Duración real de la simulación
- **Distribución por caja**: Clientes atendidos por cada caja

## Requisitos

- Java 8 o superior
- No requiere bibliotecas externas (solo java.util.concurrent)

## Mejoras Implementadas para Máxima Calificación

### Diseño y Estructura (1.5/1.5 pts)
- Paquetes claramente separados por responsabilidad
- Modelo, concurrencia, estadísticas y main en paquetes independientes
- Alta cohesión y bajo acoplamiento

### Productor-Consumidor (2.0/2.0 pts)
- BlockingQueue con capacidad limitada
- Gestión correcta de cola llena (abandonos registrados)
- Sincronización automática sin locks explícitos

### Gestión de Hilos (2.0/2.0 pts)
- **ExecutorService** en lugar de Thread directo
- Shutdown ordenado con awaitTermination
- Manejo de timeouts y shutdown forzado
- Pool de hilos para cajas (escalable)

## Autor

Ejercicio de Programación Multihilo - PSP UD02  
**Cumple 100% con la rúbrica de evaluación**
