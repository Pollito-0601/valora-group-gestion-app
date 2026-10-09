package com.valoragroup.infraestructura.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRolRepository;
import com.valoragroup.aplicacion.RecursoNoEncontradoException;
import com.valoragroup.dominio.Usuario;
import com.valoragroup.dominio.Rol;
import com.valoragroup.dominio.UsuarioRol;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;

    public DataInitializer(UsuarioRepository usuarioRepository, RolRepository rolRepository, UsuarioRolRepository usuarioRolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.usuarioRolRepository = usuarioRolRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    @Transactional 
    public void run(String... args) throws Exception {
        if (!usuarioRepository.existsByCorreo(adminEmail)) {
            Rol adminRol = rolRepository.findByNombre("JEFE")
                                        .orElseThrow(()-> new RecursoNoEncontradoException("El rol ADMIN no existe en la base de datos."));
            Usuario adminUsuario = new Usuario("Administrador", adminEmail, passwordEncoder.encode(adminPassword));
            usuarioRepository.save(adminUsuario);
            UsuarioRol usuarioRol = new UsuarioRol(adminUsuario, adminRol);
            usuarioRolRepository.save(usuarioRol);
            System.out.println("Usuario administrador creado: " + adminEmail);
        }
    }

}
