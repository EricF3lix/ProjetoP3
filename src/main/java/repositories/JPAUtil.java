package repositories;

import java.util.Map;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JPAUtil {

    private static final EntityManagerFactory emf = criarFactory();

    private JPAUtil() {
    }

    private static EntityManagerFactory criarFactory() {
        String senha = Dotenv.configure().ignoreIfMissing().load().get("DB_PASSWORD");
        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException("Senha incorreta");
        }
        return Persistence.createEntityManagerFactory(
                "loja-aluga-de-um-tudo",
                Map.of("jakarta.persistence.jdbc.password", senha));
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}