package br.edu.infnet.api_javalin;

public class Aplicacao {

	public static void main(String[] args) {
		
		Servidor.criar().start(7000);
	}
	
}
