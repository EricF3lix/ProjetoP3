package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import org.hibernate.annotations.Check;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    @Check(constraints = "length(trim(nome)) > 0")
    private String nome;

    @Column(nullable = false, unique = true)
    @Check(constraints = "cpf ~ '^[0-9]{11}$'")
    private String cpf;

    @Column(nullable = false, unique = true)
    @Check(constraints = "email ~ '^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'")
    private String email;

    @Column(nullable = false)
    @Check(constraints = "length(trim(senha)) > 0")
    private String senha;

    @Column(nullable = false)
    private boolean ativo;

    protected Usuario() {
    }

    protected Usuario(String nome, String email, String cpf, String senha) {
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.senha = senha;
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

    public static boolean emailValido(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        int arroba = email.indexOf('@');
        int ultimoPonto = email.lastIndexOf('.');
        return arroba > 0
                && arroba == email.lastIndexOf('@')
                && ultimoPonto > arroba + 1
                && ultimoPonto < email.length() - 1
                && email.chars().noneMatch(Character::isWhitespace);
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail não pode ser vazio.");
        }
        String limpo = email.trim();
        if (!emailValido(limpo)) {
            throw new IllegalArgumentException("Formato de e-mail inválido.");
        }
        this.email = limpo;
    }

    public String getCpf() {
        return cpf;
    }

    public String getSenha() {
        return senha;
    }
}