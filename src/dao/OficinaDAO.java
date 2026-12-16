package dao;

import model.Cliente;
import model.Pagamento;
import model.Servico;
import model.Veiculo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class OficinaDAO {
    // Os JOINs trazem os dados necessários para montar os objetos relacionados.
    private static final String COM_CLIENTE = " JOIN clientes USING (id_cliente)";
    private static final String COM_VEICULO = " JOIN veiculos USING (id_veiculo)" + COM_CLIENTE;
    private static final String COM_SERVICO = " JOIN servicos USING (id_servico)" + COM_VEICULO;

    private static final String CONSULTA_CLIENTES = "SELECT * FROM clientes";
    private static final String CONSULTA_VEICULOS = "SELECT * FROM veiculos" + COM_CLIENTE;
    private static final String CONSULTA_SERVICOS = "SELECT * FROM servicos" + COM_VEICULO;
    private static final String CONSULTA_PAGAMENTOS = "SELECT * FROM pagamentos" + COM_SERVICO;

    private final Connection conexao;

    public OficinaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void salvarCliente(Cliente cliente) throws SQLException {
        // O MySQL gera o ID com AUTO_INCREMENT.
        alterar("INSERT INTO clientes (nome, cpf, telefone) VALUES (?, ?, ?)",
                cliente.getNome(), cliente.getCpf(), cliente.getTelefone());
    }

    public ArrayList<Cliente> listarClientes() throws SQLException {
        return consultar(CONSULTA_CLIENTES + " ORDER BY id_cliente", this::lerCliente);
    }

    public Cliente buscarCliente(long id) throws SQLException {
        return buscar(CONSULTA_CLIENTES + " WHERE id_cliente = ?", this::lerCliente, id, "Cliente");
    }

    public boolean editarCliente(Cliente cliente) throws SQLException {
        return alterar("UPDATE clientes SET nome = ?, cpf = ?, telefone = ? WHERE id_cliente = ?",
                cliente.getNome(), cliente.getCpf(), cliente.getTelefone(), cliente.getId());
    }

    public boolean excluirCliente(long id) throws SQLException {
        return alterar("DELETE FROM clientes WHERE id_cliente = ?", id);
    }

    public void salvarVeiculo(Veiculo veiculo) throws SQLException {
        alterar("INSERT INTO veiculos (marca, modelo, placa, ano, id_cliente) VALUES (?, ?, ?, ?, ?)",
                veiculo.getMarca(), veiculo.getModelo(), veiculo.getPlaca(), veiculo.getAno(),
                veiculo.getCliente().getId());
    }

    public ArrayList<Veiculo> listarVeiculos() throws SQLException {
        return consultar(CONSULTA_VEICULOS + " ORDER BY id_veiculo", this::lerVeiculo);
    }

    public Veiculo buscarVeiculo(long id) throws SQLException {
        return buscar(CONSULTA_VEICULOS + " WHERE id_veiculo = ?", this::lerVeiculo, id, "Veículo");
    }

    public boolean editarVeiculo(Veiculo veiculo) throws SQLException {
        return alterar("""
                UPDATE veiculos SET marca = ?, modelo = ?, placa = ?, ano = ?, id_cliente = ?
                WHERE id_veiculo = ?
                """,
                veiculo.getMarca(), veiculo.getModelo(), veiculo.getPlaca(), veiculo.getAno(),
                veiculo.getCliente().getId(), veiculo.getId());
    }

    public boolean excluirVeiculo(long id) throws SQLException {
        return alterar("DELETE FROM veiculos WHERE id_veiculo = ?", id);
    }

    public void salvarServico(Servico servico) throws SQLException {
        alterar("INSERT INTO servicos (descricao, valor_cobrado, id_veiculo) VALUES (?, ?, ?)",
                servico.getDescricao(), servico.getValor(), servico.getVeiculo().getId());
    }

    public ArrayList<Servico> listarServicos() throws SQLException {
        return consultar(CONSULTA_SERVICOS + " ORDER BY id_servico", this::lerServico);
    }

    public Servico buscarServico(long id) throws SQLException {
        return buscar(CONSULTA_SERVICOS + " WHERE id_servico = ?", this::lerServico, id, "Serviço");
    }

    public boolean editarServico(Servico servico) throws SQLException {
        return alterar("UPDATE servicos SET descricao = ?, valor_cobrado = ?, id_veiculo = ? WHERE id_servico = ?",
                servico.getDescricao(), servico.getValor(), servico.getVeiculo().getId(), servico.getId());
    }

    public boolean excluirServico(long id) throws SQLException {
        return alterar("DELETE FROM servicos WHERE id_servico = ?", id);
    }

    public void salvarPagamento(Pagamento pagamento) throws SQLException {
        alterar("INSERT INTO pagamentos (valor_pago, forma_pagamento, id_servico) VALUES (?, ?, ?)",
                pagamento.getValor(), pagamento.getFormaPagamento(), pagamento.getServico().getId());
    }

    public ArrayList<Pagamento> listarPagamentos() throws SQLException {
        return consultar(CONSULTA_PAGAMENTOS + " ORDER BY id_pagamento", this::lerPagamento);
    }

    public boolean editarPagamento(Pagamento pagamento) throws SQLException {
        return alterar("""
                UPDATE pagamentos SET valor_pago = ?, forma_pagamento = ?, id_servico = ? WHERE id_pagamento = ?
                """,
                pagamento.getValor(), pagamento.getFormaPagamento(), pagamento.getServico().getId(),
                pagamento.getId());
    }

    public boolean excluirPagamento(long id) throws SQLException {
        return alterar("DELETE FROM pagamentos WHERE id_pagamento = ?", id);
    }

    private Cliente lerCliente(ResultSet linha) throws SQLException {
        return new Cliente(linha.getLong("id_cliente"), linha.getString("nome"),
                linha.getString("cpf"), linha.getString("telefone"));
    }

    private Veiculo lerVeiculo(ResultSet linha) throws SQLException {
        return new Veiculo(linha.getLong("id_veiculo"), linha.getString("marca"),
                linha.getString("modelo"), linha.getString("placa"), linha.getInt("ano"), lerCliente(linha));
    }

    private Servico lerServico(ResultSet linha) throws SQLException {
        BigDecimal valor = linha.getBigDecimal("valor_cobrado");
        return new Servico(linha.getLong("id_servico"), linha.getString("descricao"), valor, lerVeiculo(linha));
    }

    private Pagamento lerPagamento(ResultSet linha) throws SQLException {
        BigDecimal valor = linha.getBigDecimal("valor_pago");
        return new Pagamento(linha.getLong("id_pagamento"), valor, linha.getString("forma_pagamento"), lerServico(linha));
    }

    private boolean alterar(String sql, Object... parametros) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherParametros(comando, parametros);
            return comando.executeUpdate() > 0;
        } catch (SQLException erro) {
            throw traduzirRestricao(erro);
        }
    }

    private <T> ArrayList<T> consultar(String sql, LeitorRegistro<T> leitor, Object... parametros) throws SQLException {
        ArrayList<T> registros = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherParametros(comando, parametros);
            try (ResultSet linhas = comando.executeQuery()) {
                while (linhas.next()) {
                    registros.add(leitor.ler(linhas));
                }
            }
        }
        return registros;
    }

    private <T> T buscar(String sql, LeitorRegistro<T> leitor, long id, String tipo) throws SQLException {
        ArrayList<T> registros = consultar(sql, leitor, id);
        if (registros.isEmpty()) {
            throw new IllegalArgumentException(tipo + " com ID " + id + " não encontrado.");
        }
        return registros.get(0);
    }

    private void preencherParametros(PreparedStatement comando, Object[] parametros) throws SQLException {
        // Cada parâmetro preenche um ? do SQL. O JDBC começa a numeração em 1.
        for (int i = 0; i < parametros.length; i++) {
            comando.setObject(i + 1, parametros[i]);
        }
    }

    private IllegalArgumentException traduzirRestricao(SQLException erro) throws SQLException {
        // Códigos enviados pelo MySQL quando uma regra do banco impede a operação.
        String mensagem = switch (erro.getErrorCode()) {
            case 1062 -> erro.getMessage().contains("uq_clientes_cpf")
                    ? "Já existe um cliente com esse CPF."
                    : "Já existe um veículo com essa placa.";
            case 1406 -> "Um dos campos de texto excedeu o tamanho permitido.";
            case 1451 -> "Exclua primeiro os registros vinculados a este cadastro.";
            case 1452 -> "O cadastro vinculado não existe.";
            default -> throw erro;
        };
        return new IllegalArgumentException(mensagem, erro);
    }

    @FunctionalInterface
    private interface LeitorRegistro<T> {
        T ler(ResultSet linha) throws SQLException;
    }
}
