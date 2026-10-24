package com.valoragroup.infraestructura.seguridad;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class TokenBlacklistServiceTest {
    
    @Mock 
    private JwtService jwtService;
    private TokenBlacklistService blacklistService;

    @BeforeEach
    void setUp() {
        blacklistService = new TokenBlacklistService(jwtService);
    }

    @Test 
    void debeRegistrarTokenEnBlacklistYDetectarComoRevocado() {
        String token = "randomToken";

        when(jwtService.extraerFechaExpiracion(token)).thenReturn(Instant.now().plus(1, ChronoUnit.HOURS));

        blacklistService.addTokenToBlacklist(token);

        assertTrue(blacklistService.estaRevocado(token));

        assertFalse(blacklistService.estaRevocado("otroToken"));
    }

    @Test 
    void limpiarTokensExpiradosDebeEliminarSoloTokensExpirados() {
        String tokenVencido = "token.vencido";
        String tokenValido = "token.valido";

        when(jwtService.extraerFechaExpiracion(tokenVencido)).thenReturn(Instant.now().minus(10, ChronoUnit.MINUTES));
        when(jwtService.extraerFechaExpiracion(tokenValido)).thenReturn(Instant.now().plus(30, ChronoUnit.MINUTES));

        blacklistService.addTokenToBlacklist(tokenVencido);
        blacklistService.addTokenToBlacklist(tokenValido);

        blacklistService.limpiarTokensExpirados();

        assertFalse(blacklistService.estaRevocado(tokenVencido), "El token debio ser eliminado");
        assertTrue(blacklistService.estaRevocado(tokenValido), "El token valido debe permanecer en la lista negra");
    }
}
