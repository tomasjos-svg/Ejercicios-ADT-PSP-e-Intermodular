package com.example.democlase;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuardadoProductosService {
    private final ProductoRepository repo;
    public GuardadoProductosService(ProductoRepository repo) {
        this.repo = repo;
    }
    @Transactional
    public int guardarTodos(List<ProductoCsv> datos) {
        int insertados = 0;
        for (ProductoCsv d : datos) {
            if (repo.existsByNombreIgnoreCase(d.nombre()))
                throw new IllegalArgumentException(
                        "Producto ya existente: " + d.nombre());
            Producto p = new Producto();
            p.setNombre(d.nombre());
            p.setPrecio(d.precio());
            repo.save(p);
            insertados++;
        }
        return insertados;
    }
}
