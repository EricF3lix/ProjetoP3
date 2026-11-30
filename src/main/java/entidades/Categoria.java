package entidades;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nome;
    private String descricao;
    private boolean ativo;

    public Categoria() {}

    public Categoria(String nome, String descricao) {
        setNome(nome);
        setDescricao(descricao);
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

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da categoria não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição da categoria não pode ser vazia.");
        }
        this.descricao = descricao.trim();
    }

    public boolean isAtiva() {
        return ativo;
    }

    public void setAtiva(boolean ativa) {
        this.ativo = ativa;
    }

    public void desativar() {
        this.ativo = false;
    }

    @Override
    public String toString() {
        return this.getNome() != null ? this.getNome() : "-";
    }
}