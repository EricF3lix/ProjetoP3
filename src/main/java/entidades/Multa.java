package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.Check;

@Entity
public class Multa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private int idContrato;

    @Column(nullable = false)
    private String tipo;

    @Column(length = 500, nullable = false)
    private String descricao;

    @Column(nullable = false)
    @Check(constraints = "valor >= 0")
    private double valor;

    @Column(nullable = false)
    private boolean paga;

    @Column(nullable = false)
    private String dataCriacao;

    protected Multa() {
    }

    public Multa(int idContrato, String tipo, String descricao, double valor, String dataCriacao) {
        this.idContrato = idContrato;
        this.tipo = tipo;
        this.descricao = descricao;
        this.valor = valor;
        this.dataCriacao = dataCriacao;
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

    public String getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public boolean isPaga() {
        return paga;
    }

    public String getDataCriacao() {
        return dataCriacao;
    }

    public void pagar() {
        this.paga = true;
    }
}