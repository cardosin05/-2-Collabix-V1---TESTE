package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CollabixDatabase implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Equipe> equipes = new ArrayList<>();
    private List<Projeto> projetos = new ArrayList<>();
    private List<TipoConta> tiposConta = new ArrayList<>(); 

    public List<Usuario> getUsuarios() { return usuarios; }
    public void setUsuarios(List<Usuario> usuarios) { this.usuarios = usuarios; }

    public List<Equipe> getEquipes() { return equipes; }
    public void setEquipes(List<Equipe> equipes) { this.equipes = equipes; }

    public List<Projeto> getProjetos() { return projetos; }
    public void setProjetos(List<Projeto> projetos) { this.projetos = projetos; }

    public List<TipoConta> getTiposConta() { return tiposConta; }
    public void setTiposConta(List<TipoConta> tiposConta) { this.tiposConta = tiposConta; }
}
