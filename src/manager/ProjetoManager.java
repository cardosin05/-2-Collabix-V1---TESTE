package manager;

import model.CollabixDatabase;
import model.Projeto;

import java.util.List;

public class ProjetoManager {
    private CollabixDatabase db;

    public ProjetoManager(CollabixDatabase db) {
        this.db = db;
    }

    public boolean isNomeProjetoCadastrado(String nome, Projeto projetoIgnorar) {
        if (nome == null) return false;
        String cleanNome = nome.trim();
        for (Projeto p : db.getProjetos()) {
            if (p == projetoIgnorar) continue;
            if (p.getNome().equalsIgnoreCase(cleanNome)) {
                return true;
            }
        }
        return false;
    }

    public void adicionarProjeto(Projeto projeto) throws Exception {
        if (isNomeProjetoCadastrado(projeto.getNome(), null)) {
            throw new Exception("Já existe um projeto com este nome.");
        }
        db.getProjetos().add(projeto);
    }

    public List<Projeto> listarProjetos() {
        return db.getProjetos();
    }
}
