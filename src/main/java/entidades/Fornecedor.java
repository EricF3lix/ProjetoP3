package entidades;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Fornecedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String razaoSocial;
    private String cnpj;
    private String email;
    private String telefone;
    private boolean ativo;

    public Fornecedor(String razaoSocial, String cnpj, String email, String telefone) {
        setRazaoSocial(razaoSocial);
        setCnpj(cnpj);
        setEmail(email);
        setTelefone(telefone);
        this.ativo = true;
    }

    protected Fornecedor() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        if (razaoSocial == null || razaoSocial.isBlank()) {
            throw new IllegalArgumentException("Razão social não pode ser vazia.");
        }
        String limpa = razaoSocial.trim();
        if (limpa.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Razão social não pode conter números.");
        }
        this.razaoSocial = limpa;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            throw new IllegalArgumentException("CNPJ não pode ser vazio.");
        }
        String digitos = cnpj.replaceAll("\\D", "");
        if (digitos.length() != 14) {
            throw new IllegalArgumentException("CNPJ deve conter exatamente 14 dígitos numéricos.");
        }
        this.cnpj = digitos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail não pode ser vazio.");
        }
        String limpo = email.trim();
        if (!limpo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Formato de e-mail inválido.");
        }
        this.email = limpo;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Telefone não pode ser vazio.");
        }
        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.length() < 10 || digitos.length() > 11) {
            throw new IllegalArgumentException("Telefone deve conter 10 ou 11 dígitos numéricos.");
        }
        this.telefone = digitos;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public String getStatus() {
        return (ativo ? "ATIVO" : "INATIVO");
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void desativar() {
        this.ativo = false;
    }
}