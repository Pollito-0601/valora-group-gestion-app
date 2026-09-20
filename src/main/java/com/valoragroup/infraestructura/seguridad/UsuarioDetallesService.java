package com.valoragroup.infraestructura.seguridad;

import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRolRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Service
public class UsuarioDetallesService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;

    public UsuarioDetallesService(UsuarioRepository usuarioRepository, UsuarioRolRepository usuarioRolRepository) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioRolRepository = usuarioRolRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        return usuarioRepository.findByCorreo(username)
                .map(usuario -> new UsuarioPrincipal(usuario, usuarioRolRepository.findByUsuarioId(usuario.getId())
                        .stream()
                        .map(usuarioRol -> new SimpleGrantedAuthority("ROLE_" + usuarioRol.getRol().getNombre()))
                        .toList()))
                .orElseThrow(() -> new UsernameNotFoundException("No existe un usuario registrado con este correo"));
    }
}