package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "usuario")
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

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }
}