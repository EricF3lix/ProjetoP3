package entidades;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FornecedorTest {

    @Test
    void deveCriarFornecedorValidoENormalizarDados() {
        Fornecedor fornecedor = new Fornecedor(
                "  Locadora Central  ",
                "12.345.678/0001-90",
                "  contato@central.com.br  ",
                "(81) 99999-8888"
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

    @Test
    void deveLancarExcecaoParaRazaoSocialInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> new Fornecedor("", "12345678000190", "a@b.com", "81988887777"));
        assertThrows(IllegalArgumentException.class,
                () -> new Fornecedor("Empresa 123", "12345678000190", "a@b.com", "81988887777"));
    }

    @Test
    void deveLancarExcecaoParaCnpjEmailOuTelefoneInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Fornecedor("Empresa", "123", "a@b.com", "81988887777"));
        assertThrows(IllegalArgumentException.class,
                () -> new Fornecedor("Empresa", "12345678000190", "email-invalido", "81988887777"));
        assertThrows(IllegalArgumentException.class,
                () -> new Fornecedor("Empresa", "12345678000190", "a@b.com", "12345"));
    }
}