package com.logitrack.service;

import com.logitrack.model.Auditoria;
import com.logitrack.model.TipoOperacion;
import com.logitrack.model.Usuario;
import com.logitrack.repository.AuditoriaRepository;
import com.logitrack.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AuditoriaService {
    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;
    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository; this.usuarioRepository = usuarioRepository;
    }
    @Transactional
    public void registrar(TipoOperacion operacion, String entidad, Long entidadId, String anterior, String nuevo) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correo = auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()) ? null : auth.getName();
        Usuario actor = correo == null ? null : usuarioRepository.findByCorreo(correo).orElse(null);
        registrarConActor(operacion, entidad, entidadId, anterior, nuevo, actor);
    }

    /** Permite registrar el propio evento de alta pública, donde aún no existe una sesión JWT. */
    @Transactional
    public void registrarConActor(TipoOperacion operacion, String entidad, Long entidadId, String anterior, String nuevo, Usuario actor) {
        Auditoria auditoria = new Auditoria();
        auditoria.setTipoOperacion(operacion);
        auditoria.setUsuario(actor);
        auditoria.setUsuarioCorreo(actor == null ? null : actor.getCorreo());
        auditoria.setEntidad(entidad);
        auditoria.setEntidadId(entidadId);
        auditoria.setValoresAnteriores(anterior);
        auditoria.setValoresNuevos(nuevo);
        auditoriaRepository.save(auditoria);
    }
    @Transactional(readOnly = true)
    public List<com.logitrack.dto.AuditoriaResponse> listar(Long usuarioId, TipoOperacion operacion) {
        List<Auditoria> rows;
        if (usuarioId != null && operacion != null) rows = auditoriaRepository.findByUsuarioIdAndTipoOperacionOrderByFechaHoraDesc(usuarioId, operacion);
        else if (usuarioId != null) rows = auditoriaRepository.findByUsuarioIdOrderByFechaHoraDesc(usuarioId);
        else if (operacion != null) rows = auditoriaRepository.findByTipoOperacionOrderByFechaHoraDesc(operacion);
        else rows = auditoriaRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaHora"));
        return rows.stream().map(a -> new com.logitrack.dto.AuditoriaResponse(a.getId(), a.getTipoOperacion(), a.getFechaHora(), a.getUsuarioCorreo(), a.getEntidad(), a.getEntidadId(), a.getValoresAnteriores(), a.getValoresNuevos())).toList();
    }
}
