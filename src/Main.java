import manager.EquipeManager;
import manager.ProjetoManager;
import manager.UsuarioManager;
import model.CollabixDatabase;
import util.PersistenciaUtil;
import view.Menu;

public class Main {
    public static void main(String[] args) {
        System.out.println("Iniciando Collabix V1...");

        CollabixDatabase db = (CollabixDatabase) PersistenciaUtil.carregarDados();
        if (db == null) {
            db = new CollabixDatabase();
            System.out.println("Nenhum banco de dados local encontrado. Iniciando um novo.");
        } else {
            System.out.println("Banco de dados local carregado com sucesso!");
        }

        UsuarioManager usuarioManager = new UsuarioManager(db);
        EquipeManager equipeManager = new EquipeManager(db);
        ProjetoManager projetoManager = new ProjetoManager(db);

        Menu menu = new Menu(usuarioManager, equipeManager, projetoManager, db);
        menu.iniciar();
    }
}
