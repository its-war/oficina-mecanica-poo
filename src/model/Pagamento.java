package model;

import java.math.BigDecimal;
import java.util.Locale;

public class Pagamento extends RegistroOficina {
    private final BigDecimal valor;
    private final String formaPagamento;
    private final Servico servico;

    public Pagamento(long id, BigDecimal valor, String formaPagamento, Servico servico) {
        super(id);
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.servico = servico;
    }

    public BigDecimal getValor() { return valor; }

    public String getFormaPagamento() { return formaPagamento; }

    public Servico getServico() { return servico; }

    @Override
    public String exibirDados() {
        return "ID: " + getId()
                + String.format(Locale.forLanguageTag("pt-BR"), "\nValor pago: R$ %.2f", valor)
                + "\nForma de pagamento: " + formaPagamento
                + "\nServiço: " + servico.getDescricao() + " (ID " + servico.getId() + ")";
    }
}
