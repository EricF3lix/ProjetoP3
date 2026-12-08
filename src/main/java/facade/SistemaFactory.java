package facade;

import business.cruds.GerenciamentoCategoria;
import business.cruds.GerenciamentoContratos;
import business.cruds.GerenciamentoFornecedor;
import business.cruds.GerenciamentoItens;
import business.cruds.GerenciamentoMultas;
import business.cruds.GerenciamentoUsuarios;
import business.interfaces.IGerenciamentoCategoria;
import business.interfaces.IGerenciamentoContratos;
import business.interfaces.IGerenciamentoFornecedor;
import business.interfaces.IGerenciamentoItens;
import business.interfaces.IGerenciamentoMultas;
import business.interfaces.IGerenciamentoUsuarios;
import business.relatorios.GeradorRelatorios;
import business.relatorios.IRelatorios;
import entidades.Administrador;
import repositories.JPACategoriaRepositorioDAO;
import repositories.JPAContratoRepositorioDAO;
import repositories.JPAFornecedorRepositorioDAO;
import repositories.JPAItemRepositorioDAO;
import repositories.JPAMultaRepositorioDAO;
import repositories.JPAUsuarioRepositorioDAO;

public final class SistemaFactory {

    private static final String EMAIL_ADMIN_PADRAO = "adm@loja.com";

    private SistemaFactory() {
    }

    public static SistemaFacade criar() {

        // REPOSITÓRIOS
        JPAUsuarioRepositorioDAO    usuarioRepositorio    = new JPAUsuarioRepositorioDAO();
        JPACategoriaRepositorioDAO  categoriaRepositorio  = new JPACategoriaRepositorioDAO();
        JPAFornecedorRepositorioDAO fornecedorRepositorio = new JPAFornecedorRepositorioDAO();
        JPAItemRepositorioDAO       itemRepositorio       = new JPAItemRepositorioDAO();
        JPAContratoRepositorioDAO   contratoRepositorio   = new JPAContratoRepositorioDAO();
        JPAMultaRepositorioDAO      multaRepositorio      = new JPAMultaRepositorioDAO();

        // CAMADA DE NEGÓCIO
        IGerenciamentoContratos  gerenciamentoContratos  = new GerenciamentoContratos(contratoRepositorio, itemRepositorio, multaRepositorio);
        IGerenciamentoUsuarios   gerenciamentoUsuarios   = new GerenciamentoUsuarios(usuarioRepositorio, gerenciamentoContratos);
        IGerenciamentoCategoria  gerenciamentoCategoria  = new GerenciamentoCategoria(categoriaRepositorio);
        IGerenciamentoFornecedor gerenciamentoFornecedor = new GerenciamentoFornecedor(fornecedorRepositorio);
        IGerenciamentoItens      gerenciamentoItens      = new GerenciamentoItens(itemRepositorio);
        IGerenciamentoMultas gerenciamentoMultas = new GerenciamentoMultas(multaRepositorio, contratoRepositorio);

        IRelatorios geradorRelatorios = new GeradorRelatorios(gerenciamentoContratos, gerenciamentoUsuarios);

        // FACADE
        SistemaFacade sistema = new SistemaFacade(
                gerenciamentoUsuarios, gerenciamentoContratos, gerenciamentoItens,
                gerenciamentoCategoria, gerenciamentoFornecedor, gerenciamentoMultas,
                geradorRelatorios);

        criarAdminPadrao(sistema);
        return sistema;
    }

    public static void criarAdminPadrao(SistemaFacade sistema) {
        if (sistema == null) {
            return;
        }
        if (sistema.buscarUsuarioPorEmail(EMAIL_ADMIN_PADRAO) == null) {
            Administrador admin = new Administrador(
                    "Administrador",
                    EMAIL_ADMIN_PADRAO,
                    "000.000.000-00",
                    "123");
            sistema.cadastrarUsuario(admin);
        }
    }
}