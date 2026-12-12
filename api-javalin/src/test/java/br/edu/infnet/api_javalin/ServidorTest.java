package br.edu.infnet.api_javalin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.javalin.testtools.JavalinTest;

public class ServidorTest {
	
	private final HttpClient http = HttpClient.newHttpClient();
	
	private static final ObjectMapper JSON = new ObjectMapper();
	
	private HttpResponse<String> get(int porta, String caminho) throws IOException, InterruptedException {
		
		String url = "http://localhost:"+porta+caminho;
		
		HttpRequest request = HttpRequest
				.newBuilder()
				.uri(URI.create(url))
				.GET()
				.build();
		
		return http.send(request, HttpResponse.BodyHandlers.ofString());
	}
	
	private HttpResponse<String> post(int porta, String caminho, String json) throws IOException, InterruptedException {
		
		String url = "http://localhost:"+porta+caminho;
		
		HttpRequest request = HttpRequest
				.newBuilder()
				.uri(URI.create(url))
				.header("Content-Type", "application/json; charset=UTF-8")
				.POST(HttpRequest.BodyPublishers.ofString(json))
				.build();
		
		return http.send(request, HttpResponse.BodyHandlers.ofString());
	}

	@Test
	void helloDeveRetornar200() {
		
		JavalinTest.test(Servidor.criar(), (server, client) -> {
			
			HttpResponse<String> response = get(server.port(), "/hello");
			
			assertEquals(200, response.statusCode());
			
			assertEquals("Hello, Javalin!", response.body());
		});
	}
	
	@Test
	void deveCriarEquipamento() {

		JavalinTest.test(Servidor.criar(), (server, client) -> {
			
			String json = """
					{
						"nome": "impressora",
						"tipo": "Impressora",
						"disponivel": true
					}
					""";
			
			HttpResponse<String> response = post(server.port(), "/equipamentos", json);
			
			assertEquals(201, response.statusCode());			
			
			assertTrue(response.headers().firstValue("Location").isPresent());
		});		
	}
	
	@Test
	void deveRecuperarEquipamentoIncluido() {
		
		JavalinTest.test(Servidor.criar(), (server, client) -> {
			
			String json = """
					{
						"nome": "monitor",
						"tipo": "Video",
						"disponivel": true
					}
					""";
			
			HttpResponse<String> cadastro = post(server.port(), "/equipamentos", json);
			
			assertEquals(201, cadastro.statusCode());			
			
			String location = cadastro.headers().firstValue("Location").orElseThrow();
			
			HttpResponse<String> consulta = get(server.port(), location);
			
			JsonNode equipamento = JSON.readTree(consulta.body());
			
			assertEquals(200, consulta.statusCode());
			
			assertEquals("monitor", equipamento.get("nome").asText());
		});		
	}
	
	@Test
	void deveConterEquipamentoNaListagem() {
		
		JavalinTest.test(Servidor.criar(), (server, client) -> {
			
			String json = """
					{
						"nome": "projetor",
						"tipo": "Projeção",
						"disponivel": false
					}
					""";
			
			HttpResponse<String> cadastro = post(server.port(), "/equipamentos", json);
			
			assertEquals(201, cadastro.statusCode());			
			
			HttpResponse<String> listagem = get(server.port(), "/equipamentos");
			
			assertEquals(200, listagem.statusCode());
			
			JsonNode equipamentos = JSON.readTree(listagem.body());
			
			assertTrue(equipamentos.isArray());
			
			assertFalse(equipamentos.isEmpty());
		});		
	}
}
