package br.com.alura.TabelaFipe.principal;

import br.com.alura.TabelaFipe.model.DadosMarcas;
import br.com.alura.TabelaFipe.model.DadosModelos;
import br.com.alura.TabelaFipe.model.DadosVeículos;
import br.com.alura.TabelaFipe.service.ConsumoAPI;
import br.com.alura.TabelaFipe.service.ConverteDados;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private ConsumoAPI consumo = new ConsumoAPI();
    private ConverteDados converteDados = new ConverteDados();
    private int option;

    private final String URL_BASE = "https://parallelum.com.br/fipe/api/v1";

    public void exibeMenu(){
        System.out.println("""
                =================================================
                  Seja bem-vindo(a) ao Consultor de Tabela Fipe
                =================================================
                
                     1) Carro  2) Moto  3) Caminhão  4) Sair
                
                             Escolha uma opção a cima:
                """);
    }


    public void start() throws JsonProcessingException {
        String endereco;
        do {
            int num1, num2;
            String data;
            exibeMenu();
            option = leitura.nextInt();
            leitura.nextLine();
            switch (option){
                case 1:
                    endereco = URL_BASE + "/carros/marcas";
                    num1 = consultaMarcas(endereco);
                    num2 = consultaModelos(endereco + "/" + num1 + "/modelos");
                    data = consultaVeiculos(endereco + "/" + num1 + "/modelos/" + num2 + "/anos");
                    consultaAno(endereco + "/" + num1 + "/modelos/" + num2 + "/anos/" + data);
                    break;
                case 2:
                    endereco = URL_BASE + "/motos/marcas";
                    num1 = consultaMarcas(endereco);
                    num2 = consultaModelos(endereco + "/" + num1 + "/modelos");
                    data = consultaVeiculos(endereco + "/" + num1 + "/modelos/" + num2 + "/anos");
                    consultaAno(endereco + "/" + num1 + "/modelos/" + num2 + "/anos/" + data);
                    break;
                case 3:
                    endereco = URL_BASE + "/caminhoes/marcas";
                    num1 = consultaMarcas(endereco);
                    num2 = consultaModelos(endereco + "/" + num1 + "/modelos");
                    data = consultaVeiculos(endereco + "/" + num1 + "/modelos/" + num2 + "/anos");
                    consultaAno(endereco + "/" + num1 + "/modelos/" + num2 + "/anos/" + data);
                    break;
                case 4:
                    System.out.println(" Obrigado por utilizar o programa! ");
                    break;
                default:
                    System.out.println(" Opção invalida, tente novamente! ");
            }
        }while (option != 4);
    }


    public int consultaMarcas(String endereco){
        var json = consumo.obterDados(endereco);
        var dados = converteDados.obterLista(json, DadosMarcas.class);
        dados.stream().sorted(Comparator.comparing(DadosMarcas::codigo)).forEach(System.out::println);

        System.out.println("\nEscolha uma das marcas desejadas a cima: ");
        option = leitura.nextInt();
        leitura.nextLine();

        return option;
    }


    public int consultaModelos(String endereco) {
        var json = consumo.obterDados(endereco);
        var dadosVeiculos = converteDados.conversor(json, DadosModelos.class);
        dadosVeiculos.modelos().stream().sorted(Comparator.comparing(DadosMarcas::codigo)).forEach(System.out::println);

        System.out.println("\nDigite o código do carro desejado: ");
        int optionCarro = leitura.nextInt();
        leitura.nextLine();

        return optionCarro;
    }

    public String consultaVeiculos(String endereco){
        var json = consumo.obterDados(endereco);
        List<DadosMarcas> dadosAnos = converteDados.obterLista(json, DadosMarcas.class);

        System.out.println("Anos disponíveis:");
        dadosAnos.stream()
                .sorted(Comparator.comparing(DadosMarcas::codigo))
                .forEach(System.out::println);

        System.out.println("\nDigite o ano-mês desejado: ");

        return leitura.nextLine();
    }

    public void consultaAno(String endereco) throws JsonProcessingException {
        var json = consumo.obterDados(endereco);
        var dadosAno = converteDados.conversor(json, DadosVeículos.class);
        String dadosAnoFormatado = new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(dadosAno);
        System.out.println(dadosAnoFormatado);
    }
}
