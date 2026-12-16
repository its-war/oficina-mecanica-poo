package model;

import java.math.BigDecimal;
import java.util.Locale;

public class Servico extends RegistroOficina {
    private final String descricao;
    private final BigDecimal valor;
    private final Veiculo veiculo;

    public Servico(long id, String descricao, BigDecimal valor, Veiculo veiculo) {
        super(id);
        this.descricao = descricao;
        this.valor = valor;
        this.veiculo = veiculo;
    }

    public String getDescricao() { return descricao; }

    public BigDecimal getValor() { return valor; }

    public Veiculo getVeiculo() { return veiculo; }

    @Override
    public String exibirDados() {
        return "ID: " + getId()
                + "\nServiço: " + descricao
                + String.format(Locale.forLanguageTag("pt-BR"), "\nValor cobrado: R$ %.2f", valor)
                + "\nVeículo: " + veiculo.getPlaca() + " (ID " + veiculo.getId() + ")";
    }
}
