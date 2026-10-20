package Ejercicio_22_sockets_TCP_productor_consumidor;

public class Temperatura {

    private double temperatura;
    private boolean disponible = false;

    public synchronized void escribir(double valor) throws InterruptedException {

        while (disponible) {
        	System.out.println("esperando poder cargar el valor de temperatura");
            wait();
        }
        temperatura = valor;
        disponible = true;
        System.out.println("Temperatura escrita: " + temperatura);
        notifyAll();
    }

    public synchronized double leer() throws InterruptedException {

        while (!disponible) {
        	System.out.println("esperando poder leer el valor de temperatura");
            wait();
        }
        double valor = temperatura;
        disponible = false;
        System.out.println("Temperatura leída: " + valor);
        notifyAll();
        return valor;
    }
}