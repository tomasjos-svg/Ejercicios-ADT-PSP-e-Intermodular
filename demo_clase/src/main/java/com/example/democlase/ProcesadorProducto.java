package com.example.democlase;


import java.util.concurrent.Callable;

public class ProcesadorProducto
    implements Callable<Boolean> {
  private final DatosProducto producto;
  private final ServicioRespuestas servicio;
  private final OpenAIService openai;

  public ProcesadorProducto(
      DatosProducto producto,
      ServicioRespuestas servicio,
      OpenAIService openai) {
    this.producto = producto;
    this.servicio = servicio;
    this.openai = openai;
  }

  @Override
  public Boolean call() throws Exception {
    String hilo = Thread.currentThread().getName();
    System.out.println(hilo + " inicia producto "
        + producto.id());
    String prompt =
        "Redacta en dos frases una descripcion "
        + "comercial, sin inventar prestaciones, "
        + "del producto " + producto.nombre()
        + " cuyo precio es " + producto.precio();

    long inicio = System.nanoTime();
    String texto = openai.analizar(prompt);
    long ms = (System.nanoTime() - inicio)
        / 1_000_000;

    boolean guardado = servicio.guardarSiNoExiste(
        producto.id(), texto, ms);
    System.out.println(hilo + " finaliza producto "
        + producto.id() + " en " + ms + " ms");
    return guardado;
  }
}
