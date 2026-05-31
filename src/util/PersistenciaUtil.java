package util;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PersistenciaUtil {

    private static final String DATA_FILE = "collabix_dados.data";
    private static final String BACKUP_DIR = "versoes/";

    @SuppressWarnings("unchecked")
    public static Object carregarDados() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar dados: " + e.getMessage());
            return null;
        }
    }

    public static void salvarDados(Object data) {
        // Criar diretório de backup se não existir
        File backupDir = new File(BACKUP_DIR);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }

        salvarEmArquivo(new File(DATA_FILE), data);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        File backupFile = new File(BACKUP_DIR + "collabix_dados_" + timestamp + ".data");
        salvarEmArquivo(backupFile, data);
    }

    private static void salvarEmArquivo(File arquivo, Object data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("Erro ao salvar dados no arquivo " + arquivo.getName() + ": " + e.getMessage());
        }
    }
}
