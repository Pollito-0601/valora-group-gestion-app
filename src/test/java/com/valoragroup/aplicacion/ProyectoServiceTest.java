package com.valoragroup.aplicacion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import java.util.Optional;
import java.time.LocalDate;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;

import com.valoragroup.infraestructura.persistencia.ProyectoRepository;
import com.valoragroup.presentacion.dto.ActualizarAvanceRequest;
import com.valoragroup.dominio.Proyecto;
import com.valoragroup.dominio.enums.EstadoProyecto;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {
    
    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks 
    private ProyectoService proyectoService;

    @Test
    @DisplayName("Debe lanzar excepción en caso de pasar de PENDIENTE a FINALIZADO directamente")
    void cambiarPendienteAFinalizadoDirectamente() {
        UUID id = UUID.randomUUID();
        Proyecto proyecto = new Proyecto(null, null, "Proyecto Test", LocalDate.now());
        proyecto.setEstado(EstadoProyecto.PENDIENTE);

        when(proyectoRepository.findById(id)).thenReturn(Optional.of(proyecto));

        ActualizarAvanceRequest request = new ActualizarAvanceRequest(EstadoProyecto.FINALIZADO, (short) 100, "Directamente finalizado");

        assertThrows(OperacionInvalidaException.class, () -> {
            proyectoService.actualizarAvance(id, request);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción si se finaliza un proyecto con avance menor a 100%")
    void finalizadoSinProgresoCompleto() {
        UUID id = UUID.randomUUID();
        Proyecto proyecto = new Proyecto(null, null, "Proyecto Test", LocalDate.now());
        proyecto.setEstado(EstadoProyecto.EN_PROGRESO);
        
        when(proyectoRepository.findById(id)).thenReturn(Optional.of(proyecto));

        ActualizarAvanceRequest request = new ActualizarAvanceRequest(EstadoProyecto.FINALIZADO, (short) 90, "Casi listo");

        assertThrows(OperacionInvalidaException.class, () -> {
            proyectoService.actualizarAvance(id, request);
        });
    }
}
