package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "fornecedor")
public class Fornecedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    @Check(constraints = "length(trim(razao_social)) > 0")
    private String razaoSocial;

    @Column(nullable = false, unique = true)
    @Check(constraints = "cnpj ~ '^[0-9]{14}$'")
    private String cnpj;

    @Column(nullable = false, unique = true)
    @Check(constraints = "email ~ '^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'")
    private String email;

    @Check(constraints = "telefone IS NULL OR telefone = '' OR telefone ~ '^[0-9]{10,11}$'")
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