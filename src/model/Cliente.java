package model;

public class Cliente extends RegistroOficina {
    private final String nome;
    private final String cpf;
    private final String telefone;

    public Cliente(long id, String nome, String cpf, String telefone) {
        super(id);
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
    }

    public String getNome() { return nome; }

    public String getCpf() { return cpf; }

    public String getTelefone() { return telefone; }

    @Override
    public String exibirDados() {
        return "ID: " + getId()
                + "\nNome: " + nome
                + "\nCPF: " + cpf
                + "\nTelefone: " + telefone;
    }
}
