
package com.example.democlase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Service
public class EstadoProductoService {
    private final ProductoRepository repo;

    public EstadoProductoService(ProductoRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public boolean marcarProcesando(Long id) {
        return repo.reservarPendiente(id) == 1;
    }

    @Transactional
    public void marcarError(Long id, String mensaje) {
        String texto = (mensaje == null)
            ? "Error sin detalle" : mensaje;
        if (texto.length() > 500)
            texto = texto.substring(0, 500);
        repo.marcarErrorSiProcesando(id, texto);
    }
    @Transactional
    public void marcarCompletado(Long id) {
        repo.marcarCompletadoSiProcesando(id);
    }

}
