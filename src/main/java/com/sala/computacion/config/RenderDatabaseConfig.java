package com.sala.computacion.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Render.com entrega la variable DATABASE_URL en formato:
 *   postgres://usuario:contrasena@host:puerto/basedatos
 *
 * Spring Boot necesita JDBC_DATABASE_URL en formato:
 *   jdbc:postgresql://host:puerto/basedatos?user=usuario&password=contrasena
 *
 * Esta clase hace la conversión automáticamente al arrancar en producción.
 */
@Configuration
@Profile("prod")
public class RenderDatabaseConfig {

    @PostConstruct
    public void convertDatabaseUrl() {
        String databaseUrl = System.getenv("DATABASE_URL");

        if (databaseUrl != null && databaseUrl.startsWith("postgres://")) {
            // postgres://user:password@host:port/database
            String withoutPrefix = databaseUrl.substring("postgres://".length());

            // Separar credenciales del resto
            String[] atSplit = withoutPrefix.split("@", 2);
            String credentials = atSplit[0];
            String hostAndDb = atSplit[1];

            String[] credParts = credentials.split(":", 2);
            String user = credParts[0];
            String password = credParts[1];

            // Construir JDBC URL
            String jdbcUrl = "jdbc:postgresql://" + hostAndDb;

            // Inyectar como propiedades del sistema para que Spring las lea
            System.setProperty("JDBC_DATABASE_URL", jdbcUrl);
            System.setProperty("DATABASE_USERNAME", user);
            System.setProperty("DATABASE_PASSWORD", password);
        }
    }
}
