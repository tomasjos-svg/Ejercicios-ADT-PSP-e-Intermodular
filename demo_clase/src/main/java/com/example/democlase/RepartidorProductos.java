package com.example.democlase;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Queue;

public class RepartidorProductos {
    private final Queue<Long> pendientes =
            new ArrayDeque<>();

    public RepartidorProductos(Collection<Long> ids) {
        pendientes.addAll(ids);
    }

    public synchronized Long siguiente() {
        return pendientes.poll();
    }
}
