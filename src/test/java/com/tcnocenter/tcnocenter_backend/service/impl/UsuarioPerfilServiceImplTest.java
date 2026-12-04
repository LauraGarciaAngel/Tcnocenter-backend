package com.tcnocenter.tcnocenter_backend.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.tcnocenter.tcnocenter_backend.config.security.JwtService;
import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarPerfilRequest;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.model.entity.Rol;
import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class UsuarioPerfilServiceImplTest {

    @Mock
    private UsuarioRepository usuarios;

    @Mock
    private JwtService jwt;

    @InjectMocks
    private UsuarioPerfilServiceImpl servicio;

    private Usuario crearUsuarioEjemplo() {
        Rol rol = new Rol();
        rol.setNombre("cliente");

        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 15L);
        ReflectionTestUtils.setField(usuario, "creadoEn",
                OffsetDateTime.of(2026, 3, 10, 14, 30, 0, 0, ZoneOffset.UTC));
        usuario.setRol(rol);
        usuario.setNombreCompleto("Camila Morales");
        usuario.setCorreoElectronico("camila@tcnocenter.com");
        usuario.setContrasenaHash("$2a$10$secretoNoExponer");
        usuario.setTelefono("+57 300 123 4567");
        usuario.setEstado(true);
        return usuario;
    }

    @Test
    void obtenerPerfil_retornaCamposRealesSinContrasenaHash() {
        var usuario = crearUsuarioEjemplo();
        when(usuarios.findByCorreoElectronicoIgnoreCase("camila@tcnocenter.com"))
                .thenReturn(Optional.of(usuario));

        var respuesta = servicio.obtenerPerfil("camila@tcnocenter.com");

        assertEquals(15L, respuesta.id());
        assertEquals("Camila Morales", respuesta.nombreCompleto());
        assertEquals("camila@tcnocenter.com", respuesta.correoElectronico());
        assertEquals("+57 300 123 4567", respuesta.telefono());
        assertEquals("cliente", respuesta.rol());
        assertTrue(respuesta.estado());
        assertEquals(usuario.getCreadoEn(), respuesta.creadoEn());
    }

    @Test
    void actualizarPerfil_normalizaCorreoYTelefonoVacíoYRotaJwt() {
        var usuario = crearUsuarioEjemplo();
        when(usuarios.findByCorreoElectronicoIgnoreCase("camila@tcnocenter.com"))
                .thenReturn(Optional.of(usuario));
        when(usuarios.existsByCorreoElectronicoIgnoreCaseAndIdNot("camila.nueva@tcnocenter.com", 15L))
                .thenReturn(false);
        when(usuarios.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwt.emitir("camila.nueva@tcnocenter.com")).thenReturn("nuevo.jwt.token");

        var solicitud = new ActualizarPerfilRequest(
                "  Camila Morales Díaz  ",
                "  CAMILA.Nueva@Tcnocenter.com ",
                "   "
        );

        var respuesta = servicio.actualizarPerfil("camila@tcnocenter.com", solicitud);

        assertEquals("nuevo.jwt.token", respuesta.token());
        assertEquals("Bearer", respuesta.tipo());
        assertEquals("Camila Morales Díaz", respuesta.usuario().nombreCompleto());
        assertEquals("camila.nueva@tcnocenter.com", respuesta.usuario().correoElectronico());
        assertNull(respuesta.usuario().telefono());
        verify(jwt).emitir("camila.nueva@tcnocenter.com");
    }

    @Test
    void actualizarPerfil_lanzaReglaNegocioSiCorreoYaPerteneceAOtroUsuario() {
        var usuario = crearUsuarioEjemplo();
        when(usuarios.findByCorreoElectronicoIgnoreCase("camila@tcnocenter.com"))
                .thenReturn(Optional.of(usuario));
        when(usuarios.existsByCorreoElectronicoIgnoreCaseAndIdNot("otro@tcnocenter.com", 15L))
                .thenReturn(true);

        var solicitud = new ActualizarPerfilRequest(
                "Camila Morales",
                "Otro@Tcnocenter.com",
                "+57 300 000 0000"
        );

        var ex = assertThrows(ReglaNegocioException.class,
                () -> servicio.actualizarPerfil("camila@tcnocenter.com", solicitud));

        assertEquals("CORREO_YA_REGISTRADO", ex.getCode());
        verify(usuarios, never()).saveAndFlush(any());
        verify(jwt, never()).emitir(any());
    }

    @Test
    void obtenerPerfil_lanzaRecursoNoEncontradoCuandoNoExiste() {
        when(usuarios.findByCorreoElectronicoIgnoreCase("desconocido@tcnocenter.com"))
                .thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.obtenerPerfil("desconocido@tcnocenter.com"));
    }
}
