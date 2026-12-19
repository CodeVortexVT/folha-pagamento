package io.github.codevortexvt.folhapagamento.repository;

import io.github.codevortexvt.folhapagamento.model.Funcionario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FuncionarioRepository {

    private final String url;

    public FuncionarioRepository(String arquivo){
        this.url = "jdbc:sqlite:" + arquivo;
    }

    private Connection conectar() throws SQLException{
        return DriverManager.getConnection(url);
    }

    public void criarTabela() throws SQLException{
        String sql = """
                CREATE TABLE IF NOT EXISTS funcionario (
                    id INTEGER PRIMARY KEY,
                    nome TEXT NOT NULL,
                    salario_bruto REAL NOT NULL CHECK (salario_bruto >= 0),
                    imposto REAL NOT NULL CHECK (imposto >= 0)
                )
                """;
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public Funcionario inserir(Funcionario funcionario) throws SQLException {
        String sql = "INSERT INTO funcionario (nome, salario_bruto, imposto) VALUES (?,?,?)";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, funcionario.getNome());
            ps.setDouble(2, funcionario.getSalarioBruto());
            ps.setDouble(3, funcionario.getImposto());
            ps.executeUpdate();

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")){
                rs.next();
                return new Funcionario(rs.getInt(1), funcionario.getNome(),
                        funcionario.getSalarioBruto(), funcionario.getImposto());
            }
        }
    }

    public void atualizar(Funcionario funcionario) throws SQLException {
        if (funcionario.getId() <=0) {
            throw new IllegalArgumentException("Este funcionário ainda não foi salvo no banco.");
        }
        String sql = "UPDATE funcionario SET nome = ?, salario_bruto = ?, imposto = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, funcionario.getNome());
            ps.setDouble(2, funcionario.getSalarioBruto());
            ps.setDouble(3, funcionario.getImposto());
            ps.setInt(4, funcionario.getId());
            ps.executeUpdate();
        }
    }

    public List<Funcionario> buscarTodos() throws SQLException {
        String sql = "SELECT id, nome, salario_bruto, imposto FROM funcionario ORDER BY id";
        List<Funcionario> funcionarios = new ArrayList<>();
        try(Connection conn = conectar();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)){
            while (rs.next()) {
                funcionarios.add(lerLinha(rs));
            }
        }
        return funcionarios;
    }

    public Optional<Funcionario> buscarPorId(int id) throws SQLException{
        String sql = "SELECT id, nome, salario_bruto, imposto FROM funcionario WHERE id =?";
        try(Connection conn = conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try(ResultSet rs = ps.executeQuery()){
                return rs.next() ? Optional.of(lerLinha(rs)) : Optional.empty();
            }
        }

    }

    private Funcionario lerLinha(ResultSet rs) throws SQLException{
        return new Funcionario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getDouble("salario_bruto"),
                rs.getDouble("imposto")
        );
    }

}
