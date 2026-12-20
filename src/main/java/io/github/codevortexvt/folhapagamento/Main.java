package io.github.codevortexvt.folhapagamento;


import io.github.codevortexvt.folhapagamento.model.Funcionario;
import io.github.codevortexvt.folhapagamento.model.FuncionarioNaoEncontradoException;
import io.github.codevortexvt.folhapagamento.repository.FuncionarioRepository;
import io.github.codevortexvt.folhapagamento.service.FolhaPagamentoService;

import java.sql.SQLException;
import java.util.List;

public class Main {

    private static final String MENU = """
            =========FOLHA DE PAGAMENTO=========
            1 - Cadastrar funcionário
            2 - Listar funcionários
            3 - Aumentar salário
            4 - Total da folha (salários líquidos)
            5 - Excluir funcionário
            0 - Sair
            """;

    private final FolhaPagamentoService folha = new FolhaPagamentoService(new FuncionarioRepository("folha.db"));

    private int lerInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(IO.readln(prompt).trim());
            } catch (NumberFormatException e) {
                IO.println("Digite um número inteiro.");
            }
        }
    }

    private double lerDouble(String prompt) {
        while(true){
            try {
                return Double.parseDouble(IO.readln(prompt).trim().replace(",","."));
            } catch (NumberFormatException e) {
                IO.println("Digite um número, por exemplo 6000,00.");
            }
        }
    }
    private void cadastrar() throws SQLException {
        String nome = IO.readln("NOME: ").trim();
        double salarioBruto = lerDouble("SALÁRIO BRUTO R$: ");
        double imposto = lerDouble("IMPOSTO R$: ");
        Funcionario funcionario = folha.cadastrar(nome, salarioBruto, imposto);
        IO.println("\nFUNCIONÁRIO: " + funcionario + " (id " + funcionario.getId() + ")");
    }

    private void listar() throws SQLException{
        List <Funcionario> funcionarios = folha.listar();
        if (funcionarios.isEmpty()) {
            IO.println("Nenhum funcionário cadastrado.");
            return;
        }
        for (Funcionario funcionario : funcionarios) {
            IO.println(funcionario.getId() + " - " + funcionario);
        }
    }

    private void aumentarSalario() throws SQLException {
        int id = lerInt("Id do funcionário: ");
        IO.println("FUNCIONÁRIO: " + folha.buscar(id));
        double porcentagem = lerDouble("Qual percentual para aumentar o salário? ");
        Funcionario atualizado = folha.aplicarAumento(id, porcentagem);
        IO.println("\nDados atualizados: " + atualizado);
    }

    private void deletarFuncionario() throws SQLException{
        int id = lerInt("Id do funcionário: ");
        IO.println("FUNCIONÁRIO: " + folha.buscar(id));
        String escolha = IO.readln("Tem certeza que deseja deletar o Funcionário abaixo?(sim/nao)\n".trim());
        if (escolha.equalsIgnoreCase("sim")){
            Funcionario excluido = folha.deletarFuncionario(id);
            IO.println("\nFuncionário " + excluido.getNome() + "excluido");
        } else if (escolha.equalsIgnoreCase("nao")){
            IO.println("Operação Cancelada. Retornando ao menu inicial.");
        } else{
            IO.println("Opção não válida. Retornando ao menu inicial.");
        }
    }

    void main(){
        try {
            folha.iniciar();
        } catch (SQLException e) {
            IO.println("Não foi possível abrir o banco de dados: " + e.getMessage());
            return;
        }

        while (true) {
            IO.println(MENU);
            int opcao = lerInt("Opção: ");
            if (opcao == 0){
                break;
            }
            try {
                switch (opcao){
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> aumentarSalario();
                    case 4 -> IO.println("Total líquido da folha: R$ %.2f".formatted(folha.totalFolhaLiquida()));
                    case 5 -> deletarFuncionario();
                    default -> IO.println("Opção inválida.");
                }
            } catch (FuncionarioNaoEncontradoException | IllegalArgumentException e) {
                IO.println(e.getMessage());
            } catch (SQLException e) {
                IO.println("Erro no banco de dados: " + e.getMessage());
            }
        }
    }

}
