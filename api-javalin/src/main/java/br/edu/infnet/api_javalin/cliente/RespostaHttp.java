package br.edu.infnet.api_javalin.cliente;

public record RespostaHttp(
		int status, 
		String corpo, 
		String location, 
		String allow
) {

}