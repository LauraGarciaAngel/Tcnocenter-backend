package com.tcnocenter.tcnocenter_backend.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.tcnocenter.tcnocenter_backend.dto.request.AdminActualizarUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.AdminCrearUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.model.entity.Rol;
import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import com.tcnocenter.tcnocenter_backend.repository.RolRepository;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdminUsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminUsuarioServiceImpl service;

    private Rol crearRol(Long id, String nombre) {
        Rol rol = new Rol();
        ReflectionTestUtils.setField(rol, "id", id);
        rol.setNombre(nombre);
        return rol;
    }

    private Usuario crearUsuario(Long id, String nombre, String correo, Rol rol, boolean estado) {
        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", id);
        ReflectionTestUtils.setField(u, "creadoEn",
                OffsetDateTime.of(2026, 4, 1, 10, 0, 0, 0, ZoneOffset.UTC));
        u.setNombreCompleto(nombre);
        u.setCorreoElectronico(correo);
        u.setTelefono("+57 300 000 0000");
        u.setContrasenaHash("$2a$10$hash");
        u.setRol(rol);
        u.setEstado(estado);
        return u;
    }

    @Test
    void obtenerResumen_retornaConteosExactos() {
        when(usuarioRepository.count()).thenReturn(12L);
        when(usuarioRepository.countByEstadoTrue()).thenReturn(10L);
        when(usuarioRepository.countByEstadoFalse()).thenReturn(2L);
        when(usuarioRepository.countByRol_NombreIgnoreCase("cliente")).thenReturn(10L);
        when(usuarioRepository.countByRol_NombreIgnoreCase("admin")).thenReturn(2L);

        var resumen = service.obtenerResumen();

        assertEquals(12L, resumen.totalUsuarios());
        assertEquals(10L, resumen.usuariosActivos());
        assertEquals(2L, resumen.usuariosInactivos());
        assertEquals(10L, resumen.totalClientes());
        assertEquals(2L, resumen.totalAdministradores());
    }

    @Test
    void crear_normalizaCorreoCodificaContrasenaYAsignaRol() {
        Rol rolCliente = crearRol(1L, "cliente");
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCase("nuevo@tcnocenter.com")).thenReturn(false);
        when(rolRepository.findByNombreIgnoreCase("cliente")).thenReturn(Optional.of(rolCliente));
        when(passwordEncoder.encode("Clave1234")).thenReturn("$2a$10$codificada");
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> {
            Usuario guardado = inv.getArgument(0);
            ReflectionTestUtils.setField(guardado, "id", 20L);
            return guardado;
        });

        var solicitud = new AdminCrearUsuarioRequest(
                "  Laura Méndez  ",
                "  NUEVO@Tcnocenter.com ",
                "Clave1234",
                "   ",
                "cliente",
                true
        );

        var resultado = service.crear(solicitud);

        assertEquals(20L, resultado.id());
        assertEquals("Laura Méndez", resultado.nombreCompleto());
        assertEquals("nuevo@tcnocenter.com", resultado.correoElectronico());
        assertNull(resultado.telefono());
        assertEquals("cliente", resultado.rol());
        assertTrue(resultado.estado());
        verify(passwordEncoder).encode("Clave1234");
    }

    @Test
    void crear_rechazaCorreoDuplicado() {
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCase("duplicado@tcnocenter.com")).thenReturn(true);

        var solicitud = new AdminCrearUsuarioRequest(
                "Carlos Ruiz",
                "Duplicado@Tcnocenter.com",
                "Clave1234",
                "+57 310 111 2233",
                "cliente",
                true
        );

        var ex = assertThrows(ReglaNegocioException.class, () -> service.crear(solicitud));
        assertEquals("CORREO_YA_REGISTRADO", ex.getCode());
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_impideAutoDesactivacionOAutoDegradacionDeAdmin() {
        Rol rolAdmin = crearRol(2L, "admin");
        Rol rolCliente = crearRol(1L, "cliente");
        Usuario admin = crearUsuario(1L, "Admin Tcnocenter", "admin@tcnocenter.com", rolAdmin, true);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndIdNot("admin@tcnocenter.com", 1L))
                .thenReturn(false);
        when(rolRepository.findByNombreIgnoreCase("cliente")).thenReturn(Optional.of(rolCliente));

        var solicitud = new AdminActualizarUsuarioRequest(
                "Admin Tcnocenter",
                "admin@tcnocenter.com",
                "+57 304 630 2133",
                "cliente",
                true
        );

        var ex = assertThrows(ReglaNegocioException.class,
                () -> service.actualizar(1L, solicitud, "admin@tcnocenter.com"));

        assertEquals("AUTO_MODIFICACION_NO_PERMITIDA", ex.getCode());
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void cambiarEstado_impideDesactivarUltimoAdminActivo() {
        Rol rolAdmin = crearRol(2L, "admin");
        Usuario otroAdmin = crearUsuario(2L, "Segundo Admin", "admin2@tcnocenter.com", rolAdmin, true);

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(otroAdmin));
        when(usuarioRepository.countByRol_NombreIgnoreCaseAndEstadoTrue("admin")).thenReturn(1L);

        var ex = assertThrows(ReglaNegocioException.class,
                () -> service.cambiarEstado(2L, false, "admin@tcnocenter.com"));

        assertEquals("ULTIMO_ADMIN_ACTIVO", ex.getCode());
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void cambiarEstado_desactivaClienteNormal() {
        Rol rolCliente = crearRol(1L, "cliente");
        Usuario cliente = crearUsuario(5L, "Camila Morales", "camila@tcnocenter.com", rolCliente, true);

        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(cliente));
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = service.cambiarEstado(5L, false, "admin@tcnocenter.com");

        assertFalse(res.estado());
        assertEquals(5L, res.id());
    }
}
