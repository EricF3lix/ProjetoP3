package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import org.hibernate.annotations.Check;

@SuppressWarnings("java:S107")
@Entity
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    @Check(constraints = "length(trim(nome)) > 0 AND nome !~ '^[0-9]+$' AND nome ~ '^[A-Za-zÀ-ÿ0-9 ]+$'")
    private String nome;

    @Check(constraints = "descricao !~ '^[0-9]+$'")
    private String descricao;

    @Column(nullable = false)
    @Check(constraints = "taxaDiaria >= 0 AND taxaDiaria::text ~ '^[0-9]+(\\.[0-9]+)?$'")
    private double taxaDiaria;

    private String estadoConservacao;

    @Column(nullable = false)
    @Check(constraints = "valorReposicao >= 0 AND valorReposicao::text ~ '^[0-9]+(\\.[0-9]+)?$'")
    private double valorReposicao;

    @ManyToOne
    @JoinColumn
    private Categoria categoria;

    @ManyToOne
    @JoinColumn
    private Fornecedor fornecedor;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private boolean ativo;

    private static final String DISPONIVEL = "DISPONIVEL";
    private static final String INDISPONIVEL = "INDISPONIVEL";

    public Item() {
    }

    public Item(String nome, String descricao, double taxaDiaria,
                String estadoConservacao, double valorReposicao,
                Categoria categoria, Fornecedor fornecedor) {
        this.nome = nome;
        this.descricao = descricao;
        this.taxaDiaria = taxaDiaria;
        this.estadoConservacao = estadoConservacao;
        this.valorReposicao = valorReposicao;
        this.categoria = categoria;
        this.fornecedor = fornecedor;
        this.status = DISPONIVEL;
        this.ativo = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return this.getNome() != null ? this.getNome() : "-";
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getTaxaDiaria() {
        return taxaDiaria;
    }

    public String getEstadoConservacao() {
        return estadoConservacao;
    }

    public double getValorReposicao() {
        return valorReposicao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getCategoriaNome() {
        return categoria != null ? categoria.getNome() : "-";
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public String getStatus() {
        return status;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void desativar() {
        this.ativo = false;
        this.status = INDISPONIVEL;
    }

    public boolean estaDisponivel() {
        return ativo && DISPONIVEL.equalsIgnoreCase(status);
    }

    public boolean estaAlugado() {
        return "ALUGADO".equalsIgnoreCase(status);
    }

    public boolean estaEmManutencao() {
        return "MANUTENCAO".equalsIgnoreCase(status);
    }

    public void alugar() {
        if (ativo) {
            this.status = "ALUGADO";
        }
    }

    public void devolver() {
        if (ativo) {
            this.status = DISPONIVEL;
        }
    }

    public void enviarParaManutencao() {
        if (ativo) {
            this.status = "MANUTENCAO";
        }
    }

    public String getTaxaDiariaFormatada() {
        return ("R$ " + String.format("%.2f", taxaDiaria).replace('.', ','));
    }
}