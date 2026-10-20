package Ejercicio_22_sockets_TCP_productor_consumidor;

import java.io.*;
import java.net.*;

public class Hilo extends Thread {

    private Socket cliente;
    private Temperatura temperatura;

    public Hilo(Socket cliente, Temperatura temperatura) {
        this.cliente = cliente;
        this.temperatura = temperatura;
    }

    @Override
    public void run() {

        try {
            BufferedReader entrada = new BufferedReader( 
            		new InputStreamReader( cliente.getInputStream()));
            PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);
            String tipo = entrada.readLine();
            if (tipo.equals("PRODUCTOR")) {
                for (int i = 0; i < 5; i++) {
                    double valor =  Double.parseDouble(entrada.readLine());
                    temperatura.escribir(valor);
                    salida.println("OK");
                }
            } else if (tipo.equals("CONSUMIDOR")) {
                for (int i = 0; i < 5; i++) {
                   // entrada.readLine();
                    double valor = temperatura.leer();
                    salida.println(valor);
                }
            }
            salida.close();
            entrada.close();
            cliente.close();

        } catch (IOException e) {
            e.printStackTrace();

        } catch (InterruptedException e) {
            e.printStackTrace();
            interrupt();

        } catch (NumberFormatException e) {
            System.out.println("Temperatura no válida");
        }
    }
}