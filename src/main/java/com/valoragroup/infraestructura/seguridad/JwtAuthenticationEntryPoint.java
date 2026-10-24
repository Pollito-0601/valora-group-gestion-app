package com.valoragroup.infraestructura.seguridad;

import com.valoragroup.presentacion.dto.ErrorResponse;

import org.springframework.stereotype.Component;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.MediaType;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

import tools.jackson.databind.json.JsonMapper;

@Component 
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint{
    
    private final JsonMapper jsonMapper = new JsonMapper();

    @Override 
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        ErrorResponse error = new ErrorResponse("No estás autenticado o tu token no es valido", LocalDateTime.now(), request.getRequestURI(), 401);

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(jsonMapper.writeValueAsString(error));
    }
}
