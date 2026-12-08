package entidades;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FornecedorTest {

    @Test
    void deveCriarFornecedorComValoresInformados() {
        Fornecedor fornecedor = new Fornecedor(
                "Locadora Central",
                "12345678000190",
                "contato@central.com.br",
                "81999998888"
        );

        assertEquals("Locadora Central", fornecedor.getRazaoSocial());
        assertEquals("12345678000190", fornecedor.getCnpj());
        assertEquals("contato@central.com.br", fornecedor.getEmail());
        assertEquals("81999998888", fornecedor.getTelefone());
        assertTrue(fornecedor.isAtivo());
        assertEquals("ATIVO", fornecedor.getStatus());
    }

    @Test
    void deveDesativarFornecedor() {
        Fornecedor fornecedor = new Fornecedor("Fornecedor Teste", "12345678000190", "teste@exemplo.com", "81988887777");
        fornecedor.desativar();

        assertFalse(fornecedor.isAtivo());
        assertEquals("INATIVO", fornecedor.getStatus());
    }
}