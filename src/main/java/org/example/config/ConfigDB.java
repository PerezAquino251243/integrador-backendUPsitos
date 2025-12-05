package org.example.config; // Paquete donde se encuentra esta clase

// Importaciones necesarias para la conexión a la base de datos
import com.zaxxer.hikari.HikariConfig;      // Clase para configurar HikariCP
import com.zaxxer.hikari.HikariDataSource; // DataSource con pool de conexiones
import io.github.cdimascio.dotenv.Dotenv;   // Librería para leer el archivo .env

import javax.sql.DataSource; // Interfaz estándar para fuentes de datos JDBC

/**
 * Clase encargada de la configuración y administración de la conexión
 * a la base de datos utilizando HikariCP y variables de entorno (.env).
 */
public class ConfigDB {

    // Instancia estática del DataSource para aplicar el patrón Singleton
    private static HikariDataSource dataSource;

    /**
     * Obtiene la instancia del DataSource configurado.
     * Si aún no ha sido creado, lo inicializa con los datos del archivo .env
     *
     * @return instancia de {@link DataSource} configurada para MySQL
     */
    public static DataSource getDataSource() {

        // Verifica si el DataSource todavía no ha sido inicializado
        if (dataSource == null) {

            // Carga las variables de entorno desde el archivo .env
            Dotenv dotenv = Dotenv.load();

            // Obtiene el host de la base de datos
            String host = dotenv.get("DB_HOST");

            // Obtiene el puerto de conexión
            String port = dotenv.get("DB_PORT");

            // Obtiene el nombre del esquema (base de datos)
            String dbName = dotenv.get("DB_SCHEMA");

            // Obtiene el usuario de la base de datos
            String user = dotenv.get("DB_USER");

            // Obtiene la contraseña del usuario
            String password = dotenv.get("DB_PASS");

            // Construye la URL de conexión JDBC para MySQL
            String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName;

            // Crea el objeto de configuración de HikariCP
            HikariConfig conf = new HikariConfig();

            // Asigna la URL de conexión
            conf.setJdbcUrl(url);

            // Asigna el usuario de la base de datos
            conf.setUsername(user);

            // Asigna la contraseña de la base de datos
            conf.setPassword(password);

            // Define el driver JDBC de MySQL
            conf.setDriverClassName("com.mysql.jdbc.Driver");

            // Inicializa el DataSource usando la configuración establecida
            dataSource = new HikariDataSource(conf);
        }

        // Retorna el DataSource ya creado o recién inicializado
        return dataSource;
    }
}
