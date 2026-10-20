package Ejercicio_22_sockets_TCP_productor_consumidor;

import java.io.*;
import java.net.*;

public class Servidor {

    public static void main(String[] args) {

        try {

            ServerSocket servidor = new ServerSocket(5000);
            Temperatura temperatura = new Temperatura();
            System.out.println("Servidor iniciado");
            while (true) {
                new Hilo(servidor.accept(),temperatura).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}