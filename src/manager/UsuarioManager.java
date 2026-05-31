package manager;

import model.CollabixDatabase;
import model.TipoConta;
import model.Usuario;

import java.util.List;

public class UsuarioManager {
    private CollabixDatabase db;

    public UsuarioManager(CollabixDatabase db) {
        this.db = db;
    }

    public boolean isCpfCadastrado(String cpf, Usuario usuarioIgnorar) {
        if (cpf == null) return false;
        String cleanCpf = cpf.replaceAll("\\D", "");
        for (Usuario u : db.getUsuarios()) {
            if (u == usuarioIgnorar) continue;
            String cleanU = u.getCpf().replaceAll("\\D", "");
            if (cleanU.equals(cleanCpf)) {
                return true;
            }
        }
        return false;
    }

    public boolean isLoginCadastrado(String login, Usuario usuarioIgnorar) {
        if (login == null) return false;
        String cleanLogin = login.trim();
        for (Usuario u : db.getUsuarios()) {
            if (u == usuarioIgnorar) continue;
            if (u.getLogin().equalsIgnoreCase(cleanLogin)) {
                return true;
            }
        }
        return false;
    }

    public void adicionarUsuario(Usuario usuario) throws Exception {
        if (isCpfCadastrado(usuario.getCpf(), null)) {
            throw new Exception("Erro: Contas unitárias apenas! O CPF " + usuario.getCpf() + " já está registrado.");
        }
        if (isLoginCadastrado(usuario.getLogin(), null)) {
            throw new Exception("Erro: O Login " + usuario.getLogin() + " já existe. Tente outro.");
        }
        db.getUsuarios().add(usuario);
    }

    public List<Usuario> listarUsuarios() {
        return db.getUsuarios();
    }

    public void registrarTipoContaCustomizado(TipoConta tipoConta) {
        db.getTiposConta().add(tipoConta);
    }

    public List<TipoConta> listarTiposConta() {
        return db.getTiposConta();
    }

    public void removerUsuario(Usuario usuario) {
        if (usuario == null) return;
        db.getUsuarios().remove(usuario);
    }
}
}
