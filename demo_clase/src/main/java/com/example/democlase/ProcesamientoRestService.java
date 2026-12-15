package com.example.democlase;
/*
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ProcesamientoRestService {
    private final ProductoRepository productos;
    private final RespuestaProcesoRepository respuestas;
    private final ServicioRespuestas servicio;
    private final OpenAIService openai;
    private final AtomicBoolean procesando =
            new AtomicBoolean(false);

    @Value("${app.procesamiento.hilos:2}")
    private int numHilos;
    @Value("${app.procesamiento.max-productos:3}")
    private int maxProductos;
    @Value("${app.openai.intervalo-ms:1500}")
    private long intervaloMs;
    @Value("${app.openai.max-intentos:3}")
    private int maxIntentos;
    @Value("${app.openai.espera-inicial-ms:1000}")
    private long esperaInicialMs;
    public ProcesamientoRestService( ProductoRepository productos, RespuestaProcesoRepository respuestas,
            ServicioRespuestas servicio, OpenAIService openai) {
        this.productos = productos;
        this.respuestas = respuestas;
        this.servicio = servicio;
        this.openai = openai;
    }

    public boolean iniciarProcesamiento() {
        if (!procesando.compareAndSet(false, true))
            return false;
        try {
            Thread hilo = new Thread(this::ejecutarLote, "coordinador-rest");
            hilo.start();
            return true;
        } catch (RuntimeException ex) {
            procesando.set(false);
            throw ex;
        }
    }

    public boolean estaProcesando() {
        return procesando.get();
    }

    private void ejecutarLote() {
        ExecutorService pool = null;
        try {
            if (numHilos < 1 || numHilos > 2 || maxProductos < 1 || maxProductos > 3
                || intervaloMs < 0 || maxIntentos < 1 || maxIntentos > 4 || esperaInicialMs < 1)
                throw new IllegalArgumentException("Configuracion de prueba no valida");

            List<Long> ids = new ArrayList<Long>();
            List<Producto> listaProductos = productos.findAll();
            for (Producto producto : listaProductos) {
                Long id = producto.getId();
                if (!respuestas.existsByProductoId(id)) {
                    ids.add(id);
                    if (ids.size() >= maxProductos) {
                        break;
                    }
                }
            }
            if (ids.isEmpty()) {
                System.out.println("Sin pendientes");
                return;
            }
            RepartidorProductos repartidor = new RepartidorProductos(ids);
            RateLimiterPrueba limite =  new RateLimiterPrueba(intervaloMs);
            pool = Executors.newFixedThreadPool(numHilos);
            List<Future<Integer>> futuros =  new ArrayList<>();
            for (int i = 0; i < numHilos; i++) {
                futuros.add(pool.submit( new TrabajadorProductos(repartidor, productos,
                		servicio,openai, limite, maxIntentos,esperaInicialMs)));
            }
            int total = 0;
            for (Future<Integer> f : futuros)
                total += f.get();
            System.out.println("Respuestas insertadas: " + total);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.err.println("Lote interrumpido");
        } catch (Exception ex) {
            System.err.println(
                "Error en el lote: " + ex.getMessage());
        } finally {
            if (pool != null) {
                pool.shutdown();
                try {
                    if (!pool.awaitTermination(2, TimeUnit.MINUTES))
                        pool.shutdownNow();
                } catch (InterruptedException ex) {
                    pool.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
            procesando.set(false);
        }
    }
}

*/


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ProcesamientoRestService {
    private final ProductoRepository productos;
    private final RespuestaProcesoRepository respuestas;
    private final ServicioRespuestas servicio;
    private final OpenAIService openai;

    // NUEVO: servicio que gestiona los estados de los productos
    private final EstadoProductoService estados;
    private final AtomicBoolean procesando =  new AtomicBoolean(false);
    @Value("${app.procesamiento.hilos:2}")
    private int numHilos;
    @Value("${app.procesamiento.max-productos:11}")
    private int maxProductos;
    @Value("${app.openai.intervalo-ms:1500}")
    private long intervaloMs;
    @Value("${app.openai.max-intentos:3}")
    private int maxIntentos;
    @Value("${app.openai.espera-inicial-ms:1000}")
    private long esperaInicialMs;
    public ProcesamientoRestService(ProductoRepository productos,RespuestaProcesoRepository respuestas, 
    		ServicioRespuestas servicio, OpenAIService openai,EstadoProductoService estados) {

        this.productos = productos;
        this.respuestas = respuestas;
        this.servicio = servicio;
        this.openai = openai;
        this.estados = estados;
    }
    public boolean iniciarProcesamiento() {
        if (!procesando.compareAndSet(false, true))
            return false;
        try {
            Thread hilo = new Thread(this::ejecutarLote, "coordinador-rest");
            hilo.start();
            return true;
        } catch (RuntimeException ex) {
            procesando.set(false);
            throw ex;
        }
    }

    public boolean estaProcesando() {
        return procesando.get();
    }

    private void ejecutarLote() {
       	System.out.println("INICIO DEL LOTE");
    	    System.out.println("Procesando: " + procesando.get());
        ExecutorService pool = null;
        try {
            if (numHilos < 1 || numHilos > 2 || maxProductos < 1 || maxProductos > 11
                    || intervaloMs < 0 || maxIntentos < 1 || maxIntentos > 4 || esperaInicialMs < 1) {
                throw new IllegalArgumentException("Configuracion de prueba no valida");
            }
            // MODIFICADO: seleccionar productos PENDIENTES
            List<Long> ids = new ArrayList<>();
            List<Producto> pendientes = productos.findByEstadoOrderByIdAsc("PENDIENTE");
           
            for (Producto p : pendientes) {
                Long id = p.getId();
                if (!respuestas.existsByProductoId(id)) {
                    ids.add(id);
                }
                if (ids.size() >= maxProductos) {
                    break;
                }
            }
            System.out.println("Productos pendientes: " + ids.size());
            if (ids.isEmpty()) {
                System.out.println("Sin pendientes");
                return;
            }
            // Se mantiene un único repartidor compartido
            RepartidorProductos repartidor =   new RepartidorProductos(ids);
            // Se mantiene un único limitador compartido
            RateLimiterPrueba limite = new RateLimiterPrueba(intervaloMs);
            pool = Executors.newFixedThreadPool(numHilos);
            List<Future<Integer>> futuros =  new ArrayList<>();
            // MODIFICADO: añadir estados al constructor
            for (int i = 0; i < numHilos; i++) {
                futuros.add(pool.submit(new TrabajadorProductos(
                		repartidor,productos,estados,servicio,openai,
                        limite,maxIntentos,esperaInicialMs)));
            }
            int total = 0;
            for (Future<Integer> f : futuros) {
                total += f.get();
            }
            System.out.println("Respuestas insertadas: " + total);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.err.println("Lote interrumpido");
        } catch (Exception ex) {
            System.err.println("Error en el lote: " + ex.getMessage());
        } finally {
            if (pool != null) {
                pool.shutdown();
                try {
                    if (!pool.awaitTermination(2, TimeUnit.MINUTES)) {
                        pool.shutdownNow();
                    }
                } catch (InterruptedException ex) {
                    pool.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
            
            procesando.set(false);
            System.out.println("FIN DEL LOTE");
        }
    }
}

