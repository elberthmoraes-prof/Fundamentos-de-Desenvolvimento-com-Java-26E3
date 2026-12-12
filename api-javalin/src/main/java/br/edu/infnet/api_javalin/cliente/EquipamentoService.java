package br.edu.infnet.api_javalin.cliente;

public class EquipamentoService {

	private static final String BASE_URL = "http://localhost:7000";

	private static final String EQUIPAMENTO_URL = BASE_URL + "/equipamentos";

	public static RespostaHttp incluir() {
		
		String json = """
					{
						"nome": "notebook",
						"tipo": "Computador",
						"disponivel": true
					}
				""";
		
		return ClienteHttp.executarRequisicao("POST", EQUIPAMENTO_URL, json);
	}
	
	public static RespostaHttp obterPorId(int id) {
		
		return ClienteHttp.executarRequisicao("GET", EQUIPAMENTO_URL + "/" + id, null);
	}

	public static RespostaHttp obterLista() {
		
		return ClienteHttp.executarRequisicao("GET", EQUIPAMENTO_URL, null);
	}
	
    public static Integer extrairID(String location){

    	if(location == null || !location.matches(".*/[0-9]+")) {
    		return null;
    	}
    	
    	int posicao = location.lastIndexOf('/');
    	
    	return Integer.parseInt(location.substring(posicao + 1));
    }
}