package com.valoragroup.infraestructura.seguridad;

import java.util.ArrayList;
import java.util.List;

import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRolRepository;
import com.valoragroup.dominio.RolPermiso;
import com.valoragroup.infraestructura.persistencia.RolPermisoRepository;
import com.valoragroup.dominio.enums.EstadoRol;
import com.valoragroup.dominio.enums.EstadoPermiso;

import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioDetallesService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final RolPermisoRepository rolPermisoRepository;

    public UsuarioDetallesService(UsuarioRepository usuarioRepository, UsuarioRolRepository usuarioRolRepository, RolPermisoRepository rolPermisoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioRolRepository = usuarioRolRepository;
        this.rolPermisoRepository = rolPermisoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        return usuarioRepository.findByCorreo(username)
                .map(usuario -> new UsuarioPrincipal(usuario, usuarioRolRepository.findByUsuarioId(usuario.getId())
                .stream()
                .flatMap(usuarioRol -> {
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    if(usuarioRol.getRol().getEstado() == EstadoRol.INACTIVO){
                        return authorities.stream();
                    }
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + usuarioRol.getRol().getNombre()));
                    for (RolPermiso rolPermiso : rolPermisoRepository.findByRolId(usuarioRol.getRol().getId())) {
                        if(rolPermiso.getPermiso().getEstado() == EstadoPermiso.ACTIVO){
                            authorities.add(new SimpleGrantedAuthority(rolPermiso.getPermiso().getNombre()));
                        }
                    };
                    return authorities.stream();
                })
                .toList()))
                .orElseThrow(() -> new UsernameNotFoundException("No existe un usuario registrado con este correo"));
        
    }
}