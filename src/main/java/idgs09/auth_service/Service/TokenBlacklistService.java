package idgs09.auth_service.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import idgs09.auth_service.Util.JwtUtil;



@Service
public class TokenBlacklistService {

    // Usar ConcurrentHashMap para thread-safety
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public void blacklistToken(String token) {
        blacklistedTokens.add(token);
        try {
            String role = jwtUtil.extractRole(token);
            System.out.println("🚫 Token agregado a blacklist (Role: " + role + "): " + token.substring(0, 20) + "...");
        } catch (Exception e) {
            System.out.println("🚫 Token agregado a blacklist: " + token.substring(0, 20) + "...");
        }
    }
    
    public boolean isTokenBlacklisted(String token) {
        boolean isBlacklisted = blacklistedTokens.contains(token);
        if (isBlacklisted) {
            System.out.println("⚠️ Token encontrado en blacklist");
        }
        return isBlacklisted;
    }
    
    public void clearExpiredTokens() {
        // Implementar lógica para limpiar tokens expirados
        System.out.println("🧹 Limpiando tokens expirados...");
    }
    
    public int getBlacklistSize() {
        return blacklistedTokens.size();
    }
    
    // Métodos adicionales para roles
    public boolean hasRole(String token, String role) {
        if (isTokenBlacklisted(token)) {
            return false;
        }
        try {
            String tokenRole = jwtUtil.extractRole(token);
            return role.equals(tokenRole);
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isAdmin(String token) {
        return hasRole(token, "admin");
    }
    
    public boolean isProfesor(String token) {
        return hasRole(token, "profesor");
    }
    
    public boolean isAlumno(String token) {
        return hasRole(token, "alumno");
    }
}