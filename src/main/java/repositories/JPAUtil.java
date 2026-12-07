package repositories;

import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JPAUtil {

    private static final EntityManagerFactory emf = criarFactory();

    private JPAUtil() {
    }

    private static EntityManagerFactory criarFactory() {
        String senha = System.getenv("DB_PASSWORD");
        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException("Defina a variável de ambiente DB_PASSWORD");
        }
        return Persistence.createEntityManagerFactory(
                "loja-aluga-de-um-tudo",
                Map.of("jakarta.persistence.jdbc.password", senha));
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}