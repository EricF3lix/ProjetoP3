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
        if (contemDigito(limpa)) {
            throw new IllegalArgumentException("Razão social não pode conter números.");
        }
        this.razaoSocial = limpa;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        String digitos = extrairDigitos(cnpj, "CNPJ não pode ser vazio.");
        if (digitos.length() != 14) {
            throw new IllegalArgumentException("CNPJ deve conter exatamente 14 dígitos numéricos.");
        }
        this.cnpj = digitos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validarEmail(email);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        String digitos = extrairDigitos(telefone, "Telefone não pode ser vazio.");
        if (digitos.length() < 10 || digitos.length() > 11) {
            throw new IllegalArgumentException("Telefone deve conter 10 ou 11 dígitos numéricos.");
        }
        this.telefone = digitos;
    }

    private static boolean contemDigito(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isDigit(texto.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static String extrairDigitos(String valor, String msgVazio) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(msgVazio);
        }
        StringBuilder sb = new StringBuilder(valor.length());
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String validarEmail(String email) {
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
        return limpo;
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