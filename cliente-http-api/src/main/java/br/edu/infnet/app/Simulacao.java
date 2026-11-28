package br.edu.infnet.app;

public class Simulacao {

    public static void main(String[] args) {

        EquipamentoService.listarEquipamentos();

        EquipamentoService.consultarEquipamento(1);

        EquipamentoService.consultarEquipamento(10);

        EquipamentoService.filtrarEquipamentos("monitor", 2);

        EquipamentoService.cadastrarEquipamento();

        EquipamentoService.filtrarEquipamentos("impressora", 2);
        
        EquipamentoService.filtrarEquipamentos("computador", 2);
        
        EquipamentoService.atualizarComPost(1);
        
        EquipamentoService.atualizarComPut(1);
        
        EquipamentoService.filtrarEquipamentos("computador", 2);
        
        EquipamentoService.consultarEquipamento(3);//200
        
        EquipamentoService.excluirEquipamento(3);//204
        
        EquipamentoService.consultarEquipamento(3);//404

        EquipamentoService.consultarEquipamento(2);//200
        
        EquipamentoService.excluirEquipamento(2);//403
        
        EquipamentoService.consultarEquipamento(2);//200
        
        EquipamentoService.demonstrarMetodoNaoPermitido();
        
        EquipamentoService.consultarOpcoes();
        
        EquipamentoService.consultarOpcoes(1);
 
        EquipamentoService.consultarOpcoes("computador", 2);
    }

}
