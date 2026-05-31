package manager;

import model.CollabixDatabase;
import model.Equipe;

import java.util.List;

public class EquipeManager {
    private CollabixDatabase db;

    public EquipeManager(CollabixDatabase db) {
        this.db = db;
    }

    public boolean isNomeEquipeCadastrado(String nome, Equipe equipeIgnorar) {
        if (nome == null) return false;
        String cleanNome = nome.trim();
        for (Equipe e : db.getEquipes()) {
            if (e == equipeIgnorar) continue;
            if (e.getNome().equalsIgnoreCase(cleanNome)) {
                return true;
            }
        }
        return false;
    }

    public void adicionarEquipe(Equipe equipe) throws Exception {
        if (isNomeEquipeCadastrado(equipe.getNome(), null)) {
            throw new Exception("Já existe uma equipe com este nome.");
        }
        db.getEquipes().add(equipe);
    }

    public List<Equipe> listarEquipes() {
        return db.getEquipes();
    }
}
