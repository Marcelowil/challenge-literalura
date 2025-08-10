package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repositories.AutorRepository;
import com.alura.literalura.repositories.LivroRepository;
import com.alura.literalura.services.ConsumoAPI;
import com.alura.literalura.services.ConverteDados;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.util.List;
import java.util.Scanner;

public class Principal {
    private Scanner sc = new Scanner(System.in);
    private final String ENDERECO = "http://gutendex.com/books/?search=";
    private ConsumoAPI consumo = new ConsumoAPI();
    private ConverteDados conversor = new ConverteDados();
    private LivroRepository livroRepository;
    private AutorRepository autorRepository;

    public Principal(LivroRepository livroRepository, AutorRepository autorRepository ){
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    public void exibirMenu() throws JsonProcessingException {
        var opcao = -1;
        while(opcao != 0){
            String menu = """
                    ESCOLHA O NÚMERO DE SUA OPÇÃO:
                    1 - Buscar livro pelo título
                    2 - Listar livros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos em um determinado ano
                    5 - Listar livros em um determinado idioma
                    0 - Sair
                    """;
            System.out.println(menu);
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao){
                case 1:
                    buscarLivro();
                    break;
                case 2:
                    listaLivros();
                    break;
                case 3:
                    listarAutores();
                    break;
                case 4:
                    autorVivoEmDeterminadoAno();
                    break;
                case 5:
                    buscarPorIdioma();
                    break;
                case 0:
                    System.out.println("Saindo do sistema");
                    break;
                default:
                    System.out.println("Selecione uma opção válida");
            }
        }
    }

    private void buscarPorIdioma() {
        System.out.println("Escolha um idioma:\nes- Espanhol\nen- Inglês\nfr- Francês\npt- Português");
        var idiomaBuscado = sc.nextLine();
        Idioma idioma = Idioma.fromString(idiomaBuscado);
        livroRepository.findByIdioma(idioma).forEach(System.out::println);
    }

    private void autorVivoEmDeterminadoAno() {
        System.out.println("Digite o ano que deseja pesquisar:");
        var ano = sc.nextInt();
        sc.nextLine();
        autorRepository.autorVivoNoAno(ano).forEach(System.out::println);
    }

    private void listarAutores() {
        autorRepository.findAll().forEach(System.out::println);
    }

    private void listaLivros() {
         livroRepository.findAll().forEach(System.out::println);
    }

    private void buscarLivro() throws JsonProcessingException {
        System.out.println("Insira o nome do livro que deseja procurar:");
        String tituloLivro = sc.nextLine();
        var json = consumo.obterDados(ENDERECO + tituloLivro.replace(" ", "%20"));
        if(new ObjectMapper().readTree(json).get("count").asInt() != 0){
            System.out.println(json);
            DadosLivro dadosLivro = conversor.obterDados(json, DadosLivro.class);
            DadosAutor dadosAutor = conversor.obterDados(json, DadosAutor.class);
            Autor autor = new Autor(dadosAutor);
            autor = autorRepository.findByNome(autor.getNome()).orElse(autorRepository.save(autor));
            Livro livro = new Livro(dadosLivro, autor);
            System.out.println(livroRepository.save(livro));
        }else{
            System.out.println("Livro não encontrado!");
        }
    }
}
