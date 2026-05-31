package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TipoConta implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nome;
    private List<Permissao> permissoes;

    public TipoConta(String nome) {
        this.nome = nome;
        this.permissoes = new ArrayList<>();
    }

    public TipoConta(String nome, List<Permissao> permissoes) {
        this.nome = nome;
        this.permissoes = permissoes;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Permissao> getPermissoes() {
        return permissoes;
    }

    public void adicionarPermissao(Permissao permissao) {
        if (!this.permissoes.contains(permissao)) {
            this.permissoes.add(permissao);
        }
    }

    public void removerPermissao(Permissao permissao) {
        this.permissoes.remove(permissao);
    }
    
    @Override
    public String toString() {
        return "Conta: " + nome + " | Permissões: " + permissoes.size();
    }
}
