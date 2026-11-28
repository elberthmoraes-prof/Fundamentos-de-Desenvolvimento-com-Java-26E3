package br.edu.infnet.app;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class EquipamentoService {

    private static final String BASE_URL = "http://localhost:8081/api/equipamentos";
    private static final String URL_CODIGO = "http://localhost:8081/api/codigos/novo";	

    public static Integer extrairID(String location){

    	if(location == null || !location.matches(".*/[0-9]+")) {
    		return null;
    	}
    	
    	int posicao = location.lastIndexOf('/');
    	
    	return Integer.parseInt(location.substring(posicao + 1));
    }
    
    public static String gerarCodigo() {
    	
    	RespostaHttp resposta = ClienteHttp.executarRequisicao("GET", URL_CODIGO, null);
    	
    	if(resposta == null || resposta.status() != 200) {
    		return null;
    	}
    	
    	return extrairCodigo(resposta.corpo());
    }
    
    public static String extrairCodigo(String json) {
    	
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
    
    public static RespostaHttp consultarOpcoes(String tipo, int limite) {

        String tipoCodificado =
                URLEncoder.encode(
                    tipo,
                    StandardCharsets.UTF_8
                );

        String endereco = BASE_URL
                + "?tipo=" + tipoCodificado
                + "&limite=" + limite;

        return ClienteHttp.executarRequisicao("OPTIONS", endereco, null);
    }

    public static RespostaHttp consultarOpcoes(int id) {
    	return ClienteHttp.executarRequisicao("OPTIONS", BASE_URL + "/" + id, null);
    }
   
    public static RespostaHttp consultarOpcoes() {
    	return ClienteHttp.executarRequisicao("OPTIONS", BASE_URL, null);
    }

    public static RespostaHttp demonstrarMetodoNaoPermitido() {
    	return ClienteHttp.executarRequisicao("PUT", BASE_URL, null);
    }
    
    public static RespostaHttp excluirEquipamento(int id) {
    	
    	return ClienteHttp.executarRequisicao("DELETE", BASE_URL + "/" + id, null);
    }

    public static RespostaHttp atualizarComPut(int id) {

        String json = "{"
                + "\"nome\": \"Computador atualizado com PUT\","
                + "\"tipo\": \"computador\","
                + "\"disponivel\": true"
                + "}";
    	
        return ClienteHttp.executarRequisicao("PUT", BASE_URL + "/" + id, json);
    }

    public static RespostaHttp atualizarComPut(int id, String codigo) {

        String json = "{"
                + "\"nome\": \"Notebook atualizado\","
                + "\"tipo\": \"computador\","
                + "\"disponivel\": false,"
                + "\"codigo\": \"%s\""
                + "}";

        json = json.formatted(codigo);
    	
        return ClienteHttp.executarRequisicao("PUT", BASE_URL + "/" + id, json);
    }
    
    public static RespostaHttp atualizarComPost(int id){

        String json = "{"
                + "\"nome\": \"Computador atualizado com POST\","
                + "\"tipo\": \"computador\","
                + "\"disponivel\": false"
                + "}";
    	
        return ClienteHttp.executarRequisicao("POST", BASE_URL + "/" + id, json);
    }
    
    public static RespostaHttp cadastrarEquipamento() {

        String json = "{"
                + "\"nome\": \"Impressora do Infnet\","
                + "\"tipo\": \"impressora\","
                + "\"disponivel\": true"
                + "}";

        return ClienteHttp.executarRequisicao("POST", BASE_URL, json);
    }
    
    public static RespostaHttp cadastrarEquipamento(String codigo){

        String json = "{"
                + "\"nome\": \"Impressora do Infnet\","
                + "\"tipo\": \"impressora\","
                + "\"disponivel\": true,"
                + "\"codigo\": \"%s\""
                + "}";

        json = json.formatted(codigo);

        return ClienteHttp.executarRequisicao("POST", BASE_URL, json);
    }

    public static RespostaHttp filtrarEquipamentos(String tipo, int limite) {

        String tipoCodificado =
                URLEncoder.encode(
                    tipo,
                    StandardCharsets.UTF_8
                );

        String endereco = BASE_URL
                + "?tipo=" + tipoCodificado
                + "&limite=" + limite;

        return ClienteHttp.executarRequisicao("GET", endereco, null);
    }

    public static RespostaHttp consultarEquipamento(int id) {

        return ClienteHttp.executarRequisicao("GET", BASE_URL + "/" + id, null);
    }

    public static RespostaHttp listarEquipamentos() {

    	return ClienteHttp.executarRequisicao("GET", BASE_URL, null);
    }
}
