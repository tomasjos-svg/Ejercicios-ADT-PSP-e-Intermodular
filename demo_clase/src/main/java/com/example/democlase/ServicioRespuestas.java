package com.example.democlase;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioRespuestas {
  @Autowired
  private final ProductoRepository productos;
  @Autowired
  private final RespuestaProcesoRepository respuestas;

  public ServicioRespuestas(ProductoRepository productos,RespuestaProcesoRepository respuestas) {
    this.productos = productos;
    this.respuestas = respuestas;
  }
/*
  @Transactional
  public boolean guardarSiNoExiste(
      Long id, String texto, long ms) {
    if (respuestas.existsByProductoId(id))
      return false;
    Producto p = productos.findById(id)
        .orElseThrow();
    respuestas.save(new RespuestaProceso(
        p, texto, LocalDateTime.now(), ms));
    return true;
  }
  */
  @Transactional
  public boolean guardarSiNoExiste(Long id, String texto, long ms) {
      Producto p = productos.findById(id).orElseThrow();
      if (!"PROCESANDO".equals(p.getEstado())) {
    	      System.out.println("Producto " + id + ": estado incorrecto: " + p.getEstado());
          return false;
      }
      if (respuestas.existsByProductoId(id)) {
    	      System.out.println("Producto " + id + ": ya existe una respuesta");
          return false;
      }
      respuestas.saveAndFlush(new RespuestaProceso(p, texto, LocalDateTime.now(), ms));
      p.setEstado("COMPLETADO");
      p.setMensajeError(null);
      productos.saveAndFlush(p);
      return true;
  }

}
