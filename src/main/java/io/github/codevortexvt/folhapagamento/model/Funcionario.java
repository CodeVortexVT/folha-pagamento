package io.github.codevortexvt.folhapagamento.model;

public class Funcionario {
    private static final int SEM_ID =0;

    private final int id;
    private String nome;
    private double salarioBruto;
    private double imposto;

    public Funcionario(String nome, double salarioBruto, double imposto){
        this(SEM_ID, nome, salarioBruto, imposto);
    }
    public Funcionario(int id, String nome, double salarioBruto, double imposto){
        if ( id < 0){
            throw new IllegalArgumentException("Id precisa ser um número inteiro.");
        } else if (nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        } else if (!Double.isFinite(salarioBruto) || salarioBruto < 0){
            throw new IllegalArgumentException("Salário precisa ser um valor positivo.");
        } else if (!Double.isFinite(imposto) || imposto < 0 || imposto > salarioBruto){
            throw new IllegalArgumentException("O valor do imposto precisa ser um valor positivo e inferior ao valor do salario bruto.");
        }

        this.id = id;
        this.nome = nome.trim();
        this.salarioBruto = salarioBruto;
        this.imposto = imposto;
    }

    public double salarioLiquido(){
        return salarioBruto - imposto;
    }

    public void aumentarSalario(double porcentagem){
        if (!Double.isFinite(porcentagem) || porcentagem <= 0){
            throw new IllegalArgumentException("O valor da porcentagem deve ser positivo.");
        }
        double novoSalario = salarioBruto + salarioBruto * porcentagem / 100;
        if (!Double.isFinite(novoSalario)){
            throw new IllegalArgumentException("Porcentagem grande demais.");
        }
        salarioBruto = novoSalario;
    }

    public double getSalarioBruto() {
        return salarioBruto;
    }

    public double getImposto(){
        return imposto;
    }

    public String getNome(){
        return nome;
    }

    public int getId(){
        return id;
    }

    @Override
    public String toString(){
        return "%s, R$ %.2f".formatted(nome,salarioLiquido());
    }
}