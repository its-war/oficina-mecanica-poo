package model;

// Classe base que guarda o ID compartilhado pelos quatro tipos de cadastro.
public abstract class RegistroOficina implements Exibivel {
    private final long id;

    protected RegistroOficina(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
