package com.example.democlase;
/*
import java.util.concurrent.Callable;
import org.springframework.web.client.HttpStatusCodeException;


public class TrabajadorProductos
        implements Callable<Integer> {
    private final RepartidorProductos repartidor;
    private final ProductoRepository productos;
    private final ServicioRespuestas servicio;
    private final OpenAIService openai;
   
    private final RateLimiterPrueba limite;
    private final int maxIntentos;
    private final long esperaInicialMs;

    public TrabajadorProductos(RepartidorProductos repartidor, ProductoRepository productos,ServicioRespuestas servicio,OpenAIService openai, RateLimiterPrueba limite, int maxIntentos, long esperaInicialMs) {
        this.repartidor = repartidor;
        this.productos = productos;
        this.servicio = servicio;
        this.openai = openai;
		this.limite = limite;
		this.maxIntentos = maxIntentos;
		this.esperaInicialMs = esperaInicialMs;
    }

    @Override
    public Integer call() throws Exception {
        int guardados = 0;
        Long id;
        while ((id = repartidor.siguiente()) != null) {
            String hilo = Thread.currentThread().getName();
            System.out.println(hilo + " reserva " + id);
            try {
                Producto p = productos.findById(id).orElseThrow();
                String prompt =
                    "Redacta en dos frases una descripcion "
                    + "comercial, sin inventar prestaciones, "
                    + "del producto " + p.getNombre()
                    + " cuyo precio es " + p.getPrecio();

               // long inicio = System.nanoTime();
              //  String texto = openai.analizar(prompt);
              //  long ms = (System.nanoTime() - inicio)/1_000_000;

              //  if (servicio.guardarSiNoExiste(id, texto, ms)) 
              //  	guardados++; 
                long inicio = System.nanoTime();
                String texto = analizarConReintentos(prompt, id);
                long ms = (System.nanoTime() - inicio) / 1_000_000;

                if (servicio.guardarSiNoExiste(id, texto, ms))
                    guardados++;

                System.out.println(hilo + " finaliza " + id + " en " + ms + " ms");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw ex;
            } 
            catch (Exception ex) {
                System.err.println(hilo + " fallo en " + id + ": " + ex.getMessage());
            } 
        }
        return guardados;
    }
    
    private String analizarConReintentos(String prompt,
            Long id) throws Exception {
        for (int intento = 1;
                intento <= maxIntentos; intento++) {
            limite.esperarTurno();
            try {
                return openai.analizar(prompt);
            } catch (HttpStatusCodeException ex) {
                int codigo = ex.getStatusCode().value();
                if (codigo != 429 || intento == maxIntentos)
                    throw ex;

                long espera = esperaInicialMs * (1L << (intento - 1));
                System.out.println("Producto " + id + ": 429, intento " + intento + ", espera " + espera + " ms");
                Thread.sleep(espera);
            }
        }
        throw new IllegalStateException(
            "No se obtuvo respuesta para " + id);
    }

}
*/


import java.util.concurrent.Callable;
import org.springframework.web.client.HttpStatusCodeException;

public class TrabajadorProductos    implements Callable<Integer> {
    private final RepartidorProductos repartidor;
    private final ProductoRepository productos;
    private final EstadoProductoService estados;
    private final ServicioRespuestas servicio;
    private final OpenAIService openai;
    private final RateLimiterPrueba limite;
    private final int maxIntentos;
    private final long esperaInicialMs;

    public TrabajadorProductos(
            RepartidorProductos repartidor,
            ProductoRepository productos,
            EstadoProductoService estados,
            ServicioRespuestas servicio,
            OpenAIService openai,
            RateLimiterPrueba limite,
            int maxIntentos, long esperaInicialMs) {
        this.repartidor = repartidor;
        this.productos = productos;
        this.estados = estados;
        this.servicio = servicio;
        this.openai = openai;
        this.limite = limite;
        this.maxIntentos = maxIntentos;
        this.esperaInicialMs = esperaInicialMs;
    }

    @Override
    public Integer call() throws Exception {
        int guardados = 0;
        Long id;
        while (!Thread.currentThread().isInterrupted()
                && (id = repartidor.siguiente()) != null) {
            if (!estados.marcarProcesando(id))
                continue;
            try {
                Producto p = productos.findById(id).orElseThrow();
                String prompt = "Redacta en dos frases una descripcion "
                    + "comercial, sin inventar prestaciones, "
                    + "del producto " + p.getNombre()
                    + " cuyo precio es " + p.getPrecio();
                long inicio = System.nanoTime();
                String texto = analizarConReintentos(prompt, id);
                long ms = (System.nanoTime() - inicio)/ 1_000_000;
                boolean guardado =  servicio.guardarSiNoExiste(id, texto, ms);
              	System.out.println( "Producto " + id + " guardado: " + guardado);
                	if (guardado)
                	    guardados++;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                estados.marcarError(id,"Procesamiento interrumpido");
                break;
            } catch (Exception ex) {
                estados.marcarError(id, ex.getMessage());
                System.err.println("Error " + id + ": " + ex.getMessage());
            }
        }
        return guardados;
    }

    private String analizarConReintentos( String prompt, Long id) throws Exception {
        for (int intento = 1; intento <= maxIntentos; intento++) {
            limite.esperarTurno();
            try {
                return openai.analizar(prompt);
            } catch (HttpStatusCodeException ex) {
                if (ex.getStatusCode().value() != 429  || intento == maxIntentos)
                    throw ex;
                long espera = esperaInicialMs * (long) Math.pow(2, intento - 1);
                System.out.println("429 producto " + id + "; espera " + espera + " ms");
                Thread.sleep(espera);
            }
        }
        throw new IllegalStateException( "No se obtuvo respuesta: " + id);
    }
}
