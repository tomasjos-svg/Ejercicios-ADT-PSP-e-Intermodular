package com.example.democlase;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;



@Service
public class CargaProductosService {
    private final ProductoRepository repo;
    public CargaProductosService(ProductoRepository repo) {
        this.repo = repo;
    }
    public ResultadoImportacion importar(MultipartFile fichero) {
        if (fichero.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Fichero vacio");
        int insertados = 0, omitidos = 0, errores = 0;
        List<String> incidencias = new ArrayList<>();
        Set<String> nombresEnFichero = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                fichero.getInputStream(), StandardCharsets.UTF_8))) {
            String cabecera = br.readLine();
            if (cabecera != null && cabecera.startsWith("\uFEFF"))
                cabecera = cabecera.substring(1);
            if (cabecera == null || !cabecera.trim().equalsIgnoreCase("nombre;precio"))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cabecera esperada: nombre;precio");
            String linea;
            int num = 1;
          /*
           *   List<ProductoCsv> productosValidos = new ArrayList<>();
           */
            while ((linea = br.readLine()) != null) {
                num++;
                if (linea.isBlank()) { omitidos++; continue; }
                String[] c = linea.split(";", -1);
                if (c.length != 2 || c[0].isBlank()) {
                    errores++;
                    incidencias.add("Linea " + num + ": formato incorrecto");
                    continue;
                }
                String nombre = c[0].trim();
                double precio;
                try {
                    precio = Double.parseDouble(c[1].trim());
                    if (!Double.isFinite(precio) || precio < 0)
                        throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    errores++;
                    incidencias.add("Linea " + num + ": precio invalido");
                    continue;
                }
                String clave = nombre.toLowerCase(Locale.ROOT);
                if (nombresEnFichero.contains(clave) || repo.existsByNombreIgnoreCase(nombre)) {
                    omitidos++;
                    continue;
                }
                Producto p = new Producto();
                p.setNombre(nombre);
                p.setPrecio(precio);
                repo.save(p);
                nombresEnFichero.add(clave);
                insertados++;
                /*
                 * productosValidos.add(new ProductoCsv(nombre, precio));                 * 
                 */
            }
            /*
             * int insertados = guardadoProductosService.guardarTodos(productosValidos);
             */
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se pudo leer el fichero", ex);
        }
        return new ResultadoImportacion(insertados, omitidos,
                errores, incidencias);
    }
}

