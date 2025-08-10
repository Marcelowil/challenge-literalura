package com.alura.literalura.model;

public enum Idioma {
    PORTUGUES("pt"),
    ESPANHOL("es"),
    FRANCES("fr"),
    INGLES("en");

    private String lingua;

    Idioma (String lingua){
        this.lingua = lingua;
    }

    public static Idioma fromString(String text){
        for(Idioma idioma : Idioma.values()){
            if(idioma.lingua.equalsIgnoreCase(text)){
                return idioma;
            }
        }
        throw new IllegalArgumentException("Nenhum idioma encontrado para a : " + text);
    }
}
