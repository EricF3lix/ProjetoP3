package entidades;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaTest {

    @Test
    void deveCriarCategoriaComValoresInformados() {
        Categoria categoria = new Categoria("Ferramentas Elétricas", "Equipamentos para obra");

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
}