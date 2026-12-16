package controller;

import dao.OficinaDAO;
import model.Cliente;
import model.Pagamento;
import model.Servico;
import model.Veiculo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;

public class SistemaOficina {
    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("99999999.99");
    private final OficinaDAO oficinaDAO;

    public SistemaOficina(Connection conexao) {
        this.oficinaDAO = new OficinaDAO(conexao);
    }

    public void salvarCliente(String nome, String cpf, String telefone) throws SQLException {
        oficinaDAO.salvarCliente(criarCliente(0, nome, cpf, telefone));
    }

    public ArrayList<Cliente> listarClientes() throws SQLException {
        return oficinaDAO.listarClientes();
    }

    public void editarCliente(long id, String nome, String cpf, String telefone) throws SQLException {
        verificarAlteracao(oficinaDAO.editarCliente(criarCliente(id, nome, cpf, telefone)), "Cliente", id);
    }

    public void excluirCliente(long id) throws SQLException {
        verificarAlteracao(oficinaDAO.excluirCliente(id), "Cliente", id);
    }

    public void salvarVeiculo(String marca, String modelo, String placa, int ano, long idCliente) throws SQLException {
        oficinaDAO.salvarVeiculo(criarVeiculo(0, marca, modelo, placa, ano, idCliente));
    }

    public ArrayList<Veiculo> listarVeiculos() throws SQLException {
        return oficinaDAO.listarVeiculos();
    }

    public void editarVeiculo(long id, String marca, String modelo, String placa, int ano, long idCliente)
            throws SQLException {
        Veiculo veiculo = criarVeiculo(id, marca, modelo, placa, ano, idCliente);
        verificarAlteracao(oficinaDAO.editarVeiculo(veiculo), "Veículo", id);
    }

    public void excluirVeiculo(long id) throws SQLException {
        verificarAlteracao(oficinaDAO.excluirVeiculo(id), "Veículo", id);
    }

    public void salvarServico(String descricao, BigDecimal valor, long idVeiculo) throws SQLException {
        oficinaDAO.salvarServico(criarServico(0, descricao, valor, idVeiculo));
    }

    public ArrayList<Servico> listarServicos() throws SQLException {
        return oficinaDAO.listarServicos();
    }

    public void editarServico(long id, String descricao, BigDecimal valor, long idVeiculo) throws SQLException {
        Servico servico = criarServico(id, descricao, valor, idVeiculo);
        verificarAlteracao(oficinaDAO.editarServico(servico), "Serviço", id);
    }

    public void excluirServico(long id) throws SQLException {
        verificarAlteracao(oficinaDAO.excluirServico(id), "Serviço", id);
    }

    public void salvarPagamento(BigDecimal valor, String formaPagamento, long idServico) throws SQLException {
        oficinaDAO.salvarPagamento(criarPagamento(0, valor, formaPagamento, idServico));
    }

    public ArrayList<Pagamento> listarPagamentos() throws SQLException {
        return oficinaDAO.listarPagamentos();
    }

    public void editarPagamento(long id, BigDecimal valor, String formaPagamento, long idServico) throws SQLException {
        Pagamento pagamento = criarPagamento(id, valor, formaPagamento, idServico);
        verificarAlteracao(oficinaDAO.editarPagamento(pagamento), "Pagamento", id);
    }

    public void excluirPagamento(long id) throws SQLException {
        verificarAlteracao(oficinaDAO.excluirPagamento(id), "Pagamento", id);
    }

    private Cliente criarCliente(long id, String nome, String cpf, String telefone) {
        cpf = cpf.strip();
        if (!cpf.matches("[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}")) {
            throw new IllegalArgumentException("Informe o CPF com 11 dígitos, com ou sem pontuação.");
        }
        return new Cliente(id, textoObrigatorio(nome, "Nome"), cpf.replaceAll("[.-]", ""),
                textoObrigatorio(telefone, "Telefone"));
    }

    private Veiculo criarVeiculo(long id, String marca, String modelo, String placa, int ano, long idCliente)
            throws SQLException {
        placa = placa.strip().toUpperCase(Locale.ROOT);
        if (!placa.matches("[A-Z]{3}-?([0-9]{4}|[0-9][A-Z][0-9]{2})")) {
            throw new IllegalArgumentException("Informe uma placa no formato ABC1234 ou ABC1D23.");
        }
        if (ano < 1000 || ano > 9999) {
            throw new IllegalArgumentException("Informe um ano com quatro dígitos.");
        }

        return new Veiculo(id, textoObrigatorio(marca, "Marca"), textoObrigatorio(modelo, "Modelo"),
                placa.replace("-", ""), ano, oficinaDAO.buscarCliente(idCliente));
    }

    private Servico criarServico(long id, String descricao, BigDecimal valor, long idVeiculo) throws SQLException {
        return new Servico(id, textoObrigatorio(descricao, "Descrição"), validarValor(valor),
                oficinaDAO.buscarVeiculo(idVeiculo));
    }

    private Pagamento criarPagamento(long id, BigDecimal valor, String formaPagamento, long idServico)
            throws SQLException {
        return new Pagamento(id, validarValor(valor), textoObrigatorio(formaPagamento, "Forma de pagamento"),
                oficinaDAO.buscarServico(idServico));
    }

    private String textoObrigatorio(String texto, String campo) {
        if (texto.isBlank()) {
            throw new IllegalArgumentException(campo + " é um campo obrigatório.");
        }
        return texto.strip();
    }

    private BigDecimal validarValor(BigDecimal valor) {
        if (valor.signum() <= 0 || valor.scale() > 2 || valor.compareTo(VALOR_MAXIMO) > 0) {
            throw new IllegalArgumentException("Informe um valor positivo de até R$ 99999999,99 com até duas casas decimais.");
        }
        return valor;
    }

    private void verificarAlteracao(boolean alterou, String tipo, long id) {
        if (!alterou) {
            throw new IllegalArgumentException(tipo + " com ID " + id + " não encontrado.");
        }
    }
}
