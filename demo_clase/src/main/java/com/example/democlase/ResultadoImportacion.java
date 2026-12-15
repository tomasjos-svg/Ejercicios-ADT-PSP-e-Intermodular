package com.example.democlase;

import java.util.List;

public record ResultadoImportacion(int insertados, int omitidos,
        int errores, List<String> incidencias) {
	
	
}
