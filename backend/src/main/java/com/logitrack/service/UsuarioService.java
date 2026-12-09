package com.logitrack.service;

import com.logitrack.dto.EstadoUsuarioRequest;
import com.logitrack.dto.RolRequest;
import com.logitrack.dto.UsuarioResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.EstadoUsuario;
import com.logitrack.model.TipoOperacion;
import com.logitrack.model.Usuario;
import com.logitrack.repository.UsuarioRepository;
import com.logitrack.util.SnapshotUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository; private final AuditoriaService auditoriaService;
    public UsuarioService(UsuarioRepository u, AuditoriaService a) { this.usuarioRepository=u; this.auditoriaService=a; }
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() { return usuarioRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaRegistro")).stream().map(this::toResponse).toList(); }
    @Transactional
    public UsuarioResponse cambiarEstado(Long id, EstadoUsuarioRequest request) {
        Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe el usuario con id " + id));
        if (u.getRol().name().equals("ADMIN")) throw new BusinessException("No se puede cambiar el estado del administrador inicial desde este módulo.");
        if (request.estado() == EstadoUsuario.PENDIENTE) throw new BusinessException("El estado nuevo debe ser ACTIVO o RECHAZADO.");
        String anterior = SnapshotUtil.usuario(u); u.setEstado(request.estado()); u = usuarioRepository.save(u);
        auditoriaService.registrar(TipoOperacion.UPDATE, "Usuario", id, anterior, SnapshotUtil.usuario(u)); return toResponse(u);
    }
    @Transactional
    public UsuarioResponse cambiarRol(Long id, RolRequest request) {
        Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe el usuario con id " + id));
        String anterior = SnapshotUtil.usuario(u); u.setRol(request.rol()); u = usuarioRepository.save(u);
        auditoriaService.registrar(TipoOperacion.UPDATE, "Usuario", id, anterior, SnapshotUtil.usuario(u)); return toResponse(u);
    }
    private UsuarioResponse toResponse(Usuario u) { return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellido(), u.getDireccion(), u.getCorreo(), u.getRol(), u.getEstado(), u.getFechaRegistro()); }
}
