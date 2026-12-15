package com.example.democlase;

public class RateLimiterPrueba {
    private final long intervaloMs;
    private long proximoInicio=0;

    public RateLimiterPrueba(long intervaloMs) {
        if (intervaloMs < 0)
            throw new IllegalArgumentException("Intervalo negativo");
        this.intervaloMs = intervaloMs;
    }

    public synchronized void esperarTurno() throws InterruptedException {
        long ahora = System.currentTimeMillis();
        long espera = Math.max(0, proximoInicio-ahora);
        if (espera > 0) Thread.sleep(espera);
        long instante = System.currentTimeMillis();
        proximoInicio = instante + intervaloMs;
        System.out.println(Thread.currentThread().getName() + " autorizado en " + instante);
    }
}
