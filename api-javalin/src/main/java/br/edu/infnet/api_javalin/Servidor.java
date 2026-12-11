package br.edu.infnet.api_javalin;

import java.time.LocalDateTime;
import java.util.Map;

import br.edu.infnet.api_javalin.modelo.Equipamento;
import br.edu.infnet.api_javalin.modelo.NovoEquipamento;
import br.edu.infnet.api_javalin.repositorio.EquipamentoRepositorio;
import io.javalin.Javalin;

public class Servidor {

	public static Javalin criar() {
		
		EquipamentoRepositorio repositorio = new EquipamentoRepositorio();
		
		return Javalin.create(config -> {

			config.routes.get("/hello", ctx -> {
				
				ctx.result("Hello, Javalin!");
				
			});
			
			config.routes.get("/status", ctx -> {
				
				String agora = LocalDateTime.now().toString();

				Map<String, String> mapa = Map.of("status", "ok", "timestamp", agora);

				ctx.json(mapa);				
			});
			
			config.routes.post("/eco", ctx -> {
				
				String agora = LocalDateTime.now().toString();

				Map<?, ?> dados = ctx.bodyAsClass(Map.class);
				
				String msg = (String)dados.get("msg") + " - " + agora;

				Map<String, String> mapa = Map.of("mensagem", msg);
				
				ctx.json(mapa);
			});
			
			config.routes.get("/ola/{nome}", ctx -> {
				
				String oNome = ctx.pathParam("nome");
				
				String msg = "Olá, " + oNome+ ". Tenha uma boa noite!";
				
				Map<String, String> mapa = Map.of("mensagem", msg);

				ctx.json(mapa);
			});
			
			config.routes.post("/equipamentos", ctx -> {
				
				NovoEquipamento novo = ctx.bodyAsClass(NovoEquipamento.class);

				if(novo.nome() == null || novo.nome().isBlank() || novo.tipo() == null || novo.tipo().isBlank() || novo.disponivel() == null) {
					Map<String, String> mapa = Map.of("erro", "Informe o nome, o tipo e o disponível.");
					ctx.status(400).json(mapa);
					return;
				}
								
				Equipamento equipamento = repositorio.incluir(novo.nome().trim(), novo.tipo().trim(), novo.disponivel());

				ctx.header("Location", "/equipamentos/"+equipamento.id());
				
				ctx.status(201).json(equipamento);				
			});
			
			config.routes.get("/equipamentos", ctx -> {
				
				ctx.json(repositorio.obterLista());
			});
			
			config.routes.get("/equipamentos/{id}", ctx -> {
				
				int id = 0;

				Map<String, String> mapa = null;
				
				try {
					id = Integer.valueOf(ctx.pathParam("id"));

				} catch (NumberFormatException e) {
					mapa = Map.of("erro", "O ID deve ser um número inteiro.");
					ctx.status(400).json(mapa);
					
					return;
				}
				
				Equipamento equipamento = repositorio.obterPorId(id);
				
				if(equipamento == null) {
					mapa = Map.of("erro", "Equipamentos não encontrado..");
					ctx.status(404).json(mapa);
					
					return;
				}
						
				ctx.json(equipamento);
			});
		});
	}
}