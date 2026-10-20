package Ejercicio_22_sockets_TCP_productor_consumidor;

import java.io.*;
import java.net.*;

public class ClienteProductor {

    public static void main(String[] args) {
        try {
            Socket cliente = new Socket("localhost", 5000);
            BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);
            salida.println("PRODUCTOR");
            for (int i = 0; i < 5; i++) {
                double valor = 20 + Math.random() * 15;
                salida.println(valor);
                System.out.println("Enviada: " + valor);
                System.out.println("Servidor: " + entrada.readLine());
                Thread.sleep(1000);
            }
            entrada.close();
            salida.close();
            cliente.close();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}