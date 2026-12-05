package business.cruds;

import entidades.Categoria;
import entidades.Fornecedor;
import entidades.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.FakeItemRepositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GerenciamentoItens")
class GerenciamentoItensTest {

    private FakeItemRepositorio repositorio;
    private GerenciamentoItens gerenciamentoItens;

    private Categoria categoria;
    private Fornecedor fornecedor;

    @BeforeEach
    void setUp() {
        repositorio = new FakeItemRepositorio();
        gerenciamentoItens = new GerenciamentoItens(repositorio);

        categoria = new Categoria("Ferramentas", "Ferramentas em geral");
        fornecedor = new Fornecedor("Fornecedor XPTO", "00.000.000/0001-00", "contato@xpto.com", "8199999999");
    }

    private Item novoItem() {
        return new Item("Furadeira", "Furadeira de impacto", 20.0, "BOM", 500.0, categoria, fornecedor);
    }

    @Test
    @DisplayName("cadastrarItem deve cadastrar um item novo e deixá-lo disponível")
    void deveCadastrarItemNovo() {
        Item item = novoItem();

        boolean resultado = gerenciamentoItens.cadastrarItem(item);

        assertTrue(resultado);
        assertTrue(item.estaDisponivel());
    }

    @Test
    @DisplayName("buscarItem deve retornar o item quando existir")
    void deveEncontrarItemExistente() {
        gerenciamentoItens.cadastrarItem(novoItem());

        assertNotNull(gerenciamentoItens.buscarItem(1));
    }

    @Test
    @DisplayName("buscarItem deve retornar null quando não existir")
    void deveRetornarNullAoBuscarItemInexistente() {
        assertNull(gerenciamentoItens.buscarItem(999));
    }

    @Test
    @DisplayName("atualizarItem deve retornar false quando o item não existe")
    void deveRetornarFalseAoAtualizarItemInexistente() {
        boolean resultado = gerenciamentoItens.atualizarItem("nome", "novo nome", 999);

        assertFalse(resultado);
    }

    @Test
    @DisplayName("atualizarItem deve atualizar os campos do item existente")
    void deveAtualizarCamposDoItem() {
        gerenciamentoItens.cadastrarItem(novoItem());

        assertTrue(gerenciamentoItens.atualizarItem("nome", "Serra Elétrica", 1));
        assertTrue(gerenciamentoItens.atualizarItem("descricao", "Serra circular", 1));
        assertTrue(gerenciamentoItens.atualizarItem("taxaDiaria", "35.0", 1));
        assertTrue(gerenciamentoItens.atualizarItem("estadoConservacao", "OTIMO", 1));
        assertTrue(gerenciamentoItens.atualizarItem("valorReposicao", "800.0", 1));

        Item atualizado = gerenciamentoItens.buscarItem(1);

        assertNotNull(atualizado);
        assertEquals("Serra Elétrica", atualizado.getNome());
        assertEquals("Serra circular", atualizado.getDescricao());
        assertEquals(35.0, atualizado.getTaxaDiaria(), 0.0001);
        assertEquals("OTIMO", atualizado.getEstadoConservacao());
        assertEquals(800.0, atualizado.getValorReposicao(), 0.0001);
    }

    @Test
    @DisplayName("desativarItem deve desativar o item, tornando-o indisponível")
    void deveDesativarItem() {
        gerenciamentoItens.cadastrarItem(novoItem());

        boolean resultado = gerenciamentoItens.desativarItem(1);
        Item item = gerenciamentoItens.buscarItem(1);

        assertTrue(resultado);
        assertFalse(repositorio.estaAtivo(1));
        assertNotNull(item);
        assertFalse(item.estaDisponivel(), "Item desativado não pode estar disponível para aluguel");
    }

    @Test
    @DisplayName("desativarItem deve retornar false quando o item não existe")
    void deveRetornarFalseAoDesativarItemInexistente() {
        assertFalse(gerenciamentoItens.desativarItem(999));
    }
}