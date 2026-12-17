package io.github.codevortexvt.folhapagamento.model;

public class FuncionarioNaoEncontradoException extends RuntimeException{

    public FuncionarioNaoEncontradoException(int id){
        super("Funcionário com id " + id + " não encontrado.");
    }
}