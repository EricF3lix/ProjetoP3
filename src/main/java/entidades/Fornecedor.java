package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.Check;

@Entity
public class Fornecedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    @Check(constraints = "length(trim(razaosocial)) > 0 AND razaosocial !~ '^[0-9]+$' AND razaosocial ~ '^[A-Za-zÀ-ÿ0-9 ]+$'")
    private String razaoSocial;

    @Column(nullable = false, unique = true)
    @Check(constraints = "cnpj ~ '^\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}$'")
    private String cnpj;

    @Column(nullable = false, unique = true)
    @Check(constraints = "email ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$'")
    private String email;

    @Check(constraints = "telefone ~ '^\\(?\\d{2}\\)?\\s?9\\d{4}-?\\d{4}$'")
    private String telefone;

    @Column(nullable = false)
    private boolean ativo;

    public Fornecedor(String razaoSocial, String cnpj, String email, String telefone) {
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
        this.email = email;
        this.telefone = telefone;
        this.ativo = true;
    }

    protected Fornecedor() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public String getStatus() {
        return (ativo ? "ATIVO" : "INATIVO");
    }

    public void desativar() {
        this.ativo = false;
    }
}