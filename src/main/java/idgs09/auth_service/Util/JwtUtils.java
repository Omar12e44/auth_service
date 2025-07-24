package idgs09.auth_service.Util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import idgs09.auth_service.Service.TokenBlacklistService;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
    
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private int jwtExpirationMs;
    
    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    public String generateJwtToken(String username) {
        try {
            System.out.println("🔧 Generando JWT para usuario: " + username);
            String token = Jwts.builder()
                    .setSubject(username)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
            System.out.println("✅ JWT generado exitosamente");
            return token;
        } catch (Exception e) {
            System.out.println("❌ Error generando JWT: " + e.getMessage());
            throw e;
        }
    }

    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateJwtToken(String authToken) {
        try {
            // PRIMERO: Verificar si el token está en blacklist
            if (tokenBlacklistService.isTokenBlacklisted(authToken)) {
                System.out.println("🚫 Token rechazado: está en blacklist");
                return false;
            }
            
            // SEGUNDO: Validar la estructura y expiración del token
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(authToken);
            
            System.out.println("✅ Token válido y no está en blacklist");
            return true;
            
        } catch (ExpiredJwtException e) {
            System.out.println("⏰ Token expirado: " + e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            System.out.println("❌ Token no soportado: " + e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            System.out.println("❌ Token malformado: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Token vacío: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("❌ Error validando JWT: " + e.getMessage());
            return false;
        }
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }
}