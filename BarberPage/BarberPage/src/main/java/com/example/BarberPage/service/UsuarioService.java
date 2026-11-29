package com.example.BarberPage.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.BarberPage.DTO.UsuarioDTO;
import com.example.BarberPage.model.Rol;
import com.example.BarberPage.model.Usuario;
import com.example.BarberPage.repository.RolRepository;
import com.example.BarberPage.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public List<UsuarioDTO> obtenerUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public UsuarioDTO buscarPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con el id: " + id));
        return convertirADTO(usuario);
    }

    public UsuarioDTO guardar(Usuario nuevoUsuario) {
        if (usuarioRepository.findByEmail(nuevoUsuario.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe una cuenta registrada con ese correo");
        }

        if (nuevoUsuario.getRol() == null) {
            Rol rolCliente = rolRepository.findByNombreRol("CLIENTE")
                    .orElseGet(() -> {
                        Rol nuevoRol = new Rol();
                        nuevoRol.setNombreRol("CLIENTE");
                        return rolRepository.save(nuevoRol);
                    });
            nuevoUsuario.setRol(rolCliente);
        }

        nuevoUsuario.setContrasena(passwordEncoder.encode(nuevoUsuario.getContrasena()));

        Usuario usuarioGuardado = usuarioRepository.save(nuevoUsuario);
        return convertirADTO(usuarioGuardado);
    }

    public UsuarioDTO login(String email, String contrasena) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(contrasena, usuario.getContrasena())) {
            throw new RuntimeException("Correo o contraseña incorrectos");
        }

        return convertirADTO(usuario);
    }

    public Usuario actualizarUsuario(Integer id, Usuario usuarioActualizado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encuentra el usuario con el id: " + id));
        if (usuarioActualizado.getNombreCompleto() != null) {
            usuario.setNombreCompleto(usuarioActualizado.getNombreCompleto());
        }
        if (usuarioActualizado.getEmail() != null) {
            usuario.setEmail(usuarioActualizado.getEmail());
        }
        if (usuarioActualizado.getTelefono() != null) {
            usuario.setTelefono(usuarioActualizado.getTelefono());
        }
        if (usuarioActualizado.getContrasena() != null && !usuarioActualizado.getContrasena().isBlank()) {
            usuario.setContrasena(passwordEncoder.encode(usuarioActualizado.getContrasena()));
        }
        if (usuarioActualizado.getRol() != null) {
            usuario.setRol(usuarioActualizado.getRol());
        }
        return usuarioRepository.save(usuario);
    }

    public String eliminar(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede eliminar, el usuario no existe con el id: " + id));
        usuarioRepository.delete(usuario);
        return "Usuario eliminado exitosamente";
    }

    public UsuarioDTO convertirADTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombreCompleto(usuario.getNombreCompleto());
        dto.setEmail(usuario.getEmail());
        dto.setTelefono(usuario.getTelefono());

        if (usuario.getRol() != null) {
            dto.setRolNombre(usuario.getRol().getNombreRol());
        }
        if (usuario.getReservas() != null && !usuario.getReservas().isEmpty()) {
            dto.setReservas(usuario.getReservas().stream()
                    .map(reserva -> reserva.getId())
                    .toList());
        }
        return dto;
    }
}