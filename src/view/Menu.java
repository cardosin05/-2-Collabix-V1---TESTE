package view;

import manager.EquipeManager;
import manager.ProjetoManager;
import manager.UsuarioManager;
import model.*;
import util.PersistenciaUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;

public class Menu {
    private UsuarioManager usuarioManager;
    private EquipeManager equipeManager;
    private ProjetoManager projetoManager;
    private CollabixDatabase db;
    private Scanner scanner;

    public Menu(UsuarioManager usuarioManager, EquipeManager equipeManager, ProjetoManager projetoManager,
            CollabixDatabase db) {
        this.usuarioManager = usuarioManager;
        this.equipeManager = equipeManager;
        this.projetoManager = projetoManager;
        this.db = db;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n=== COLLABIX V1 - GESTÃO DE PROJETOS E EQUIPES ===");
            System.out.println("1. Cadastrar Usuário");
            System.out.println("2. Criar Conta Customizada (Permissões)");
            System.out.println("3. Cadastrar Equipe");
            System.out.println("4. Cadastrar Projeto");
            System.out.println("5. Listar Usuários");
            System.out.println("6. Listar Equipes");
            System.out.println("7. Listar Projetos");
            System.out.println("8. Salvar no Banco (Fazer Backup)");
            System.out.println("9. Editar Usuário (Dados ou Permissões)");
            System.out.println("10. Editar Equipe");
            System.out.println("12. Excluir Usuário");
            System.out.println("0. Sair");

            opcao = lerInteiroNoIntervalo("Escolha uma opção: ", 0, 12);

            switch (opcao) {
                case 1:
                    cadastrarUsuario();
                    break;
                case 2:
                    criarContaCustomizada();
                    break;
                case 3:
                    cadastrarEquipe();
                    break;
                case 4:
                    cadastrarProjeto();
                    break;
                case 5:
                    listarUsuarios();
                    break;
                case 6:
                    listarEquipes();
                    break;
                case 7:
                    listarProjetos();
                    break;
                case 8:
                    salvarBanco();
                    break;
                case 9:
                    editarUsuario();
                    break;
                case 10:
                    editarEquipe();
                    break;
                case 11:
                    editarProjeto();
                    break;
                case 12:
                    excluirUsuario();
                    break;
                case 0:
                    salvarBanco();
                    System.out.println("Saindo do Collabix...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private void salvarBanco() {
        PersistenciaUtil.salvarDados(db);
        System.out.println("Dados salvos e versionados com sucesso!");
    }

    private TipoConta criarContaCustomizada() {
        System.out.println("\n--- Criar Conta Customizada ---");
        String nomeConta = lerTextoSemNumeros("Nome para essa Nova Conta/Cargo (Ex: 'Gerente Comercial'): ", 
                "O nome da conta/cargo não pode conter números.");

        List<Permissao> permEscolhidas = new ArrayList<>();
        System.out.println("Configurando as permissões da conta. Digite 'S' para habilitar ou 'N' para pular:");
        for (Permissao p : Permissao.values()) {
            if (lerConfirmacao("- Habilitar [" + p.name() + "]? (S/N): ")) {
                permEscolhidas.add(p);
            }
        }

        TipoConta tipoConta = new TipoConta(nomeConta, permEscolhidas);
        usuarioManager.registrarTipoContaCustomizado(tipoConta);
        System.out.println("Conta customizada salva no banco! Agora ela estará disponível ao criar usuários.");
        salvarBanco();
        return tipoConta;
    }

    private void cadastrarUsuario() {
        System.out.println("\n--- Cadastrar Usuário ---");
        String nome = lerNome("Nome Completo: ");
        
        String cpf;
        while (true) {
            cpf = lerCPF("CPF: ");
            if (usuarioManager.isCpfCadastrado(cpf, null)) {
                System.out.println("Erro: Este CPF já está registrado para outro usuário.");
            } else {
                break;
            }
        }

        String email = lerEmail("E-mail: ");
        String cargo = lerCargo("Cargo: ");
        
        String login;
        while (true) {
            login = lerTextoNaoVazio("Login: ");
            if (usuarioManager.isLoginCadastrado(login, null)) {
                System.out.println("Erro: Este login já está em uso. Escolha outro.");
            } else {
                break;
            }
        }

        String senha = lerSenha("Senha: ");
        String foto = lerTextoNaoVazio("Caminho da Foto de Perfil (Ex: C:/fotos/perfil.jpg): ");

        TipoConta tipoEscolhido = null;
        List<TipoConta> contas = usuarioManager.listarTiposConta();

        System.out.println("Deseja associar uma Conta que já existe (1) ou Criar uma Nova Customizada agora (2)?");
        int opConta = lerInteiroNoIntervalo("Sua opção: ", 1, 2);

        if (opConta == 2) {
            tipoEscolhido = criarContaCustomizada();
        } else {
            if (contas.isEmpty()) {
                System.out.println("Nenhum tipo de conta customizado salvo." +
                        " Criando uma CONTA PADRAO BÁSICA temporária para o usuário associar.");
                tipoEscolhido = new TipoConta("Padrao", new ArrayList<>());
            } else {
                System.out.println("Escolha um dos Tipos de Conta:");
                for (int i = 0; i < contas.size(); i++) {
                    System.out.println((i + 1) + " - " + contas.get(i).getNome());
                }
                int idConta = lerInteiroNoIntervalo("Sua opção: ", 1, contas.size());
                tipoEscolhido = contas.get(idConta - 1);
            }
        }

        Usuario u = new Usuario(nome, cpf, email, cargo, login, senha, foto, tipoEscolhido);
        try {
            usuarioManager.adicionarUsuario(u);
            System.out.println("Usuário cadastrado com sucesso!");
            salvarBanco();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void cadastrarEquipe() {
        System.out.println("\n--- Cadastrar Equipe ---");
        String nome;
        while (true) {
            nome = lerNomeEquipe("Nome da Equipe: ");
            if (equipeManager.isNomeEquipeCadastrado(nome, null)) {
                System.out.println("Erro: Já existe uma equipe com este nome.");
            } else {
                break;
            }
        }
        String desc = lerTextoNaoVazio("Descrição da Equipe: ");

        Equipe e = new Equipe(nome, desc);

        if (lerConfirmacao("Deseja adicionar membros agora? (S/N): ")) {
            List<Usuario> listU = usuarioManager.listarUsuarios();
            if (listU.isEmpty()) {
                System.out.println("Não há usuários cadastrados.");
            } else {
                boolean addMembros = true;
                while (addMembros) {
                    System.out.println("Usuários disponíveis:");
                    for (int i = 0; i < listU.size(); i++) {
                        System.out.println((i + 1) + " - " + listU.get(i).getNomeCompleto() + " ("
                                + listU.get(i).getLogin() + ")");
                    }
                    int opcaoU = lerInteiroNoIntervalo("Escolha o número do usuário (Ou 0 para parar): ", 0, listU.size());
                    if (opcaoU == 0) {
                        addMembros = false;
                    } else {
                        e.adicionarMembro(listU.get(opcaoU - 1));
                        System.out.println("Membro adicionado!");
                    }
                }
            }
        }

        try {
            equipeManager.adicionarEquipe(e);
            System.out.println("Equipe criada com sucesso!");
            salvarBanco();
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void cadastrarProjeto() {
        System.out.println("\n--- Cadastrar Projeto ---");
        String nome;
        while (true) {
            nome = lerTextoNaoVazio("Nome do Projeto: ");
            if (projetoManager.isNomeProjetoCadastrado(nome, null)) {
                System.out.println("Erro: Já existe um projeto com este nome.");
            } else {
                break;
            }
        }
        String desc = lerTextoNaoVazio("Descrição: ");

        LocalDate dataInicio = LocalDate.now(); // Padrão: hoje
        LocalDate dataTermino = LocalDate.now().plusDays(30);

        System.out.println("Selecione o Status Inicial: ");
        StatusProjeto[] statusArr = StatusProjeto.values();
        for (int i = 0; i < statusArr.length; i++) {
            System.out.println((i + 1) + " - " + statusArr[i].name());
        }
        int op = lerInteiroNoIntervalo("Sua opção: ", 1, statusArr.length);
        StatusProjeto statusP = statusArr[op - 1];

        Projeto p = new Projeto(nome, desc, dataInicio, dataTermino, statusP);

        // Adicionar Gerentes
        if (lerConfirmacao("Deseja associar gerentes a esse projeto? (S/N): ")) {
            List<Usuario> listU = usuarioManager.listarUsuarios();
            if (listU.isEmpty()) {
                System.out.println("Não há usuários cadastrados.");
            } else {
                boolean addGerentes = true;
                while (addGerentes) {
                    System.out.println("Usuários disponíveis para gerente:");
                    for (int i = 0; i < listU.size(); i++) {
                        System.out.println((i + 1) + " - " + listU.get(i).getNomeCompleto());
                    }
                    int opcaoU = lerInteiroNoIntervalo("Escolha o número do usuário pra ser gerente (Ou 0 para parar): ", 0, listU.size());
                    if (opcaoU == 0) {
                        addGerentes = false;
                    } else {
                        p.adicionarGerente(listU.get(opcaoU - 1));
                        System.out.println("Gerente associado!");
                    }
                }
            }
        }

        // Adicionar Equipes
        if (lerConfirmacao("Deseja associar equipes a esse projeto? (S/N): ")) {
            List<Equipe> listE = equipeManager.listarEquipes();
            if (listE.isEmpty()) {
                System.out.println("Não há equipes cadastradas.");
            } else {
                boolean addEquipes = true;
                while (addEquipes) {
                    System.out.println("Equipes disponíveis:");
                    for (int i = 0; i < listE.size(); i++) {
                        System.out.println((i + 1) + " - " + listE.get(i).getNome());
                    }
                    int opcaoE = lerInteiroNoIntervalo("Escolha o número da equipe (Ou 0 para parar): ", 0, listE.size());
                    if (opcaoE == 0) {
                        addEquipes = false;
                    } else {
                        p.adicionarEquipe(listE.get(opcaoE - 1));
                        System.out.println("Equipe associada ao projeto!");
                    }
                }
            }
        }

        try {
            projetoManager.adicionarProjeto(p);
            System.out.println("Projeto criado com sucesso!");
            salvarBanco();
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void listarUsuarios() {
        System.out.println("\n--- Lista de Usuários ---");
        List<Usuario> list = usuarioManager.listarUsuarios();
        if (list.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario u : list) {
            System.out.println(u);
            System.out.println("  - Foto Perfil: " + u.getFotoPerfilPath());
            System.out.println("  - Tipo Conta: " + u.getTipoConta().getNome());
        }
    }

    private void listarEquipes() {
        System.out.println("\n--- Lista de Equipes ---");
        List<Equipe> list = equipeManager.listarEquipes();
        if (list.isEmpty()) {
            System.out.println("Nenhuma equipe cadastrada.");
            return;
        }
        for (Equipe e : list) {
            System.out.println(e);
            System.out.print("  - Membros: ");
            for (Usuario u : e.getMembros()) {
                System.out.print(u.getNomeCompleto() + " | ");
            }
            System.out.println();
        }
    }

    private void listarProjetos() {
        System.out.println("\n--- Lista de Projetos ---");
        List<Projeto> list = projetoManager.listarProjetos();
        if (list.isEmpty()) {
            System.out.println("Nenhum projeto cadastrado.");
            return;
        }
        for (Projeto p : list) {
            System.out.println(p);
            System.out.print("  - Gerentes: ");
            for (Usuario u : p.getGerentes()) {
                System.out.print(u.getNomeCompleto() + " | ");
            }
            System.out.println();
            System.out.print("  - Equipes Envolvidas: ");
            for (Equipe e : p.getEquipesAlocadas()) {
                System.out.print(e.getNome() + " | ");
            }
            System.out.println();
        }
    }

    private void editarUsuario() {
        System.out.println("\n--- Editar Perfil / Permissões de Usuário ---");
        List<Usuario> listU = usuarioManager.listarUsuarios();
        if (listU.isEmpty()) {
            System.out.println("Não há usuários cadastrados.");
            return;
        }

        for (int i = 0; i < listU.size(); i++) {
            System.out.println((i + 1) + " - " + listU.get(i).getNomeCompleto() + " (" + listU.get(i).getLogin()
                    + ") | Atual: " + listU.get(i).getTipoConta().getNome());
        }
        int opcaoU = lerInteiroNoIntervalo("Selecione o usuário (Ou 0 para cancelar): ", 0, listU.size());
        if (opcaoU == 0) return;

        Usuario usuario = listU.get(opcaoU - 1);

        System.out.println("\n=== O que você deseja alterar no usuário " + usuario.getNomeCompleto() + "? ===");
        System.out.println("1. Nome Completo (Atual: " + usuario.getNomeCompleto() + ")");
        System.out.println("2. CPF (Atual: " + mascararTexto(usuario.getCpf()) + ")");
        System.out.println("3. E-mail (Atual: " + usuario.getEmail() + ")");
        System.out.println("4. Cargo (Atual: " + usuario.getCargo() + ")");
        System.out.println("5. Login (Atual: " + usuario.getLogin() + ")");
        System.out.println("6. Senha (Atual: " + mascararTexto(usuario.getSenha()) + ")");
        System.out.println("7. Foto de Perfil (Atual: " + usuario.getFotoPerfilPath() + ")");
        System.out.println("8. Tipo de Conta / Permissões (Atual: " + usuario.getTipoConta().getNome() + ")");
        System.out.println("0. Voltar/Cancelar");

        int escolha = lerInteiroNoIntervalo("Sua opção: ", 0, 8);
        if (escolha == 0) return;

        switch (escolha) {
            case 1:
                usuario.setNomeCompleto(lerNome("Novo Nome Completo: "));
                break;
            case 2:
                String novoCpf;
                while (true) {
                    novoCpf = lerCPF("Novo CPF: ");
                    if (usuarioManager.isCpfCadastrado(novoCpf, usuario)) {
                        System.out.println("Erro: Este CPF já está registrado para outro usuário.");
                    } else {
                        break;
                    }
                }
                usuario.setCpf(novoCpf);
                break;
            case 3:
                usuario.setEmail(lerEmail("Novo E-mail: "));
                break;
            case 4:
                usuario.setCargo(lerCargo("Novo Cargo: "));
                break;
            case 5:
                String novoLogin;
                while (true) {
                    novoLogin = lerTextoNaoVazio("Novo Login: ");
                    if (usuarioManager.isLoginCadastrado(novoLogin, usuario)) {
                        System.out.println("Erro: Este login já está em uso. Escolha outro.");
                    } else {
                        break;
                    }
                }
                usuario.setLogin(novoLogin);
                break;
            case 6:
                usuario.setSenha(lerSenha("Nova Senha: "));
                break;
            case 7:
                usuario.setFotoPerfilPath(lerTextoNaoVazio("Novo Caminho da Foto: "));
                break;
            case 8:
                System.out.println("Deseja atribuir um Tipo de Conta existente (1) ou Criar um novo perfil agora (2)?");
                int opConta = lerInteiroNoIntervalo("Sua opção: ", 1, 2);

                TipoConta novoTipo = null;
                if (opConta == 2) {
                    novoTipo = criarContaCustomizada();
                } else {
                    List<TipoConta> contas = usuarioManager.listarTiposConta();
                    if (contas.isEmpty()) {
                        System.out.println("Não existem outros perfis salvos.");
                        return;
                    }
                    System.out.println("Escolha um dos Tipos de Conta:");
                    for (int i = 0; i < contas.size(); i++) {
                        System.out.println((i + 1) + " - " + contas.get(i).getNome());
                    }
                    int idConta = lerInteiroNoIntervalo("Sua opção: ", 1, contas.size());
                    novoTipo = contas.get(idConta - 1);
                }

                if (novoTipo != null) {
                    usuario.setTipoConta(novoTipo);
                    System.out.println("Permissões do usuário atualizadas com sucesso para: " + novoTipo.getNome());
                }
                break;
            default:
                System.out.println("Opção inválida.");
                return;
        }

        System.out.println("Usuário atualizado com sucesso!");
        salvarBanco();
    }

    private void editarEquipe() {
        System.out.println("\n--- Editar Equipe ---");
        List<Equipe> listE = equipeManager.listarEquipes();
        if (listE.isEmpty()) {
            System.out.println("Nenhuma equipe cadastrada.");
            return;
        }

        for (int i = 0; i < listE.size(); i++) {
            System.out.println((i + 1) + " - " + listE.get(i).getNome());
        }
        int opcao = lerInteiroNoIntervalo("Selecione a equipe (Ou 0 para cancelar): ", 0, listE.size());
        if (opcao == 0) return;

        Equipe eq = listE.get(opcao - 1);

        System.out.println("\n=== O que você deseja alterar em '" + eq.getNome() + "'? ===");
        System.out.println("1. Nome (Atual: " + eq.getNome() + ")");
        System.out.println("2. Descrição (Atual: " + eq.getDescricao() + ")");
        System.out.println("3. Adicionar Usuário como Membro da Equipe");
        System.out.println("4. Remover Membro da Equipe");
        System.out.println("0. Voltar/Cancelar");

        int escolha = lerInteiroNoIntervalo("Sua opção: ", 0, 4);
        if (escolha == 0) return;

        switch (escolha) {
            case 1:
                String novoNome;
                while (true) {
                    novoNome = lerNomeEquipe("Novo Nome da Equipe: ");
                    if (equipeManager.isNomeEquipeCadastrado(novoNome, eq)) {
                        System.out.println("Erro: Já existe outra equipe com este nome.");
                    } else {
                        break;
                    }
                }
                eq.setNome(novoNome);
                break;
            case 2:
                eq.setDescricao(lerTextoNaoVazio("Nova Descrição: "));
                break;
            case 3:
                List<Usuario> listU = usuarioManager.listarUsuarios();
                if (listU.isEmpty()) {
                    System.out.println("Não há usuários cadastrados.");
                    break;
                }
                for (int i = 0; i < listU.size(); i++) {
                    System.out.println((i + 1) + " - " + listU.get(i).getNomeCompleto());
                }
                int opU = lerInteiroNoIntervalo("Escolha o número do usuário (Ou 0 para cancelar): ", 0, listU.size());
                if (opU > 0) {
                    eq.adicionarMembro(listU.get(opU - 1));
                    System.out.println("Membro adicionado à equipe " + eq.getNome() + "!");
                }
                break;
            case 4:
                List<Usuario> membros = eq.getMembros();
                if (membros.isEmpty()) {
                    System.out.println("A equipe atual está vazia!");
                    break;
                }
                for (int i = 0; i < membros.size(); i++) {
                    System.out.println((i + 1) + " - " + membros.get(i).getNomeCompleto());
                }
                int remId = lerInteiroNoIntervalo("Qual número do usuário deseja remover? (Ou 0 para cancelar): ", 0, membros.size());
                if (remId > 0) {
                    eq.removerMembro(membros.get(remId - 1));
                    System.out.println("Membro desvinculado desta equipe!");
                }
                break;
            default:
                System.out.println("Opção inválida.");
                return;
        }
        System.out.println("Equipe atualizada com sucesso!");
        salvarBanco();
    }

    private void excluirUsuario() {
        System.out.println("\n--- Excluir Usuário ---");
        List<Usuario> listU = usuarioManager.listarUsuarios();
        if (listU.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (int i = 0; i < listU.size(); i++) {
            System.out.println((i + 1) + " - " + listU.get(i).getNomeCompleto() + " (" + listU.get(i).getLogin() + ")");
        }
        int opcaoU = lerInteiroNoIntervalo("Selecione o usuário a excluir (0 para cancelar): ", 0, listU.size());
        if (opcaoU == 0) return;
        Usuario usuario = listU.get(opcaoU - 1);
        System.out.print("Confirma exclusão de " + usuario.getNomeCompleto() + "? (S/N): ");
        if (!lerConfirmacao("")) {
            System.out.println("Exclusão cancelada.");
            return;
        }
        // Remove user from equipes
        for (Equipe eq : equipeManager.listarEquipes()) {
            eq.removerMembro(usuario);
        }
        // Remove user from projetos como gerente
        for (Projeto proj : projetoManager.listarProjetos()) {
            proj.removerGerente(usuario);
        }
        usuarioManager.removerUsuario(usuario);
        System.out.println("Usuário excluído com sucesso.");
        salvarBanco();
    }
        System.out.println("\n--- Editar Projeto ---");
        List<Projeto> listP = projetoManager.listarProjetos();
        if (listP.isEmpty()) {
            System.out.println("Nenhum projeto cadastrado.");
            return;
        }

        for (int i = 0; i < listP.size(); i++) {
            System.out.println((i + 1) + " - " + listP.get(i).getNome() + " [" + listP.get(i).getStatus() + "]");
        }
        int opcao = lerInteiroNoIntervalo("Selecione o projeto (Ou 0 para cancelar): ", 0, listP.size());
        if (opcao == 0) return;

        Projeto p = listP.get(opcao - 1);

        System.out.println("\n=== O que deseja alterar em '" + p.getNome() + "'? ===");
        System.out.println("1. Nome do Projeto (Atual: " + p.getNome() + ")");
        System.out.println("2. Descrição / Objetivo (Atual: " + p.getDescricao() + ")");
        System.out.println("3. Mudar Status Atual (Atual: " + p.getStatus() + ")");
        System.out.println("4. Adicionar um Usuário como Gerente de Projeto");
        System.out.println("5. Vincular uma Nova Equipe ao Projeto");
        System.out.println("0. Voltar/Cancelar");

        int escolha = lerInteiroNoIntervalo("Sua opção: ", 0, 5);
        if (escolha == 0) return;

        switch (escolha) {
            case 1:
                String novoNome;
                while (true) {
                    novoNome = lerTextoNaoVazio("Novo Nome: ");
                    if (projetoManager.isNomeProjetoCadastrado(novoNome, p)) {
                        System.out.println("Erro: Já existe outro projeto com este nome.");
                    } else {
                        break;
                    }
                }
                p.setNome(novoNome);
                break;
            case 2:
                p.setDescricao(lerTextoNaoVazio("Novo Objetivo/Descrição: "));
                break;
            case 3:
                StatusProjeto[] statusArr = StatusProjeto.values();
                for (int i = 0; i < statusArr.length; i++) {
                    System.out.println((i + 1) + " - " + statusArr[i].name());
                }
                int opS = lerInteiroNoIntervalo("Escolha o ID do novo Status (Ou 0 para cancelar): ", 0, statusArr.length);
                if (opS > 0) {
                    p.setStatus(statusArr[opS - 1]);
                    System.out.println("Status atualizado!");
                }
                break;
            case 4:
                List<Usuario> listU = usuarioManager.listarUsuarios();
                if (listU.isEmpty()) {
                    System.out.println("Não há usuários cadastrados.");
                    break;
                }
                for (int i = 0; i < listU.size(); i++) {
                    System.out.println((i + 1) + " - " + listU.get(i).getNomeCompleto());
                }
                int opU = lerInteiroNoIntervalo("Escolha o ID do usuário para virar gerente (Ou 0 para cancelar): ", 0, listU.size());
                if (opU > 0) {
                    p.adicionarGerente(listU.get(opU - 1));
                    System.out.println("Novo gerente vinculado ao projeto!");
                }
                break;
            case 5:
                List<Equipe> listE = equipeManager.listarEquipes();
                if (listE.isEmpty()) {
                    System.out.println("Não há equipes cadastradas.");
                    break;
                }
                for (int i = 0; i < listE.size(); i++) {
                    System.out.println((i + 1) + " - " + listE.get(i).getNome());
                }
                int opE = lerInteiroNoIntervalo("Escolha o ID da equipe (Ou 0 para cancelar): ", 0, listE.size());
                if (opE > 0) {
                    p.adicionarEquipe(listE.get(opE - 1));
                    System.out.println("Equipe Inteira vinculada a este projeto.");
                }
                break;
            default:
                System.out.println("Opção inválida.");
                return;
        }
        System.out.println("Projeto atualizado com sucesso!");
        salvarBanco();
    }

    private String mascararTexto(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        StringBuilder mascara = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            mascara.append("*");
        }
        return mascara.toString();
    }

    // --- MÉTODOS AUXILIARES DE LEITURA E VALIDAÇÃO ---

    private int lerInteiro(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite apenas números inteiros.");
            }
        }
    }

    private int lerInteiroNoIntervalo(String prompt, int min, int max) {
        while (true) {
            int valor = lerInteiro(prompt);
            if (valor >= min && valor <= max) {
                return valor;
            }
            System.out.println("Opção inválida! Escolha um número entre " + min + " e " + max + ".");
        }
    }

    private String lerTextoSemNumeros(String prompt, String erroMensagem) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input == null || input.trim().isEmpty()) {
                System.out.println("Este campo não pode ser vazio.");
                continue;
            }
            if (input.matches(".*\\d.*")) {
                System.out.println(erroMensagem);
                continue;
            }
            return input.trim();
        }
    }

    private String lerNome(String prompt) {
        return lerTextoSemNumeros(prompt, "O nome completo não pode conter números.");
    }

    private String lerCargo(String prompt) {
        return lerTextoSemNumeros(prompt, "O cargo não pode conter números.");
    }

    private String lerNomeEquipe(String prompt) {
        return lerTextoSemNumeros(prompt, "O nome da equipe não pode conter números.");
    }

    private String lerTextoNaoVazio(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input == null || input.trim().isEmpty()) {
                System.out.println("Este campo não pode ser vazio.");
                continue;
            }
            return input.trim();
        }
    }

    private String lerCPF(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input == null || input.trim().isEmpty()) {
                System.out.println("O CPF não pode ser vazio.");
                continue;
            }
            String cleanCpf = input.replaceAll("\\D", "");
            if (validarCpf(cleanCpf)) {
                return cleanCpf;
            } else {
                System.out.println("CPF inválido! Por favor, digite um CPF real válido.");
            }
        }
    }

    private boolean validarCpf(String cleanCpf) {
        if (cleanCpf == null || cleanCpf.length() != 11) {
            return false;
        }
        if (cleanCpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        try {
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += (cleanCpf.charAt(i) - '0') * (10 - i);
            }
            int r1 = 11 - (sum % 11);
            int digit1 = (r1 == 10 || r1 == 11) ? 0 : r1;

            sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += (cleanCpf.charAt(i) - '0') * (11 - i);
            }
            int r2 = 11 - (sum % 11);
            int digit2 = (r2 == 10 || r2 == 11) ? 0 : r2;

            return (cleanCpf.charAt(9) - '0' == digit1) && (cleanCpf.charAt(10) - '0' == digit2);
        } catch (Exception e) {
            return false;
        }
    }

    private String lerEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input == null || input.trim().isEmpty()) {
                System.out.println("O e-mail não pode ser vazio.");
                continue;
            }
            String email = input.trim();
            if (email.matches("(?i)^[\\w.-]+@[\\w.-]+\\.[a-z]{2,6}$")) {
                return email;
            } else {
                System.out.println("Formato de e-mail inválido! Exemplo: nome@dominio.com");
            }
        }
    }

    private String lerSenha(String prompt) {
        while (true) {
            System.out.print(prompt);
            String senha = "";
            if (System.console() != null) {
                char[] passwordChars = System.console().readPassword();
                senha = new String(passwordChars);
            } else {
                senha = scanner.nextLine();
            }
            if (senha.isEmpty()) {
                System.out.println("A senha não pode ser vazia.");
                continue;
            }
            return senha;
        }
    }

    private boolean lerConfirmacao(String prompt) {
        while (true) {
            System.out.print(prompt);
            String resp = scanner.nextLine().trim();
            if (resp.equalsIgnoreCase("S")) {
                return true;
            } else if (resp.equalsIgnoreCase("N")) {
                return false;
            }
            System.out.println("Entrada inválida! Digite 'S' para Sim ou 'N' para Não.");
        }
    }
}
