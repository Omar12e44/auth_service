package idgs09.auth_service.Service;

import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

        // Usar ConcurrentHashMap para thread-safety
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();
    
    public void blacklistToken(String token) {
        blacklistedTokens.add(token);
        System.out.println("🚫 Token agregado a blacklist: " + token.substring(0, 20) + "...");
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
    
}
