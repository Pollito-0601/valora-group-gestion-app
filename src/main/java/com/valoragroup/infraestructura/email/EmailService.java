package com.valoragroup.infraestructura.email;

import org.springframework.stereotype.Service;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

@Service
public class EmailService {

    private final MailSender mailSender;

    public EmailService(MailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarContrasena(String destinatario, String contrasena) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destinatario);
        mensaje.setSubject("Nuevas credenciales Acceso - Valora Group");
        mensaje.setText("Hola, esperamos que te encuentres super bien.\n\nAqui te dejamos la contraseña temporal que hemos generado para tí:\n\n    Correo registrado: " + destinatario + "\n    Contraseña temporal: " + contrasena + "\n\nPor favor, recuerda cambiar tu contraseña temporal una vez que inicies sesión en la aplicación para que puedas hacer uso de ella.\n\n¡Gracias por confiar en Valora Group!");
        mailSender.send(mensaje);
    }

    public void enviarRestablecimientoContrasena(String destinatario, String contrasenaTemporal) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destinatario);
        mensaje.setSubject("Restablecimiento de contraseña - Valora Group");
        mensaje.setText("Hola,\n\nRecibimos una solicitud para restablecer tu contraseña en Valora Group.\n\n    Correo registrado: " + destinatario + "\n    Nueva contraseña temporal: " + contrasenaTemporal + "\n\nPor seguridad, al iniciar sesión con esta contraseña temporal se te pedirá cambiarla inmediatamente.\n\nSi no solicitaste este cambio, contacta a un administrador.");
        mailSender.send(mensaje);
    }
}
