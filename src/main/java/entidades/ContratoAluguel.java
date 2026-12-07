package entidades;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.Check;

@Entity
@Check(constraints = "status <> 'ATIVO' OR cliente_sem_multa(cliente_id)")
public class ContratoAluguel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(optional = false, cascade = CascadeType.MERGE)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false)
    @Check(constraints = "dataRetirada::date >= CURRENT_DATE")
    private String dataRetirada;

    @Column(nullable = false)
    @Check(constraints = "dataDevolucaoPrevista::date >= dataRetirada::date")
    private String dataDevolucaoPrevista;

    private String dataDevolucaoReal;

    @Column(nullable = false)
    @Check(constraints = "valorTotal >= 0")
    private double valorTotal;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private boolean ativo;

    @Column(nullable = false)
    @Check(constraints = "valorMulta >= 0")
    private double valorMulta;

    @Column(nullable = false)
    private boolean multaPaga;

    protected ContratoAluguel() {
    }

    public ContratoAluguel(Cliente cliente, Item item, String dataRetirada, String dataDevolucaoPrevista, double valorTotal) {
        this.cliente = cliente;
        this.item = item;
        this.dataRetirada = dataRetirada;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
        this.dataDevolucaoReal = "";
        this.valorTotal = valorTotal;
        this.status = "ATIVO";
        this.ativo = true;
        this.valorMulta = 0.0;
        this.multaPaga = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Item getItem() {
        return item;
    }

    public String getItemNome() {
        return item != null ? item.getNome() : "-";
    }

    public String getDataRetirada() {
        return dataRetirada;
    }

    public String getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }

    public String getDataDevolucaoReal() {
        return dataDevolucaoReal;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public String getValorTotalFormatado() {
        return ("R$ " + String.format("%.2f", valorTotal).replace('.', ','));
    }

    public String getStatus() {
        return status;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public double getValorMulta() {
        return valorMulta;
    }

    public String getValorMultaFormatado() {
        return ("R$ " + String.format("%.2f", valorMulta).replace('.', ','));
    }

    public boolean isMultaPaga() {
        return multaPaga;
    }

    public boolean estaAtivo() {
        return "ATIVO".equals(status);
    }

    public boolean estaFinalizado() {
        return "FINALIZADO".equals(status);
    }

    public boolean estaCancelado() {
        return "CANCELADO".equals(status);
    }

    public boolean possuiMulta() {
        return (valorMulta > 0);
    }

    public void registrarDevolucao(String dataDevolucaoReal, double valorMulta) {
        this.dataDevolucaoReal = dataDevolucaoReal;
        this.valorMulta = valorMulta;
        this.multaPaga = valorMulta <= 0;
    }

    public void quitarMulta() {
        this.multaPaga = true;
    }

    public void finalizarContrato() {
        this.status = "FINALIZADO";
        this.ativo = false;
    }

    public void cancelarContrato() {
        this.ativo = false;
        this.status = "CANCELADO";
    }
}