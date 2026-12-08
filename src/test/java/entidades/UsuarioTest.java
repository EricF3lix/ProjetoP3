package entidades;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    @Test
    void deveCriarSubclassesDeUsuarioComTiposCorretos() {
        Cliente cliente = new Cliente("Ana Maria", "ana@exemplo.com", "12345678901", "senha123");
        Funcionario funcionario = new Funcionario("Carlos Silva", "carlos@exemplo.com", "12345678902", "senha123");
        Administrador admin = new Administrador("Beatriz Lima", "beatriz@exemplo.com", "12345678903", "senha123");

        assertEquals("Ana Maria", cliente.getNome());
        assertEquals("12345678901", cliente.getCpf());
        assertEquals("CLIENTE", cliente.getTipo());
        assertEquals("Ana Maria", cliente.toString());
        assertTrue(cliente.isAtivo());

        assertEquals("FUNCIONARIO", funcionario.getTipo());
        assertEquals("ADMINISTRADOR", admin.getTipo());
    }
}