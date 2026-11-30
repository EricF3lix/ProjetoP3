package entidades;

import jakarta.persistence.*;

@SuppressWarnings("java:S107")
@Entity
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nome;
    private String descricao;
    private double taxaDiaria;
    private String estadoConservacao;
    private double valorReposicao;

    @ManyToOne
    @JoinColumn
    private Categoria categoria;

    @ManyToOne
    @JoinColumn
    private Fornecedor fornecedor;
    private String status;
    private boolean ativo;
    private static final String DISPONIVEL = "DISPONIVEL";
    private static final String INDISPONIVEL = "INDISPONIVEL";

    public Item() {}

    public Item(String nome, String descricao, double taxaDiaria,
                String estadoConservacao, double valorReposicao,
                Categoria categoria, Fornecedor fornecedor) {

        setNome(nome);
        setDescricao(descricao);
        setTaxaDiaria(taxaDiaria);
        setEstadoConservacao(estadoConservacao);
        setValorReposicao(valorReposicao);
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

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do item não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição do item não pode ser vazia.");
        }
        this.descricao = descricao.trim();
    }

    public double getTaxaDiaria() {
        return taxaDiaria;
    }

    public void setTaxaDiaria(double taxaDiaria) {
        if (Double.isNaN(taxaDiaria) || Double.isInfinite(taxaDiaria) || taxaDiaria < 0) {
            throw new IllegalArgumentException("Taxa diária deve ser um valor não negativo.");
        }
        this.taxaDiaria = taxaDiaria;
    }

    public String getEstadoConservacao() {
        return estadoConservacao;
    }

    public void setEstadoConservacao(String estadoConservacao) {
        if (estadoConservacao == null || estadoConservacao.isBlank()) {
            throw new IllegalArgumentException("Estado de conservação não pode ser vazio.");
        }
        this.estadoConservacao = estadoConservacao.trim();
    }

    public double getValorReposicao() {
        return valorReposicao;
    }

    public void setValorReposicao(double valorReposicao) {
        if (Double.isNaN(valorReposicao) || Double.isInfinite(valorReposicao) || valorReposicao < 0) {
            throw new IllegalArgumentException("Valor de reposição deve ser um valor não negativo.");
        }
        this.valorReposicao = valorReposicao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getCategoriaNome() {
        return categoria != null ? categoria.getNome() : "-";
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!this.ativo) {
            this.status = INDISPONIVEL;
        } else {
            this.status = status != null ? status.toUpperCase() : INDISPONIVEL;
        }
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
        if (!ativo) {
            this.status = INDISPONIVEL;
        }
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