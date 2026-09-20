package com.valoragroup.aplicacion;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.presentacion.dto.RolRequest;
import com.valoragroup.presentacion.dto.RolResponse;
import com.valoragroup.dominio.Rol;
import com.valoragroup.dominio.enums.EstadoRol;

@Service 
public class RolService {
    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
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
}
