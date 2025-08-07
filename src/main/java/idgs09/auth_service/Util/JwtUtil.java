package idgs09.auth_service.Util;

import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    public String extractRole(String token) {
        // Implementa aquí la lógica real para extraer el rol del token JWT
        // Por ahora, solo retorna un valor de ejemplo
        return "alumno";
    }
}
