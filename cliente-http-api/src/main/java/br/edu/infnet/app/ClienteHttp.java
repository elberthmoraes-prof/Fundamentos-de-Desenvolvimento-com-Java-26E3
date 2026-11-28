package br.edu.infnet.app;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class ClienteHttp {

    private static final String BASE_URL = "http://localhost:8081/api/equipamentos";
    private static final String URL_CODIGO = "http://localhost:8081/api/codigos/novo";	
    
    public static void main(String[] args) {

//        System.out.println(BASE_URL);
//
//        listarEquipamentos();
//
//        consultarEquipamento(1);
//
//        consultarEquipamento(10);
//
//        filtrarEquipamentos("monitor", 2);
//
//        cadastrarEquipamento();
//
//        filtrarEquipamentos("impressora", 2);
//        
//        filtrarEquipamentos("computador", 2);
//        
//        atualizarComPost(1);
//        
//        atualizarComPut(1);
//        
//        filtrarEquipamentos("computador", 2);
//        
//        consultarEquipamento(3);//200
//        
//        excluirEquipamento(3);//204
//        
//        consultarEquipamento(3);//404
//
//        consultarEquipamento(2);//200
//        
//        excluirEquipamento(2);//403
//        
//        consultarEquipamento(2);//200
//        
//        demonstrarMetodoNaoPermitido();
//        
//        consultarOpcoes();
//        
//        consultarOpcoes(1);
// 
//        consultarOpcoes("computador", 2);
    	
    	executarFluxoCompleto();
    }
    
    private static void executarFluxoCompleto() {
    	System.out.println();
    	System.out.println("CRUD: INICIANDO O FLUXO");
    	
    	// 1. Gerar o código
    	String codigo = gerarCodigo();
    	if(codigo == null) {
    		System.out.println("Falha ao gerar o código.");
    		return;
    	}
    	
    	// 2. Cadastrar o equipamento
    	RespostaHttp cadastro = cadastrarEquipamento(codigo);
    	if(cadastro == null || cadastro.status() != 201) {
    		System.out.println("Falha ao cadastrar o equipamento.");
    		return;
    	}
    	
    	// 3. Recuperar o identificador gerado
		Integer id = extrairID(cadastro.location());
		if(id == null) {
    		System.out.println("ID não foi encontrado.");
			return;
		}
		
		// 4. Verificar a inclusão
		consultarEquipamento(id);
		
		// 5. Atualizar o equipamento
		RespostaHttp atualizacao = atualizarComPut(id, codigo);
		if(atualizacao == null || atualizacao.status() != 200) {
			System.out.println("Falha na atualização do equipamento.");
			return;
		}
		
		// 6. Verificar a atualização
		consultarEquipamento(id);
		
		// 7. Excluir o equipamento 
		RespostaHttp exclusao = excluirEquipamento(id);
		if(exclusao == null || exclusao.status() != 204) {
			System.out.println("Falha na exclusão do equipamento.");
			return;
		}
		
		// 8. Verificar a exclusão
		consultarEquipamento(id);		
		
		System.out.println();
    	System.out.println("CRUD: FLUXO CONCLUÍDO");
    }

    private static Integer extrairID(String location){

    	if(location == null || !location.matches(".*/[0-9]+")) {
    		return null;
    	}
    	
    	int posicao = location.lastIndexOf('/');
    	
    	return Integer.parseInt(location.substring(posicao + 1));
    }
    
    private static String gerarCodigo() {
    	
    	RespostaHttp resposta = executarRequisicao("GET", URL_CODIGO, null);
    	
    	if(resposta == null || resposta.status() != 200) {
    		return null;
    	}
    	
    	return extrairCodigo(resposta.corpo());
    }
    
    private static String extrairCodigo(String json) {
    	
    	String marcador = "\"codigo\":\"";
    	
    	int inicio = json.indexOf(marcador);
    	
    	if(inicio < 0) {
    		return null;
    	}
    	
    	inicio = inicio + marcador.length();
    	
    	int fim = json.indexOf('"', inicio);
    	
    	if(fim < 0) {
    		return null;
    	}
 
    	return json.substring(inicio, fim);
    }
    
    private static void consultarOpcoes(String tipo, int limite) {

        String tipoCodificado =
                URLEncoder.encode(
                    tipo,
                    StandardCharsets.UTF_8
                );

        String endereco = BASE_URL
                + "?tipo=" + tipoCodificado
                + "&limite=" + limite;

        executarRequisicao(
        		"OPTIONS", 
        		endereco, 
        		null
        	);
    }

    private static void consultarOpcoes(int id) {
    	executarRequisicao(
    			"OPTIONS", 
    			BASE_URL + "/" + id, 
    			null
    		);
    }
   
    private static void consultarOpcoes() {
    	executarRequisicao(
    			"OPTIONS", 
    			BASE_URL, 
    			null
    		);
    }

    private static void demonstrarMetodoNaoPermitido() {
    	executarRequisicao("PUT", BASE_URL, null);
    }
    
    private static RespostaHttp excluirEquipamento(int id) {
    	
    	RespostaHttp resposta = executarRequisicao(
    			"DELETE", 
    			BASE_URL + "/" + id, 
    			null
    		);
    	
    	return resposta;
    }

    private static void atualizarComPut(int id) {

        String json = "{"
                + "\"nome\": \"Computador atualizado com PUT\","
                + "\"tipo\": \"computador\","
                + "\"disponivel\": true"
                + "}";
    	
        executarRequisicao(
            	"PUT", 
            	BASE_URL + "/" + id, 
            	json
            );
    }

    private static RespostaHttp atualizarComPut(int id, String codigo) {

        String json = "{"
                + "\"nome\": \"Notebook atualizado\","
                + "\"tipo\": \"computador\","
                + "\"disponivel\": false,"
                + "\"codigo\": \"%s\""
                + "}";

        json = json.formatted(codigo);
    	
        return executarRequisicao("PUT", BASE_URL + "/" + id, json);
    }
    
    private static void atualizarComPost(int id){

        String json = "{"
                + "\"nome\": \"Computador atualizado com POST\","
                + "\"tipo\": \"computador\","
                + "\"disponivel\": false"
                + "}";
    	
        executarRequisicao(
        	"POST", 
        	BASE_URL + "/" + id, 
        	json
        );
    }
    
    private static void cadastrarEquipamento() {

        String json = "{"
                + "\"nome\": \"Impressora do Infnet\","
                + "\"tipo\": \"impressora\","
                + "\"disponivel\": true"
                + "}";

        executarRequisicao("POST", BASE_URL, json);
    }
    
    private static RespostaHttp cadastrarEquipamento(String codigo){

        String json = "{"
                + "\"nome\": \"Impressora do Infnet\","
                + "\"tipo\": \"impressora\","
                + "\"disponivel\": true,"
                + "\"codigo\": \"%s\""
                + "}";

        json = json.formatted(codigo);

        return executarRequisicao("POST", BASE_URL, json);
    }

    private static void filtrarEquipamentos(String tipo, int limite) {

        String tipoCodificado =
                URLEncoder.encode(
                    tipo,
                    StandardCharsets.UTF_8
                );

        String endereco = BASE_URL
                + "?tipo=" + tipoCodificado
                + "&limite=" + limite;

        executarRequisicao("GET", endereco, null);
    }

    private static void consultarEquipamento(int id) {

        executarRequisicao(
            "GET",
            BASE_URL + "/" + id,
            null
        );
    }

    private static void listarEquipamentos() {

    	RespostaHttp resposta = executarRequisicao("GET", BASE_URL, null);
    	
    	if(resposta != null) {
    		System.out.println("Status armazenado: " + resposta.status());

    	    System.out.println("Corpo armazenado: " + resposta.corpo());    	
    	}
    }

    private static RespostaHttp executarRequisicao(String metodo, String endereco, String json) {

        HttpURLConnection conexao = null;

        StringBuilder sb = new StringBuilder();
        int status = 0;
        String location = null;
        String allow = null;
        
        try {

            // 1 - Abertura da conexão.
            conexao = (HttpURLConnection)URI.create(endereco).toURL().openConnection();

            // 2 - Configuração da requisição.
            conexao.setRequestMethod(metodo);
            conexao.setConnectTimeout(5000);
            conexao.setReadTimeout(5000);

            conexao.setRequestProperty("Accept", "application/json");

            // 3 - Envio do JSON, quando necessário.
            if (json != null) {

                conexao.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

                conexao.setDoOutput(true);

                byte[] dados = json.getBytes(StandardCharsets.UTF_8);

                try (DataOutputStream escrita = new DataOutputStream(conexao.getOutputStream())) {

                    escrita.write(dados);
                }
            }

            // 4 - Recuperação do status HTTP.
            status = conexao.getResponseCode();

            System.out.println();
            System.out.println("==============================");

            System.out.println("MÉTODO: " + metodo);
            System.out.println("URL: " + endereco);
            System.out.println("STATUS HTTP: " + status);

            System.out.println("CONTENT TYPE: " + conexao.getContentType());

            location = conexao.getHeaderField("Location");
            System.out.println("LOCATION: " + location);

            allow = conexao.getHeaderField("Allow");
            System.out.println("ALLOW: " + allow);

            
            
            // 5 - Seleção do fluxo.
            InputStream fluxo = status >= 400
                    ? conexao.getErrorStream()
                    : conexao.getInputStream();

            // 6 - Leitura do conteúdo.
            if (fluxo != null) {

                try (BufferedReader leitura = new BufferedReader(new InputStreamReader(fluxo, StandardCharsets.UTF_8))) {

                    String linha = leitura.readLine();

                    while (linha != null) {

                        System.out.println(linha);
                        
                        sb.append(linha).append(System.lineSeparator());
                        
                        linha = leitura.readLine();
                    }
                }

            } else {

                System.out.println("Resposta sem conteúdo.");
            }

        } catch (IOException e) {

            System.out.println("Falha de comunicação: " + e.getMessage());

            e.printStackTrace();
            
            return null;

        } finally {

            if (conexao != null) {
                conexao.disconnect();
            }

            System.out.println("Processo encerrado!!!");
        }
        
        return new RespostaHttp(status, sb.toString(), location, allow);
    }
}