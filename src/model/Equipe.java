package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Equipe implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nome;
    private String descricao;
    private List<Usuario> membros;

    public Equipe(String nome, String descricao) {
        setNome(nome);
        setDescricao(descricao);
        this.membros = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Nome da equipe não pode ser vazio.");
        }
        if (nome.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Erro: Nome da equipe não pode conter números.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Descrição da equipe não pode ser vazia.");
        }
        this.descricao = descricao.trim();
    }

    public List<Usuario> getMembros() {
        return membros;
    }

    public void adicionarMembro(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Erro: Usuário a adicionar não pode ser nulo.");
        }
        if (!this.membros.contains(usuario)) {
            this.membros.add(usuario);
        }
    }

    public void removerMembro(Usuario usuario) {
        this.membros.remove(usuario);
    }

    @Override
    public String toString() {
        return "Equipe: " + nome + " | Membros: " + membros.size();
    }
}
