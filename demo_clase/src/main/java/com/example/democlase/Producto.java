package com.example.democlase;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Producto {
	public Producto(Long id, String nombre, double precio) {
		this.id=id;
		this.nombre=nombre;
		this.precio=precio;
    }
	public Producto() {		
	}
	@Id
	@GeneratedValue(strategy =GenerationType.IDENTITY)
	private Long id;
	@Column
	private String nombre;
	@Column
	private double precio;
	// Nuevos atributos de Producto.java:
	@Column(name = "ESTADO", length = 20,nullable = false)
	private String estado = "PENDIENTE";
	
	@Column(name = "MENSAJE_ERROR", length = 500)
	private String mensajeError;

	// Generar getEstado(), setEstado(),
	// getMensajeError() y setMensajeError().

	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public double getPrecio() {
		return precio;
	}
	public void setPrecio(double precio) {
		this.precio = precio;
	}
	public String getEstado() {
	    return estado;
	}
    public void setEstado(String estado) {
        this.estado = estado;
    }
    public String getMensajeError() {
        return mensajeError;
    }
    public void setMensajeError(String mensajeError) {
        this.mensajeError = mensajeError;
    }
	
}
