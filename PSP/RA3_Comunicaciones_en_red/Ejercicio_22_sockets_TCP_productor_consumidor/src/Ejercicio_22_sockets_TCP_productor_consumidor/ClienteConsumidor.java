package Ejercicio_22_sockets_TCP_productor_consumidor;

import java.io.*;
import java.net.*;

public class ClienteConsumidor {

    public static void main(String[] args) {

        try {
            Socket cliente = new Socket("localhost", 5000);
            BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);

            salida.println("CONSUMIDOR");
            for (int i = 0; i < 5; i++) {
              //  salida.println("LEER");
                String valor = entrada.readLine();
                System.out.println("Temperatura recibida: " + valor);
                Thread.sleep(1500);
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