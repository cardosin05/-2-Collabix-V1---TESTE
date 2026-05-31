package model;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nomeCompleto;
    private String cpf;
    private String email;
    private String cargo;
    private String login;
    private String senha;
    private String fotoPerfilPath;
    private TipoConta tipoConta;

    public Usuario(String nomeCompleto, String cpf, String email, String cargo, 
                   String login, String senha, String fotoPerfilPath, TipoConta tipoConta) {
        setNomeCompleto(nomeCompleto);
        setCpf(cpf);
        setEmail(email);
        setCargo(cargo);
        setLogin(login);
        setSenha(senha);
        this.fotoPerfilPath = fotoPerfilPath;
        this.tipoConta = tipoConta;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Nome completo não pode ser vazio.");
        }
        if (nomeCompleto.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Erro: Nome completo não pode conter números.");
        }
        this.nomeCompleto = nomeCompleto.trim();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        if (cpf == null) {
            throw new IllegalArgumentException("Erro: CPF não pode ser nulo.");
        }
        String cleanCpf = cpf.replaceAll("\\D", "");
        if (!validarCpf(cleanCpf)) {
            throw new IllegalArgumentException("Erro: CPF inválido.");
        }
        this.cpf = formatarCpf(cleanCpf);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: E-mail não pode ser vazio.");
        }
        if (!email.matches("(?i)^[\\w.-]+@[\\w.-]+\\.[a-z]{2,6}$")) {
            throw new IllegalArgumentException("Erro: Formato de e-mail inválido.");
        }
        this.email = email.trim();
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        if (cargo == null || cargo.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Cargo não pode ser vazio.");
        }
        if (cargo.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Erro: Cargo não pode conter números.");
        }
        this.cargo = cargo.trim();
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Login não pode ser vazio.");
        }
        this.login = login.trim();
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("Erro: Senha não pode ser vazia.");
        }
        this.senha = senha;
    }

    public String getFotoPerfilPath() {
        return fotoPerfilPath;
    }

    public void setFotoPerfilPath(String fotoPerfilPath) {
        this.fotoPerfilPath = fotoPerfilPath;
    }

    public TipoConta getTipoConta() {
        return tipoConta;
    }

    public void setTipoConta(TipoConta tipoConta) {
        if (tipoConta == null) {
            throw new IllegalArgumentException("Erro: Tipo de conta não pode ser nulo.");
        }
        this.tipoConta = tipoConta;
    }

    private boolean validarCpf(String cleanCpf) {
        if (cleanCpf.length() != 11) {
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

    private String formatarCpf(String cleanCpf) {
        return cleanCpf.substring(0, 3) + "." + cleanCpf.substring(3, 6) + "." + cleanCpf.substring(6, 9) + "-" + cleanCpf.substring(9, 11);
    }

    @Override
    public String toString() {
        return "Usuário: " + nomeCompleto + " | Login: " + login + " | Cargo: " + cargo + " | Conta: " + tipoConta.getNome();
    }
}
