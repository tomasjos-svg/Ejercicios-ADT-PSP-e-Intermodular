package com.example.democlase;

import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OpenAIService {
    private final RestTemplate http = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();
    @Value("${app.openai.model}") private String modelo;
    @Value("${app.openai.url}") private String url;

    public String analizar(String prompt) throws Exception {
      //  String clave = System.getenv("OPENAI_API_KEY");
    	String clave ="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";
        if (clave == null || clave.isBlank())
            throw new IllegalStateException("Falta OPENAI_API_KEY");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(clave);
        var cuerpo = Map.of("model", modelo, "input", prompt);
        var peticion = new HttpEntity<>(cuerpo, headers);
        ResponseEntity<String> respuesta = http.exchange(
                url, HttpMethod.POST, peticion, String.class);
        JsonNode raiz = mapper.readTree(respuesta.getBody());
        StringBuilder texto = new StringBuilder();
        for (JsonNode salida : raiz.path("output")) {
            if (!"message".equals(salida.path("type").asString())) continue;
            for (JsonNode parte : salida.path("content")) {
                if ("output_text".equals(parte.path("type").asString()))
                    texto.append(parte.path("text").asString()).append("\n");
            }
        }
        if (texto.isEmpty())
            throw new IllegalStateException("No hay texto en output");
        return texto.toString().trim();
    }
}
