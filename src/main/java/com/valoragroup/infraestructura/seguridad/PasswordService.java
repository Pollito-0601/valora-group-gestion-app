package com.valoragroup.infraestructura.seguridad;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class PasswordService {
    private static final String caracteres = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()-_=+[{]};:,<.>/?";
    private static final SecureRandom sr = new SecureRandom();

    public static String generarConstrasena(){
        List<Character> listaContrasena = new ArrayList<>();
        for(int i = 0; i < 10; i++){
            listaContrasena.add(caracteres.charAt(sr.nextInt(caracteres.length())));
        }
        StringBuilder contrasena = new StringBuilder();
        for (char c : listaContrasena){
            contrasena.append(c);
        }
        return contrasena.toString();
    }
}
