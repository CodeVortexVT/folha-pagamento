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
}
