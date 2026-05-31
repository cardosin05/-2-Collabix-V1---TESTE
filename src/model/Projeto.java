package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Projeto implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nome;
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate dataTerminoPrevista;
    private StatusProjeto status;
    private List<Usuario> gerentes;
    private List<Equipe> equipesAlocadas;

    public Projeto(String nome, String descricao, LocalDate dataInicio, LocalDate dataTerminoPrevista, StatusProjeto status) {
        setNome(nome);
        setDescricao(descricao);
        setDataInicio(dataInicio);
        setDataTerminoPrevista(dataTerminoPrevista);
        setStatus(status);
        this.gerentes = new ArrayList<>();
        this.equipesAlocadas = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Nome do projeto não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Descrição/objetivo do projeto não pode ser vazia.");
        }
        this.descricao = descricao.trim();
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        if (dataInicio == null) {
            throw new IllegalArgumentException("Erro: Data de início não pode ser nula.");
        }
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataTerminoPrevista() {
        return dataTerminoPrevista;
    }

    public void setDataTerminoPrevista(LocalDate dataTerminoPrevista) {
        if (dataTerminoPrevista == null) {
            throw new IllegalArgumentException("Erro: Data de término prevista não pode ser nula.");
        }
        this.dataTerminoPrevista = dataTerminoPrevista;
    }

    public StatusProjeto getStatus() {
        return status;
    }

    public void setStatus(StatusProjeto status) {
        if (status == null) {
            throw new IllegalArgumentException("Erro: Status do projeto não pode ser nulo.");
        }
        this.status = status;
    }

    public List<Usuario> getGerentes() {
        return gerentes;
    }

    public void adicionarGerente(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Erro: Gerente a adicionar não pode ser nulo.");
        }
        if (!this.gerentes.contains(usuario)) {
            this.gerentes.add(usuario);
        }
    }

    public void removerGerente(Usuario usuario) {
        this.gerentes.remove(usuario);
    }

    public List<Equipe> getEquipesAlocadas() {
        return equipesAlocadas;
    }

    public void adicionarEquipe(Equipe equipe) {
        if (equipe == null) {
            throw new IllegalArgumentException("Erro: Equipe a adicionar não pode ser nula.");
        }
        if (!this.equipesAlocadas.contains(equipe)) {
            this.equipesAlocadas.add(equipe);
        }
    }

    public void removerEquipe(Equipe equipe) {
        this.equipesAlocadas.remove(equipe);
    }

    @Override
    public String toString() {
        return "Projeto: " + nome + " | Status: " + status + " | Gerentes: " + gerentes.size() + " | Equipes: " + equipesAlocadas.size();
    }
}
