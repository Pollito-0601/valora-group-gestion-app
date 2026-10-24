package com.valoragroup.infraestructura.seguridad;

import java.util.concurrent.ConcurrentHashMap;
import java.time.Instant;
import java.time.Duration;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TokenBlacklistService {

    private static final ConcurrentHashMap<String, Instant> blacklist = new ConcurrentHashMap<>();
    private final JwtService jwtService;

    public TokenBlacklistService(JwtService jwtService){
        this.jwtService = jwtService;
    }

    public void addTokenToBlacklist(String token) {
        try {
            blacklist.put(token, jwtService.extraerFechaExpiracion(token));
        } catch (Exception e){
            blacklist.put(token, Instant.now().plus(Duration.ofHours(1)));
        }
    }

    public boolean estaRevocado(String token) {
        return blacklist.containsKey(token);
    }

    @Scheduled (cron = "0 0 */2 * * *")
    public void limpiarTokensExpirados() {
        blacklist.entrySet().removeIf(entry -> entry.getValue().isBefore(Instant.now()));
    }
}
