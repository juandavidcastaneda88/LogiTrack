package com.logitrack.service;

import com.logitrack.dto.AuthResponse;
import com.logitrack.dto.LoginRequest;
import com.logitrack.dto.RegistroRequest;
import com.logitrack.dto.UsuarioResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.model.EstadoUsuario;
import com.logitrack.model.Rol;
import com.logitrack.model.Usuario;
import com.logitrack.model.TipoOperacion;
import com.logitrack.util.SnapshotUtil;
import com.logitrack.repository.UsuarioRepository;
import com.logitrack.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository; private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager; private final JwtService jwtService; private final AuditoriaService auditoriaService;
    public AuthService(UsuarioRepository u, PasswordEncoder p, AuthenticationManager a, JwtService j, AuditoriaService auditoriaService) { this.usuarioRepository=u; this.passwordEncoder=p; this.authenticationManager=a; this.jwtService=j; this.auditoriaService=auditoriaService; }
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByCorreo(request.correo().toLowerCase())) throw new BusinessException("Ya existe una cuenta registrada con ese correo.");
        Usuario u = new Usuario(); u.setNombre(request.nombre().trim()); u.setApellido(request.apellido().trim()); u.setDireccion(request.direccion().trim());
        u.setCorreo(request.correo().trim().toLowerCase()); u.setPassword(passwordEncoder.encode(request.password()));
        u.setRol(Rol.EMPLEADO); u.setEstado(EstadoUsuario.PENDIENTE); u = usuarioRepository.save(u);
        auditoriaService.registrarConActor(TipoOperacion.INSERT, "Usuario", u.getId(), null, SnapshotUtil.usuario(u), u);
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellido(), u.getDireccion(), u.getCorreo(), u.getRol(), u.getEstado(), u.getFechaRegistro());
    }
    public AuthResponse login(LoginRequest request) {
        Usuario u = usuarioRepository.findByCorreo(request.correo().trim().toLowerCase()).orElseThrow(() -> new BusinessException("Correo o contraseña incorrectos."));
        if (u.getEstado() == EstadoUsuario.PENDIENTE) throw new BusinessException("Tu cuenta está pendiente de aprobación por un administrador.");
        if (u.getEstado() == EstadoUsuario.RECHAZADO) throw new BusinessException("La solicitud de acceso fue rechazada. Comunícate con el administrador.");
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(u.getCorreo(), request.password()));
        UserDetails principal = org.springframework.security.core.userdetails.User.withUsername(u.getCorreo()).password(u.getPassword()).roles(u.getRol().name()).build();
        return new AuthResponse(jwtService.generarToken(principal), "Bearer", u.getId(), u.getNombre(), u.getApellido(), u.getCorreo(), u.getRol(), jwtService.expiracion());
    }
}
