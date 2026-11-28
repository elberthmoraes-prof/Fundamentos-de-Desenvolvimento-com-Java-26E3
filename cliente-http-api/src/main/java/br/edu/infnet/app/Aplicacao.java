package br.edu.infnet.app;

public class Aplicacao {

	public static void main(String[] args) {
    	System.out.println();
    	System.out.println("CRUD: INICIANDO O FLUXO");
    	
    	// 1. Gerar o código
    	String codigo = EquipamentoService.gerarCodigo();
    	if(codigo == null) {
    		System.out.println("Falha ao gerar o código.");
    		return;
    	}
    	
    	// 2. Cadastrar o equipamento
    	RespostaHttp cadastro = EquipamentoService.cadastrarEquipamento(codigo);
    	if(cadastro == null || cadastro.status() != 201) {
    		System.out.println("Falha ao cadastrar o equipamento.");
    		return;
    	}
    	
    	// 3. Recuperar o identificador gerado
		Integer id = EquipamentoService.extrairID(cadastro.location());
		if(id == null) {
    		System.out.println("ID não foi encontrado.");
			return;
		}
		
		// 4. Verificar a inclusão
		RespostaHttp verificacaoInclusao = EquipamentoService.consultarEquipamento(id);
		if (verificacaoInclusao == null || verificacaoInclusao.status() != 200) {
		    System.out.println("Falha: equipamento não encontrado após o cadastro.");
		    return;
		}
		
		// 5. Atualizar o equipamento
		RespostaHttp atualizacao = EquipamentoService.atualizarComPut(id, codigo);
		if(atualizacao == null || atualizacao.status() != 200) {
			System.out.println("Falha na atualização do equipamento.");
			return;
		}
		
		// 6. Verificar a atualização
		RespostaHttp verificacaoAtualizacao = EquipamentoService.consultarEquipamento(id);
		if (verificacaoAtualizacao == null || verificacaoAtualizacao.status() != 200) {
		    System.out.println("Falha: equipamento não encontrado após a atualização.");
		    return;
		}	
		if (!verificacaoAtualizacao.corpo().contains("\"nome\":\"Notebook atualizado\"")) {
		    System.out.println("Falha: o nome não foi atualizado.");
		    return;
		}

		// 7. Excluir o equipamento 
		RespostaHttp exclusao = EquipamentoService.excluirEquipamento(id);
		if(exclusao == null || exclusao.status() != 204) {
			System.out.println("Falha na exclusão do equipamento.");
			return;
		}
		
		// 8. Verificar a exclusão
		RespostaHttp verificacaoExclusao = EquipamentoService.consultarEquipamento(id);
		if (verificacaoExclusao == null || verificacaoExclusao.status() != 404) {
		    System.out.println("Falha: equipamento ainda pode estar disponível.");
		    return;
		}
		
		System.out.println();
    	System.out.println("CRUD: FLUXO CONCLUÍDO");		
	}
}