package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBD {
    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/oficina";

    public static Connection getConnection() throws SQLException {
        // Cada computador informa as credenciais pelas variáveis de ambiente.
        String url = System.getenv().getOrDefault("OFICINA_DB_URL", URL_PADRAO);
        String usuario = System.getenv("OFICINA_DB_USUARIO");
        String senha = System.getenv("OFICINA_DB_SENHA");
        if (usuario == null || usuario.isBlank() || senha == null) {
            throw new IllegalStateException("Configure as variáveis OFICINA_DB_USUARIO e OFICINA_DB_SENHA.");
        }

        Connection conexao = DriverManager.getConnection(url, usuario, senha);
        try {
            criarTabelas(conexao);
            return conexao;
        } catch (SQLException erro) {
            try {
                conexao.close();
            } catch (SQLException erroAoFechar) {
                erro.addSuppressed(erroAoFechar);
            }
            throw erro;
        }
    }

    private static void criarTabelas(Connection conexao) throws SQLException {
        try (Statement comando = conexao.createStatement()) {
            // A ordem importa porque cada chave estrangeira aponta para uma tabela já criada.
            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS clientes (
                        id_cliente BIGINT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(120) NOT NULL,
                        cpf CHAR(11) NOT NULL,
                        telefone VARCHAR(30) NOT NULL,
                        CONSTRAINT uq_clientes_cpf UNIQUE (cpf)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS veiculos (
                        id_veiculo BIGINT AUTO_INCREMENT PRIMARY KEY,
                        marca VARCHAR(80) NOT NULL,
                        modelo VARCHAR(80) NOT NULL,
                        placa CHAR(7) NOT NULL,
                        ano SMALLINT NOT NULL,
                        id_cliente BIGINT NOT NULL,
                        CONSTRAINT uq_veiculos_placa UNIQUE (placa),
                        FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS servicos (
                        id_servico BIGINT AUTO_INCREMENT PRIMARY KEY,
                        descricao TEXT NOT NULL,
                        valor_cobrado DECIMAL(10,2) NOT NULL,
                        id_veiculo BIGINT NOT NULL,
                        FOREIGN KEY (id_veiculo) REFERENCES veiculos(id_veiculo)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS pagamentos (
                        id_pagamento BIGINT AUTO_INCREMENT PRIMARY KEY,
                        valor_pago DECIMAL(10,2) NOT NULL,
                        forma_pagamento VARCHAR(60) NOT NULL,
                        id_servico BIGINT NOT NULL,
                        FOREIGN KEY (id_servico) REFERENCES servicos(id_servico)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
        }
    }
}
