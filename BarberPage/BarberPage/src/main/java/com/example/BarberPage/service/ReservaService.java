package com.example.BarberPage.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.BarberPage.DTO.ReservaDTO;
import com.example.BarberPage.model.Reserva;
import com.example.BarberPage.model.Usuario;
import com.example.BarberPage.repository.ReservaRepository;
import com.example.BarberPage.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<ReservaDTO> obtenerReservas() {
        return reservaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public ReservaDTO buscarPorId(Integer id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada con el id: " + id));
        return convertirADTO(reserva);
    }

    public ReservaDTO guardar(Reserva nuevaReserva) {
        if (nuevaReserva.getUsuario() == null || nuevaReserva.getUsuario().getId() == null) {
            throw new RuntimeException("Debes iniciar sesión para realizar una reserva");
        }

        LocalDate hoy = LocalDate.now(ZoneId.of("America/Santiago"));
        if (nuevaReserva.getFechaReserva().isBefore(hoy)) {
            throw new RuntimeException("No puedes agendar una reserva en una fecha pasada");
        }

        boolean horarioOcupado = reservaRepository
                .existsByFechaReservaAndHoraReservaAndEstadoNot(
                        nuevaReserva.getFechaReserva(),
                        nuevaReserva.getHoraReserva(),
                        "CANCELADA"
                );

        if (horarioOcupado) {
            throw new RuntimeException("Esa fecha y hora ya están reservadas. Por favor elige otro horario.");
        }

        Usuario usuario = usuarioRepository.findById(nuevaReserva.getUsuario().getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con el id: " + nuevaReserva.getUsuario().getId()));
        nuevaReserva.setUsuario(usuario);

        if (nuevaReserva.getDetallesReserva() != null) {
            nuevaReserva.getDetallesReserva().forEach(detalle -> detalle.setReserva(nuevaReserva));
        }

        Reserva reservaGuardada = reservaRepository.save(nuevaReserva);
        return convertirADTO(reservaGuardada);
    }
    public Reserva actualizarReserva(Integer id, Reserva reservaActualizada) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encuentra la reserva con el id: " + id));
        if (reservaActualizada.getFechaReserva() != null) {
            reserva.setFechaReserva(reservaActualizada.getFechaReserva());
        }
        if (reservaActualizada.getHoraReserva() != null) {
            reserva.setHoraReserva(reservaActualizada.getHoraReserva());
        }
        if (reservaActualizada.getEstado() != null) {
            reserva.setEstado(reservaActualizada.getEstado());
        }
        if (reservaActualizada.getComentarios() != null) {
            reserva.setComentarios(reservaActualizada.getComentarios());
        }
        if (reservaActualizada.getUsuario() != null) {
            reserva.setUsuario(reservaActualizada.getUsuario());
        }
        return reservaRepository.save(reserva);
    }

    public String eliminar(Integer id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede eliminar, la reserva no existe con el id: " + id));
        reservaRepository.delete(reserva);
        return "Reserva eliminada exitosamente";
    }

    public List<ReservaDTO> obtenerReservasPorUsuario(Integer usuarioId) {
    return reservaRepository.findByUsuarioIdOrderByFechaReservaDescHoraReservaDesc(usuarioId)
            .stream()
            .map(this::convertirADTO)
            .toList();
    }

    public ReservaDTO cambiarEstado(Integer id, String nuevoEstado) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encuentra la reserva con el id: " + id));
        reserva.setEstado(nuevoEstado.trim().toUpperCase());
        Reserva reservaGuardada = reservaRepository.save(reserva);
        return convertirADTO(reservaGuardada);
    }

    public ReservaDTO convertirADTO(Reserva reserva) {
        ReservaDTO dto = new ReservaDTO();
        dto.setId(reserva.getId());
        dto.setFechaReserva(reserva.getFechaReserva());
        dto.setHoraReserva(reserva.getHoraReserva());
        dto.setEstado(reserva.getEstado());
        dto.setComentarios(reserva.getComentarios());

        if (reserva.getUsuario() != null) {
            dto.setUsuarioNombre(reserva.getUsuario().getNombreCompleto());
        }
        if (reserva.getDetallesReserva() != null && !reserva.getDetallesReserva().isEmpty()) {
            dto.setServicios(reserva.getDetallesReserva().stream()
                    .filter(detalle -> detalle.getServicio() != null)
                    .map(detalle -> detalle.getServicio().getNombreServicios())
                    .toList());
        }
        if (reserva.getPago() != null) {
            dto.setEstadoPago(reserva.getPago().getEstadoPago());
        }
        return dto;
    }
}