package com.valoragroup.aplicacion;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.presentacion.dto.RolRequest;
import com.valoragroup.presentacion.dto.RolResponse;
import com.valoragroup.presentacion.dto.AsignarPermisosRequest;
import com.valoragroup.dominio.Permiso;
import com.valoragroup.dominio.RolPermiso;
import com.valoragroup.infraestructura.persistencia.RolPermisoRepository;
import com.valoragroup.infraestructura.persistencia.PermisoRepository;

import com.valoragroup.dominio.Rol;
import com.valoragroup.dominio.enums.EstadoRol;

@Service 
public class RolService {
    private final RolRepository rolRepository;
    private final RolPermisoRepository rolPermisoRepository;
    private final PermisoRepository permisoRepository;

    public RolService(RolRepository rolRepository, RolPermisoRepository rolPermisoRepository, PermisoRepository permisoRepository) {
        this.rolRepository = rolRepository;
        this.rolPermisoRepository = rolPermisoRepository;
        this.permisoRepository = permisoRepository;
    }

    public RolResponse crear(RolRequest request){
        Rol rol = new Rol(request.nombre());
        rol.setDescripcion(request.descripcion());

        Rol guardado = rolRepository.save(rol);

        return new RolResponse(guardado.getId(), guardado.getNombre(), guardado.getDescripcion(), guardado.getEstado());
    }

    public List<RolResponse> listarTodos(){
        return rolRepository.findAll()
                .stream()
                .map(rol -> new RolResponse(rol.getId(), rol.getNombre(), rol.getDescripcion(), rol.getEstado()))
                .toList();
    }

    public RolResponse buscarPorId(UUID id){
        Rol rol = rolRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado"));

        return new RolResponse(rol.getId(), rol.getNombre(), rol.getDescripcion(), rol.getEstado());
    }

    public RolResponse desactivar(UUID id){
        Rol rol = rolRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado"));

        rol.setEstado(EstadoRol.INACTIVO);
        Rol actualizado = rolRepository.save(rol);

        return new RolResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getDescripcion(), actualizado.getEstado());
    }

    public RolResponse actualizar(RolRequest request, UUID id) {
        Rol rol = rolRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado"));

        rol.setNombre(request.nombre());
        rol.setDescripcion(request.descripcion());

        Rol actualizado = rolRepository.save(rol);

        return new RolResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getDescripcion(), actualizado.getEstado());
    }

    @Transactional 
    public void asignarPermisos(UUID rolId, AsignarPermisosRequest request){
        Rol rol = rolRepository.findById(rolId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado"));

        rolPermisoRepository.deleteByRolId(rol.getId());

        for (UUID permisoId : request.permisosIds()) {
            Permiso permiso = permisoRepository.findById(permisoId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Permiso no encontrado con ID: " + permisoId));

            rolPermisoRepository.save(new RolPermiso(rol, permiso));
        }
    }
}
