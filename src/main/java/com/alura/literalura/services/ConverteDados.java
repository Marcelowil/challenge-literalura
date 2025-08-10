package com.alura.literalura.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class ConverteDados implements IConverteDados{
    private ObjectMapper mapper = new ObjectMapper();

    @Override
    public <T> T obterDados(String json, Class<T> classe) {
        try {
            return mapper.readValue(converterJson(json,classe.getSimpleName()), classe);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private String converterJson(String json, String nomeClasse) throws JsonProcessingException {
        JsonNode resultado = mapper.readTree(json).get("results").get(0);
        ObjectNode jsonConvertido = mapper.createObjectNode();
        if(nomeClasse.equalsIgnoreCase("DadosLivro")) {
            jsonConvertido.put("title", resultado.get("title"));
            jsonConvertido.put("languages", resultado.get("languages").get(0));
            jsonConvertido.put("download_count", resultado.get("download_count"));
        }else if(nomeClasse.equalsIgnoreCase("DadosAutor")){
            jsonConvertido.put("name", resultado.findValue("authors").get(0).get("name"));
            jsonConvertido.put("birth_year", resultado.findValue("authors").get(0).get("birth_year"));
            jsonConvertido.put("death_year", resultado.findValue("authors").get(0).get("death_year"));
        }
        return mapper.writeValueAsString(jsonConvertido);
    }

}
