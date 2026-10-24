package com.valoragroup.aplicacion;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.valoragroup.infraestructura.persistencia.PermisoRepository;
import com.valoragroup.presentacion.dto.PermisoRequest;
import com.valoragroup.presentacion.dto.PermisoResponse;
import com.valoragroup.dominio.Permiso;
import com.valoragroup.dominio.enums.EstadoPermiso;

@Service 
public class PermisoService {
    private final PermisoRepository permisoRepository;

    public PermisoService(PermisoRepository permisoRepository) {
        this.permisoRepository = permisoRepository;
    }

    public PermisoResponse crear(PermisoRequest request){
        Permiso permiso = new Permiso(request.nombre(), request.modulo());
        permiso.setDescripcion(request.descripcion());

        Permiso guardado = permisoRepository.save(permiso);

        return new PermisoResponse(guardado.getId(), guardado.getNombre(), guardado.getDescripcion(), guardado.getModulo(), guardado.getEstado());        
    }

    public List<PermisoResponse> listarTodos(){
        return permisoRepository.findAll()
                .stream()
                .map(permiso -> new PermisoResponse(permiso.getId(), permiso.getNombre(), permiso.getDescripcion(), permiso.getModulo(), permiso.getEstado()))
                .toList();
    }  
    
    public PermisoResponse buscarPorId(UUID id){
        Permiso permiso = permisoRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Permiso no encontrado"));

        return new PermisoResponse(permiso.getId(), permiso.getNombre(), permiso.getDescripcion(), permiso.getModulo(), permiso.getEstado());
    }

    public PermisoResponse desactivar(UUID id){
        Permiso permiso = permisoRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Permiso no encontrado"));

        permiso.setEstado(EstadoPermiso.INACTIVO);
        Permiso actualizado = permisoRepository.save(permiso);

        return new PermisoResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getDescripcion(), actualizado.getModulo(), actualizado.getEstado());
    }

    public PermisoResponse actualizar(PermisoRequest request, UUID id){
        Permiso permiso = permisoRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Permiso no encontrado"));

        permiso.setNombre(request.nombre());
        permiso.setDescripcion(request.descripcion());
        permiso.setModulo(request.modulo());

        Permiso actualizado = permisoRepository.save(permiso);

        return new PermisoResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getDescripcion(), actualizado.getModulo(), actualizado.getEstado());
    }
}
