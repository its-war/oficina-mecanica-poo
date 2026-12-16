package model;

public class Veiculo extends RegistroOficina {
    private final String marca;
    private final String modelo;
    private final String placa;
    private final int ano;
    private final Cliente cliente;

    public Veiculo(long id, String marca, String modelo, String placa, int ano, Cliente cliente) {
        super(id);
        this.marca = marca;
        this.modelo = modelo;
        this.placa = placa;
        this.ano = ano;
        this.cliente = cliente;
    }

    public String getMarca() { return marca; }

    public String getModelo() { return modelo; }

    public String getPlaca() { return placa; }

    public int getAno() { return ano; }

    public Cliente getCliente() { return cliente; }

    @Override
    public String exibirDados() {
        return "ID: " + getId()
                + "\nMarca: " + marca
                + "\nModelo: " + modelo
                + "\nPlaca: " + placa
                + "\nAno: " + ano
                + "\nProprietário: " + cliente.getNome() + " (ID " + cliente.getId() + ")";
    }
}
