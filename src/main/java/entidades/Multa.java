package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Multa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int idContrato;
    private String tipo;
    @Column(length = 500)
    private String descricao;
    private double valor;
    private boolean paga;
    private String dataCriacao;

    protected Multa() {
    }

    public Multa(int idContrato, String tipo, String descricao, double valor, String dataCriacao) {
        setIdContrato(idContrato);
        setTipo(tipo);
        setDescricao(descricao);
        setValor(valor);
        setDataCriacao(dataCriacao);
        this.paga = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdContrato() {
        return idContrato;
    }

    public void setIdContrato(int idContrato) {
        if (idContrato <= 0) {
            throw new IllegalArgumentException("ID do contrato deve ser maior que zero.");
        }
        this.idContrato = idContrato;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Tipo da multa não pode ser vazio.");
        }
        this.tipo = tipo.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição da multa não pode ser vazia.");
        }
        String limpa = descricao.trim();
        if (limpa.length() > 500) {
            throw new IllegalArgumentException("Descrição da multa não pode exceder 500 caracteres.");
        }
        this.descricao = limpa;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0) {
            throw new IllegalArgumentException("Valor da multa deve ser um número não negativo.");
        }
        this.valor = valor;
    }

    public boolean isPaga() {
        return paga;
    }

    public String getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(String dataCriacao) {
        if (dataCriacao == null || dataCriacao.isBlank()) {
            throw new IllegalArgumentException("Data de criação da multa não pode ser vazia.");
        }
        this.dataCriacao = dataCriacao.trim();
    }

    public void setPaga(boolean paga) {
        this.paga = paga;
    }

    public void pagar() {
        this.paga = true;
    }
}