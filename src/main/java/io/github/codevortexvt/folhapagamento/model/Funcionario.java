package io.github.codevortexvt.folhapagamento.model;

public class Funcionario {
    private final int id;
    private String nome;
    private double salario;
    private double imposto;

    public Funcionario(int id, String nome, double salario, double imposto){
        if ( id <= 0){
            throw new IllegalArgumentException("Id precisa ser um número inteiro.");
        } else if (nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        } else if (!Double.isFinite(salario) || salario < 0){
            throw new IllegalArgumentException("Salário precisa ser um valor positivo.");
        } else if (!Double.isFinite(imposto) || imposto < 0 || imposto > 0.5){
            throw new IllegalArgumentException("O valor do imposto precisa ser um percentual positivo e inferior à 50%.");
        }

        this.id = id;
        this.nome = nome;
        this.salario = salario;
        this.imposto = imposto;
    }

    public double salarioLiquido(){
        return salario * (1 - imposto);
    }

    public void aumentarSalario(double porcentagem){
        if (!Double.isFinite(porcentagem) || porcentagem <= 0){
            throw new IllegalArgumentException("O valor da porcentagem deve ser positivo.");
        }
        salario += salario * porcentagem;
    }
}
