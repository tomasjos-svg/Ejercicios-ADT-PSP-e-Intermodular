package com.example.democlase;
/*
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CoordinadorProductos  implements CommandLineRunner {
  @Autowired
  private ProductoRepository productos;
  @Autowired
  private RespuestaProcesoRepository respuestas;
  @Autowired
  private ServicioRespuestas servicio;
  @Autowired
  private  OpenAIService openai;
  @Autowired
  private EstadoProductoService estados;
  @Value("${app.procesamiento.ejecutar:false}")
  private boolean ejecutar;
  @Value("${app.procesamiento.hilos:2}")
  private int numHilos;
  @Value("${app.openai.intervalo-ms:1500}")
  private long intervaloMs;

  @Value("${app.openai.max-intentos:3}")
  private int maxIntentos;

  @Value("${app.openai.espera-inicial-ms:1000}")
  private long esperaInicialMs;

  public CoordinadorProductos() { }
  @Override
  public void run(String... args) throws Exception {
      if (!ejecutar)   
    	     return;
      if (numHilos < 1 || numHilos > 2)
          throw new IllegalArgumentException( "Esta prueba real usa 1 o 2 hilos");
      if (intervaloMs < 0 || esperaInicialMs < 1 || maxIntentos < 1 || maxIntentos > 4)
          throw new IllegalArgumentException("Parametros de OpenAI no validos");
      List<Long> ids = new ArrayList<>();
      List<Producto> listaProductos = productos.findAll();
      for (Producto p : listaProductos) {
          Long id = p.getId();
          if (!respuestas.existsByProductoId(id)) {
              ids.add(id);
          }
          if (ids.size() >= 3) {
              break;
          }
      }
      RepartidorProductos repartidor = new RepartidorProductos(ids);
      RateLimiterPrueba limite = new RateLimiterPrueba(intervaloMs);
      ExecutorService pool = Executors.newFixedThreadPool(numHilos);
      List<Future<Integer>> futuros = new ArrayList<>();
      int total = 0;
      int fallosTrabajador = 0;
      try {
          for (int i = 0; i < numHilos; i++) {
              TrabajadorProductos trabajador = new TrabajadorProductos(repartidor,productos,estados, servicio,
                      openai,limite, maxIntentos, esperaInicialMs );
              futuros.add(pool.submit(trabajador));
          }
          for (Future<Integer> f : futuros) {
              try {
                  total += f.get();
              } catch (ExecutionException e) {
                  fallosTrabajador++;
                  System.err.println(e.getCause());
              }
          }
          System.out.println("Respuestas insertadas: " + total);
          System.out.println("Trabajadores fallidos: " + fallosTrabajador);
      } finally {
          pool.shutdown();
          if (!pool.awaitTermination(2, TimeUnit.MINUTES)) {
              pool.shutdownNow();
          }
      }
  }
}

*/
 
//package com.example.democlase;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
@Component
public class CoordinadorProductos implements CommandLineRunner {
    @Autowired
    private ProductoRepository productos;
    @Autowired
    private RespuestaProcesoRepository respuestas;
    @Autowired
    private ServicioRespuestas servicio;
    @Autowired
    private OpenAIService openai;
    @Value("${app.procesamiento.ejecutar:false}")
    private boolean ejecutar;
    @Value("${app.procesamiento.hilos:2}")
    private int numHilos;
    public CoordinadorProductos() {   }
    @Override
    public void run(String... args) throws Exception {
        if (!ejecutar)
            return;
        if (numHilos < 1 || numHilos > 2)
            throw new IllegalArgumentException(
                "Esta prueba real usa 1 o 2 hilos");
        // Seleccionar productos pendientes
        List<DatosProducto> pendientes = new ArrayList<>();
        List<Producto> todos = productos.findAll();
        for (Producto p : todos) {
            if (!respuestas.existsByProductoId(p.getId())) {
                DatosProducto datos = new DatosProducto(
                    p.getId(),
                    p.getNombre(),
                    p.getPrecio()
                );
                pendientes.add(datos);
                if (pendientes.size() == 2) {
                    break;
                }
            }
        }
        // Crear el pool de hilos
        ExecutorService pool =  Executors.newFixedThreadPool(numHilos);
        List<Future<Boolean>> futuros = new ArrayList<>();
        long inicio = System.nanoTime();
        int guardados = 0;
        int fallos = 0;
        try {
            // Enviar tareas al pool
            for (DatosProducto p : pendientes) {
                ProcesadorProducto tarea =   new ProcesadorProducto(p, servicio, openai);
                Future<Boolean> futuro = pool.submit(tarea);
                futuros.add(futuro);
            }
            // Recoger resultados
            for (Future<Boolean> f : futuros) {
                try {
                    if (f.get()) {
                        guardados++;
                    }
                } catch (ExecutionException ex) {
                    fallos++;
                    System.err.println(
                        "Tarea fallida: " + ex.getCause()
                    );
                }
            }
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(2, TimeUnit.MINUTES)) {
                pool.shutdownNow();
            }
        }
        long totalMs = (System.nanoTime() - inicio) / 1_000_000;
        System.out.println( "Procesados=" + guardados + ", fallos=" + fallos + ", totalMs=" + totalMs);
    }
}



