package io.github.codevortexvt.folhapagamento.service;

import io.github.codevortexvt.folhapagamento.model.Funcionario;
import io.github.codevortexvt.folhapagamento.model.FuncionarioNaoEncontradoException;
import io.github.codevortexvt.folhapagamento.repository.FuncionarioRepository;

import java.sql.SQLException;
import java.util.List;

public class FolhaPagamentoService {

    private final FuncionarioRepository repository;

    public FolhaPagamentoService(FuncionarioRepository repository) {
        this.repository = repository;
    }

    public void iniciar() throws SQLException{
        repository.criarTabela();
    }

    public Funcionario cadastrar(String nome, double salarioBruto, double imposto) throws SQLException {
        Funcionario novo = new Funcionario(nome, salarioBruto, imposto);
        return repository.inserir(novo);
    }

    public List<Funcionario> listar() throws SQLException{
        return repository.buscarTodos();
    }

    public Funcionario buscar(int id) throws SQLException{
        return repository.buscarPorId(id).orElseThrow(() -> new FuncionarioNaoEncontradoException(id));
    }

    public Funcionario aplicarAumento(int id, double porcentagem) throws SQLException{
        Funcionario funcionario = buscar(id);
        funcionario.aumentarSalario(porcentagem);
        repository.atualizar(funcionario);
        return funcionario;
    }
    public Funcionario deletarFuncionario(int id) throws SQLException{
        Funcionario funcionario = buscar(id);
        repository.deletar(funcionario);
        return funcionario;
    }
    public double totalFolhaLiquida() throws SQLException{
        double total = 0;
        for (Funcionario funcionario : repository.buscarTodos()){
            total += funcionario.salarioLiquido();
        }
        return total;
    }
}
