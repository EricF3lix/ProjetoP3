package entidades;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nome;
    private String cpf;
    private String email;
    private String senha;
    private boolean ativo;

    protected Usuario() {
    }

    protected Usuario(String nome, String email, String cpf, String senha) {
        setNome(nome);
        setEmail(email);
        setCpf(cpf);
        setSenha(senha);
        this.ativo = true;
    }

    public abstract String getTipo();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
        String limpo = nome.trim();
        for (int i = 0; i < limpo.length(); i++) {
            if (Character.isDigit(limpo.charAt(i))) {
                throw new IllegalArgumentException("Nome não pode conter números.");

            }
        }
        this.nome = limpo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail não pode ser vazio.");
        }
        String limpo = email.trim();
        int arroba = limpo.indexOf('@');
        int ultimoPonto = limpo.lastIndexOf('.');
        if (arroba <= 0
                || arroba != limpo.lastIndexOf('@')
                || ultimoPonto <= arroba + 1
                || ultimoPonto >= limpo.length() - 1
                || limpo.indexOf(' ') >= 0) {
            throw new IllegalArgumentException("Formato de e-mail inválido.");
        }
        this.email = limpo;
    }

    public String getCpf() {
        return cpf;
    }

    protected void setCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF não pode ser vazio.");
        }
        StringBuilder sb = new StringBuilder(cpf.length());
        for (int i = 0; i < cpf.length(); i++) {
            char c = cpf.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        String digitos = sb.toString();
        if (digitos.length() != 11) {
            throw new IllegalArgumentException("CPF deve conter exatamente 11 dígitos numéricos.");
        }
        this.cpf = digitos;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha não pode ser vazia.");
        }
        this.senha = senha;
    }
}