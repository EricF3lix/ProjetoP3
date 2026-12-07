package business.cruds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entidades.Administrador;
import entidades.Cliente;
import entidades.ContratoAluguel;
import entidades.Funcionario;
import entidades.Item;
import support.FakeContratoRepositorio;
import support.FakeUsuarioRepositorio;

@DisplayName("GerenciamentoUsuarios (operações que gravam no banco)")
class GerenciamentoUsuariosOperacoesTest {
    private FakeUsuarioRepositorio repositorio;
    private GerenciamentoContratos contratos;
    private GerenciamentoUsuarios negocio;

    @BeforeEach
    void setUp() {
        repositorio = new FakeUsuarioRepositorio();
        contratos = new GerenciamentoContratos(new FakeContratoRepositorio());
        negocio = new GerenciamentoUsuarios(repositorio, contratos);
    }

    private Cliente novoCliente() {
        return new Cliente("Ana", "ana@loja.com", "000.000.000-01", "senha1");
    }

    @Test
    @DisplayName("cadastrarUsuario deve gravar o usuário e gerar id pelo repositório")
    void deveCadastrarEGerarId() {
        Cliente cliente = novoCliente();

        boolean resultado = negocio.cadastrarUsuario(cliente);

        assertTrue(resultado);
        assertTrue(repositorio.idGerado(cliente) > 0);
        assertEquals(1, negocio.listarUsuarios().size());
    }

    @Test
    @DisplayName("cadastrarUsuario deve rejeitar CPF já cadastrado")
    void deveRejeitarCpfDuplicado() {
        negocio.cadastrarUsuario(novoCliente());

        boolean resultado = negocio.cadastrarUsuario(
                new Cliente("Outra Ana", "outra@loja.com", "000.000.000-01", "x"));

        assertFalse(resultado);
        assertEquals(1, negocio.listarUsuarios().size());
    }

    @Test
    @DisplayName("cadastrarUsuario deve rejeitar e-mail já cadastrado, sem diferenciar maiúsculas")
    void deveRejeitarEmailDuplicado() {
        negocio.cadastrarUsuario(novoCliente());

        boolean resultado = negocio.cadastrarUsuario(
                new Cliente("Outra Ana", "ANA@LOJA.COM", "111.111.111-11", "x"));

        assertFalse(resultado);
        assertEquals(1, negocio.listarUsuarios().size());
    }

    @Test
    @DisplayName("buscarUsuario deve achar pelo id gerado e devolver null quando não existe")
    void deveBuscarPorId() {
        Cliente cliente = novoCliente();
        negocio.cadastrarUsuario(cliente);
        int id = repositorio.idGerado(cliente);

        assertSame(cliente, negocio.buscarUsuario(id));
        assertNull(negocio.buscarUsuario(999));
    }

    @Test
    @DisplayName("atualizarUsuario deve trocar nome, e-mail e senha e gravar")
    void deveAtualizarDados() {
        Cliente cliente = novoCliente();
        negocio.cadastrarUsuario(cliente);
        int id = repositorio.idGerado(cliente);

        boolean resultado = negocio.atualizarUsuario(id, "Ana Maria", "ana.maria@loja.com", "nova");

        assertTrue(resultado);
        assertEquals("Ana Maria", repositorio.valorAtualizado(id, "nome"));
        assertEquals("ana.maria@loja.com", repositorio.valorAtualizado(id, "email"));
        assertEquals("nova", repositorio.valorAtualizado(id, "senha"));
        assertEquals(3, repositorio.getChamadasAtualizar(), "a alteração precisa ser gravada");
    }

    @Test
    @DisplayName("atualizarUsuario deve devolver false e não gravar nada para usuário inexistente")
    void naoDeveAtualizarInexistente() {
        assertFalse(negocio.atualizarUsuario(999, "x", "x@loja.com", "x"));
        assertEquals(0, repositorio.getChamadasAtualizar());
    }

    @Test
    @DisplayName("desativaUsuario deve desativar e gravar")
    void deveDesativarUsuario() {
        Cliente cliente = novoCliente();
        negocio.cadastrarUsuario(cliente);
        int id = repositorio.idGerado(cliente);

        boolean resultado = negocio.desativaUsuario(id);

        assertTrue(resultado);
        assertFalse(repositorio.estaAtivoNoRepositorio(id));
        assertEquals(1, repositorio.getChamadasDesativar());
        assertFalse(negocio.desativaUsuario(999));
    }

    @Test
    @DisplayName("desativaUsuario deve recusar quando o cliente tem multa pendente")
    void naoDeveDesativarComMultaPendente() {
        Cliente cliente = novoCliente();
        negocio.cadastrarUsuario(cliente);
        int id = repositorio.idGerado(cliente);

        Item item = new Item("Furadeira", "Furadeira de impacto", 20.0, "BOM", 500.0, null, null);

        ContratoAluguel contrato = new ContratoAluguel(cliente, item, "2026-01-05", "2026-01-10", 100.0);
        contratos.cadastrarContrato(contrato);
        contratos.finalizarContrato(contrato.getId(), "2026-01-13");

        boolean resultado = negocio.desativaUsuario(id);

        assertFalse(resultado);
        assertTrue(repositorio.estaAtivoNoRepositorio(id));
        assertEquals(0, repositorio.getChamadasDesativar());
    }

    @Test
    @DisplayName("realizarLogin deve devolver o usuário com e-mail e senha corretos (e a classe certa de cada perfil)")
    void deveFazerLogin() {
        negocio.cadastrarUsuario(novoCliente());
        negocio.cadastrarUsuario(new Funcionario("Bia", "bia@loja.com", "222.222.222-22", "f123"));
        negocio.cadastrarUsuario(new Administrador("Caio", "caio@loja.com", "333.333.333-33", "a123"));

        assertInstanceOf(Cliente.class, negocio.realizarLogin("ana@loja.com", "senha1"));
        assertInstanceOf(Funcionario.class, negocio.realizarLogin("bia@loja.com", "f123"));
        assertInstanceOf(Administrador.class, negocio.realizarLogin("CAIO@loja.com", "a123"));
    }

    @Test
    @DisplayName("realizarLogin deve devolver null com senha errada ou e-mail desconhecido")
    void deveRecusarLoginInvalido() {
        Cliente cliente = novoCliente();
        negocio.cadastrarUsuario(cliente);
        int id = repositorio.idGerado(cliente);

        assertNull(negocio.realizarLogin("ana@loja.com", "errada"));
        assertNull(negocio.realizarLogin("naoexiste@loja.com", "senha1"));

        negocio.desativaUsuario(id);
        assertNotNull(negocio.buscarUsuario(id), "desativar não apaga o usuário");
    }
}