package com.logitrack;

import com.logitrack.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class LogiTrackApplicationTests {
    @Autowired private UsuarioRepository usuarioRepository;

    @Test
    void applicationStartsAndCreatesAdministrator() {
        assertThat(usuarioRepository.findByCorreo("admin@test.local")).isPresent();
    }
}
