package com.example.democlase;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaProcesoRepository
    extends JpaRepository<RespuestaProceso, Long> {
    boolean existsByProductoId(Long productoId);
}
