package sn.edu.ept.testjpa;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * Cree l'EntityManagerFactory "DvdPU". Le mot de passe MySQL n'est pas ecrit dans
 * persistence.xml : il est lu dans la variable d'environnement DB_PASSWORD.
 */
public final class JpaUtil {
    private JpaUtil() {}

    public static EntityManagerFactory createEmf() {
        Map<String, Object> props = new HashMap<>();
        String pwd = System.getenv("DB_PASSWORD");
        if (pwd != null) props.put("jakarta.persistence.jdbc.password", pwd);
        return Persistence.createEntityManagerFactory("DvdPU", props);
    }
}
