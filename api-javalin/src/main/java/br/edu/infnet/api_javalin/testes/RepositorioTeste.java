package br.edu.infnet.api_javalin.testes;

import br.edu.infnet.api_javalin.modelo.Equipamento;
import br.edu.infnet.api_javalin.repositorio.EquipamentoRepositorio;

public class RepositorioTeste {

	public static void main(String[] args) {
		
		EquipamentoRepositorio repositorio = new EquipamentoRepositorio();
		
		repositorio.incluir("Tela linda", "Monitor", true);		
		repositorio.incluir("Segunda Tela linda", "Outro Monitor", false);
		repositorio.incluir("Terceira Tela linda", "Mais um Monitor", true);
		
		for(Equipamento e : repositorio.obterLista()) {
			System.out.println("id: " + e.id());
			System.out.println("nome: " + e.nome());
			System.out.println("tipo: " + e.tipo());
			System.out.println("disponivel: " + e.disponivel());			
		}
		
		System.out.println("Buscar o equipamento com id 1: " + repositorio.obterPorId(1));
		System.out.println("Buscar o equipamento com id 2: " + repositorio.obterPorId(2));
		System.out.println("Buscar o equipamento com id 3: " + repositorio.obterPorId(3));
		System.out.println("Buscar o equipamento com id 4: " + repositorio.obterPorId(4));
	}
}