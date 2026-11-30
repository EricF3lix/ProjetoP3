package entidades;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaTest {

    @Test
    void deveCriarCategoriaValidaEFormatarCampos() {
        Categoria categoria = new Categoria("  Ferramentas Elétricas  ", "  Equipamentos para obra  ");

        assertEquals("Ferramentas Elétricas", categoria.getNome());
        assertEquals("Equipamentos para obra", categoria.getDescricao());
        assertTrue(categoria.isAtiva());
        assertEquals("Ferramentas Elétricas", categoria.toString());
    }

    @Test
    void deveDesativarCategoria() {
        Categoria categoria = new Categoria("Limpeza", "Produtos de limpeza");
        categoria.desativar();

        assertFalse(categoria.isAtiva());
    }

    @Test
    void deveLancarExcecaoParaNomeInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Categoria(null, "Descrição válida"));
        assertThrows(IllegalArgumentException.class, () -> new Categoria("   ", "Descrição válida"));
    }

    @Test
    void deveLancarExcecaoParaDescricaoInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new Categoria("Nome válido", null));
        assertThrows(IllegalArgumentException.class, () -> new Categoria("Nome válido", "   "));
    }
}