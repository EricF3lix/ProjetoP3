package entidades;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ContratoAluguel")
class ContratoAluguelTest {

    private ContratoAluguel contrato;

    @BeforeEach
    void setUp() {
        Categoria categoria = new Categoria("Ferramentas", "Ferramentas em geral");
        Fornecedor fornecedor = new Fornecedor("Fornecedor XPTO", "00.000.000/0001-00", "contato@xpto.com", "8199999999");
        Item item = new Item("Furadeira", "Furadeira de impacto", 20.0, "BOM", 500.0, categoria, fornecedor);
        Cliente cliente = new Cliente("Maria Silva", "maria@email.com", "111.111.111-11", "senha123");

        contrato = new ContratoAluguel(cliente, item, "2026-01-01", "2026-01-10", 100.0);
    }

    @Test
    @DisplayName("deve nascer com status ATIVO e sem multa")
    void deveNascerAtivoSemMulta() {
        assertTrue(contrato.estaAtivo());
        assertFalse(contrato.estaFinalizado());
        assertFalse(contrato.estaCancelado());
        assertFalse(contrato.possuiMulta());
        assertTrue(contrato.isMultaPaga());
    }

    @Test
    @DisplayName("registrarDevolucao deve atualizar data real e status de pagamento da multa")
    void deveRegistrarDevolucaoComEMultaZero() {
        contrato.registrarDevolucao("2026-01-10", 0.0);
        assertEquals("2026-01-10", contrato.getDataDevolucaoReal());
        assertFalse(contrato.possuiMulta());
        assertTrue(contrato.isMultaPaga());

        contrato.registrarDevolucao("2026-01-12", 25.0);
        assertEquals(25.0, contrato.getValorMulta(), 0.0001);
        assertTrue(contrato.possuiMulta());
        assertFalse(contrato.isMultaPaga());

        contrato.quitarMulta();
        assertTrue(contrato.isMultaPaga());
    }

    @Test
    @DisplayName("finalizarContrato deve mudar o status para FINALIZADO e desativar o contrato")
    void finalizarContratoDeveAlterarStatus() {
        contrato.finalizarContrato();

        assertTrue(contrato.estaFinalizado());
        assertFalse(contrato.isAtivo());
    }

    @Test
    @DisplayName("cancelarContrato deve mudar o status para CANCELADO e desativar o contrato")
    void cancelarContratoDeveAlterarStatus() {
        contrato.cancelarContrato();

        assertTrue(contrato.estaCancelado());
        assertFalse(contrato.isAtivo());
    }
}