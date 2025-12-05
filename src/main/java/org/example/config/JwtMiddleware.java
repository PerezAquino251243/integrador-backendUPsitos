package org.example.config; // Paquete donde se encuentra esta clase

// Importaciones necesarias para el funcionamiento del middleware
import io.javalin.http.Context;   // Representa la petición y la respuesta HTTP
import io.javalin.http.Handler;   // Interfaz que permite crear middlewares en Javalin
import io.jsonwebtoken.JwtException; // Excepción para errores relacionados con JWT
import org.jetbrains.annotations.NotNull; // Anotación que indica que un valor no puede ser null

/**
 * Middleware encargado de validar el token JWT en cada petición protegida.
 * <p>
 * Este middleware intercepta las solicitudes entrantes, extrae el token
 * desde el encabezado Authorization y valida su autenticidad mediante
 * el TokenManager.
 * </p>
 */
public class JwtMiddleware implements Handler {

    // Instancia del administrador de tokens
    private final TokenManager tokenManager;

    /**
     * Constructor del middleware JWT.
     *
     * @param tokenManager instancia encargada de validar los tokens JWT
     */
    public JwtMiddleware(TokenManager tokenManager) {
        this.tokenManager = tokenManager; // Asigna el administrador de tokens
    }

    /**
     * Método que se ejecuta automáticamente en cada solicitud interceptada.
     * <p>
     * Valida que el token JWT y el identificador del usuario estén presentes
     * y que el token sea válido.
     * </p>
     *
     * @param ctx contexto de la petición HTTP
     * @throws Exception en caso de error inesperado
     */
    @Override
    public void handle(@NotNull Context ctx) throws Exception {

        // Obtiene el encabezado Authorization de la petición
        String authHeader = ctx.header("Authorization");

        // Obtiene el encabezado User-Id de la petición
        String userIdHeader = ctx.header("User-Id");

        // Valida que ambos encabezados existan y que el token tenga el formato correcto
        if (authHeader == null || !authHeader.startsWith("Bearer ") || userIdHeader == null) {

            // Devuelve el estado 401 (No autorizado) si faltan datos
            ctx.status(401).result("Token de autorización o User-Id no proporcionado.");

            // Finaliza la ejecución del middleware
            return;
        }

        // Extrae únicamente el token quitando el prefijo "Bearer "
        String token = authHeader.substring(7);

        try {
            // Valida el token contra el identificador del usuario
            tokenManager.validateToken(token, userIdHeader);

        } catch (JwtException e) {
            // Se ejecuta si el token es inválido o está expirado
            ctx.status(401).result("Token inválido o expirado: " + e.getMessage());

        } catch (Exception e) {
            // Se ejecuta ante cualquier otro error interno
            ctx.status(500).result("Error interno al validar el token.");
        }
    }
}
