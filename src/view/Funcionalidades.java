package view;

import controller.SistemaOficina;
import model.Exibivel;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Funcionalidades {
    private final SistemaOficina sistema;
    private final Scanner scanner;

    public Funcionalidades(SistemaOficina sistema, Scanner scanner) {
        this.sistema = sistema;
        this.scanner = scanner;
    }

    public void iniciar() {
        try {
            while (true) {
                System.out.println("""

                        === Oficina Mecânica ===
                        1 - Clientes
                        2 - Veículos
                        3 - Serviços
                        4 - Pagamentos
                        0 - Sair""");
                switch (lerTexto("Opção")) {
                    case "1" -> abrirMenu("Clientes");
                    case "2" -> abrirMenu("Veículos");
                    case "3" -> abrirMenu("Serviços");
                    case "4" -> abrirMenu("Pagamentos");
                    case "0" -> {
                        System.out.println("Até logo!");
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            }
        } catch (NoSuchElementException erro) {
            System.out.println("\nEntrada encerrada. Até logo!");
        }
    }

    private void abrirMenu(String cadastro) {
        while (true) {
            System.out.println("\n=== " + cadastro + " ===");
            System.out.println("""
                    1 - Salvar
                    2 - Listar
                    3 - Editar
                    4 - Excluir
                    0 - Voltar""");

            try {
                switch (lerTexto("Opção")) {
                    case "1" -> preencherCadastro(cadastro, false);
                    case "2" -> listarCadastro(cadastro);
                    case "3" -> preencherCadastro(cadastro, true);
                    case "4" -> excluirCadastro(cadastro);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException erro) {
                System.out.println("Erro: " + erro.getMessage());
            } catch (SQLException erro) {
                System.out.println("Erro no banco de dados. Confira a conexão com o MySQL e tente novamente.");
            }
        }
    }

    private void preencherCadastro(String cadastro, boolean editar) throws SQLException {
        long id = editar ? lerId("ID do registro a editar") : 0;
        switch (cadastro) {
            case "Clientes" -> preencherCliente(id, editar);
            case "Veículos" -> preencherVeiculo(id, editar);
            case "Serviços" -> preencherServico(id, editar);
            case "Pagamentos" -> preencherPagamento(id, editar);
        }
        System.out.println(editar ? "Registro editado com sucesso." : "Registro salvo com sucesso.");
    }

    private void preencherCliente(long id, boolean editar) throws SQLException {
        String nome = lerTexto("Nome");
        String cpf = lerTexto("CPF");
        String telefone = lerTexto("Telefone");
        if (editar) {
            sistema.editarCliente(id, nome, cpf, telefone);
        } else {
            sistema.salvarCliente(nome, cpf, telefone);
        }
    }

    private void preencherVeiculo(long id, boolean editar) throws SQLException {
        String marca = lerTexto("Marca");
        String modelo = lerTexto("Modelo");
        String placa = lerTexto("Placa");
        int ano = lerAno();
        long idCliente = lerId("ID do cliente");
        if (editar) {
            sistema.editarVeiculo(id, marca, modelo, placa, ano, idCliente);
        } else {
            sistema.salvarVeiculo(marca, modelo, placa, ano, idCliente);
        }
    }

    private void preencherServico(long id, boolean editar) throws SQLException {
        String descricao = lerTexto("Descrição");
        BigDecimal valor = lerValor("Valor cobrado (R$)");
        long idVeiculo = lerId("ID do veículo");
        if (editar) {
            sistema.editarServico(id, descricao, valor, idVeiculo);
        } else {
            sistema.salvarServico(descricao, valor, idVeiculo);
        }
    }

    private void preencherPagamento(long id, boolean editar) throws SQLException {
        BigDecimal valor = lerValor("Valor pago (R$)");
        String formaPagamento = lerTexto("Forma de pagamento");
        long idServico = lerId("ID do serviço");
        if (editar) {
            sistema.editarPagamento(id, valor, formaPagamento, idServico);
        } else {
            sistema.salvarPagamento(valor, formaPagamento, idServico);
        }
    }

    private void listarCadastro(String cadastro) throws SQLException {
        List<? extends Exibivel> registros = switch (cadastro) {
            case "Clientes" -> sistema.listarClientes();
            case "Veículos" -> sistema.listarVeiculos();
            case "Serviços" -> sistema.listarServicos();
            case "Pagamentos" -> sistema.listarPagamentos();
            default -> throw new IllegalArgumentException("Cadastro inválido.");
        };

        if (registros.isEmpty()) {
            System.out.println("Nenhum registro cadastrado.");
            return;
        }
        // Cada tipo de cadastro fornece sua própria implementação de exibirDados().
        for (Exibivel registro : registros) {
            System.out.println();
            System.out.println(registro.exibirDados());
        }
    }

    private void excluirCadastro(String cadastro) throws SQLException {
        long id = lerId("ID do registro a excluir");
        if (!lerTexto("Confirma a exclusão? (s/N)").equalsIgnoreCase("s")) {
            System.out.println("Exclusão cancelada.");
            return;
        }
        switch (cadastro) {
            case "Clientes" -> sistema.excluirCliente(id);
            case "Veículos" -> sistema.excluirVeiculo(id);
            case "Serviços" -> sistema.excluirServico(id);
            case "Pagamentos" -> sistema.excluirPagamento(id);
        }
        System.out.println("Registro excluído com sucesso.");
    }

    private String lerTexto(String campo) {
        System.out.print(campo + ": ");
        return scanner.nextLine().strip();
    }

    private long lerId(String campo) {
        try {
            long id = Long.parseLong(lerTexto(campo));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Informe um ID inteiro positivo.", erro);
        }
        throw new IllegalArgumentException("Informe um ID inteiro positivo.");
    }

    private int lerAno() {
        String ano = lerTexto("Ano");
        if (!ano.matches("[1-9][0-9]{3}")) {
            throw new IllegalArgumentException("Informe um ano com quatro dígitos.");
        }
        return Integer.parseInt(ano);
    }

    private BigDecimal lerValor(String campo) {
        String valor = lerTexto(campo);
        if (!valor.matches("[0-9]+([,.][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Informe um valor monetário como 150,00.");
        }
        return new BigDecimal(valor.replace(',', '.'));
    }
}
