package com.example.democlase;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
	boolean existsByNombreIgnoreCase(String nombre);
	// Añadir dentro de ProductoRepository:
	@Modifying(flushAutomatically = true,
	          clearAutomatically = true)
	@Query("update Producto p "
	     + "set p.estado = 'PROCESANDO', "
	     + "p.mensajeError = null "
	     + "where p.id = :id "
	     + "and p.estado = 'PENDIENTE'")
	int reservarPendiente(@Param("id") Long id);

	List<Producto> findByEstadoOrderByIdAsc(
	        String estado);

	long countByEstado(String estado);
	@Modifying(flushAutomatically = true,
	          clearAutomatically = true)
	@Query("update Producto p set p.estado = 'ERROR', "
	     + "p.mensajeError = :mensaje "
	     + "where p.id = :id "
	     + "and p.estado = 'PROCESANDO'")
	int marcarErrorSiProcesando(@Param("id") Long id,
			@Param("mensaje") String mensaje);
	@Modifying
	@Query("""
	    UPDATE Producto p
	    SET p.estado = 'COMPLETADO',
	        p.mensajeError = null
	    WHERE p.id = :id
	      AND p.estado = 'PROCESANDO'
	    """)
	int marcarCompletadoSiProcesando(@Param("id") Long id);


}
