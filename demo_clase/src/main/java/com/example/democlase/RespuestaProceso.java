package com.example.democlase;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "RESPUESTA_PROCESO",uniqueConstraints = @UniqueConstraint(
        columnNames = "PRODUCTO_ID"))
public class RespuestaProceso {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY,optional = false)
  @JoinColumn(name = "PRODUCTO_ID",nullable = false)
  private Producto producto;

  @Lob
  @Column(name = "TEXTO_RESPUESTA",nullable = false)
  private String textoRespuesta;

  @Column(name = "FECHA", nullable = false)
  private LocalDateTime fecha;

  @Column(name = "DURACION_MS",nullable = false)
  private long duracionMs;

  public RespuestaProceso() { }

  public RespuestaProceso(Producto producto,
      String texto, LocalDateTime fecha,
      long duracionMs) {
    this.producto = producto;
    this.textoRespuesta = texto;
    this.fecha = fecha;
    this.duracionMs = duracionMs;
  }
  // Generar getters y setters con Eclipse.

  public Long getId() {
	return id;
  }

  public void setId(Long id) {
	this.id = id;
  }

  public Producto getProducto() {
	return producto;
  }

  public void setProducto(Producto producto) {
	this.producto = producto;
  }

  public String getTextoRespuesta() {
	return textoRespuesta;
  }

  public void setTextoRespuesta(String textoRespuesta) {
	this.textoRespuesta = textoRespuesta;
  }

  public LocalDateTime getFecha() {
	return fecha;
  }

  public void setFecha(LocalDateTime fecha) {
	this.fecha = fecha;
  }

  public long getDuracionMs() {
	return duracionMs;
  }

  public void setDuracionMs(long duracionMs) {
	this.duracionMs = duracionMs;
  }
}
