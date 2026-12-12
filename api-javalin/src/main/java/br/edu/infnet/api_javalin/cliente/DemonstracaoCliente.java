package br.edu.infnet.api_javalin.cliente;

public class DemonstracaoCliente {

	public static void main(String[] args) {
		
		// 1 - INCLUSÃO
		RespostaHttp cadastro = EquipamentoService.incluir();
		if(cadastro == null || cadastro.status() != 201) {
			System.err.println("Falha no cadastramento.");
			return;
		}
		Integer id = EquipamentoService.extrairID(cadastro.location());
		if(id == null) {
			System.err.println("O identificador não foi encontrado.");
			return;
		}
		
		// 2 - RECUPERAR INDIVIDUALMENTE POR ID
		RespostaHttp consulta = EquipamentoService.obterPorId(id);
		if(consulta == null || consulta.status() != 200) {
			System.err.println("Falha na consulta por ID " + id);
			return;
		}
		
		// 3 - RECUPERAR UMA LISTAGEM
		
		RespostaHttp listagem = EquipamentoService.obterLista();
		if(listagem == null || listagem.status() != 200) {
			System.err.println("Falha na listagem");
			return;
		}
	}
}