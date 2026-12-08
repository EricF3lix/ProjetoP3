package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.Check;

@Entity
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    @Check(constraints = "length(trim(nome)) > 0 AND nome !~ '^[0-9]+$'")
    private String nome;

    @Check(constraints = "descricao !~ '^[0-9]+$'")
    private String descricao;

    @Column(nullable = false)
    private boolean ativo;

    public Categoria() {
    }

    public Categoria(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isAtiva() {
        return ativo;
    }

    public void desativar() {
        this.ativo = false;
    }

    @Override
    public String toString() {
        return this.getNome() != null ? this.getNome() : "-";
    }
}