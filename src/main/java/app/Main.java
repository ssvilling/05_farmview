package app;

import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import app.exceptions.ApiException;
import app.security.daos.SecurityDAO;
import app.security.enums.Role;
import app.utils.Utils;
import jakarta.persistence.EntityManagerFactory;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        ApplicationConfig.startServer(7070, emf);

        String username = Utils.getPropertyValue("OWNER_USERNAME", "config.properties");
        String password = Utils.getPropertyValue("OWNER_PASSWORD", "config.properties");

        SecurityDAO securityDAO = new SecurityDAO(emf);
        try {
            securityDAO.createUser(username, password, Role.OWNER);
        } catch (ApiException e) {
            if (e.getCode() != 409) { throw e; }
        }
    }
}