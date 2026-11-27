package br.edu.infnet.app;

public record RespostaHttp(
		int status, 
		String corpo, 
		String location, 
		String allow
) {

}