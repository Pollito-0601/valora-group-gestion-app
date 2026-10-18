package com.valoragroup.infraestructura.seguridad;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TokenBlacklistService {

    public static final ConcurrentHashMap.KeySetView<String, Boolean> blacklist = ConcurrentHashMap.newKeySet();

    public void addTokenToBlacklist(String token) {
        blacklist.add(token);
    }

    public boolean estaRevocado(String token) {
        return blacklist.contains(token);
    }

    @Scheduled (cron = "0 0 */2 * * *")
    public void limpiarTokensExpirados() {
        blacklist.clear();
    }
}
