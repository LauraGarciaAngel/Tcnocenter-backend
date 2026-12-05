package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.AdminActualizarUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.AdminCrearUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AdminUsuariosResumenResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.UsuarioResponse;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.model.entity.Rol;
import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import com.tcnocenter.tcnocenter_backend.repository.RolRepository;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioSpecifications;
import com.tcnocenter.tcnocenter_backend.service.AdminUsuarioService;
import java.util.Locale;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Administración de usuarios y clientes sobre {@code usuarios} para el panel de administrador.
 */
@Service
public class AdminUsuarioServiceImpl implements AdminUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUsuarioServiceImpl(UsuarioRepository usuarioRepository,
                                   RolRepository rolRepository,
                                   PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> listar(String termino, String rol, Boolean estado, Pageable pageable) {
        var pagina = usuarioRepository.findAll(
                UsuarioSpecifications.conFiltros(termino, rol, estado),
                pageable
        );
        return PageResponse.from(pagina.map(UsuarioResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUsuariosResumenResponse obtenerResumen() {
        long total = usuarioRepository.count();
        long activos = usuarioRepository.countByEstadoTrue();
        long inactivos = usuarioRepository.countByEstadoFalse();
        long clientes = usuarioRepository.countByRol_NombreIgnoreCase("cliente");
        long admins = usuarioRepository.countByRol_NombreIgnoreCase("admin");
        return new AdminUsuariosResumenResponse(total, activos, inactivos, clientes, admins);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        var usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
        return UsuarioResponse.from(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponse crear(AdminCrearUsuarioRequest solicitud) {
        String nombreLimpio = validarNombre(solicitud.nombreCompleto());
        String correoNormalizado = normalizarCorreo(solicitud.correoElectronico());

        if (usuarioRepository.existsByCorreoElectronicoIgnoreCase(correoNormalizado)) {
            throw new ReglaNegocioException("CORREO_YA_REGISTRADO",
                    "Ya existe una cuenta registrada con ese correo electrónico");
        }

        Rol rol = buscarRolValido(solicitud.rol());

        var usuario = new Usuario();
        usuario.setNombreCompleto(nombreLimpio);
        usuario.setCorreoElectronico(correoNormalizado);
        usuario.setTelefono(normalizarTelefono(solicitud.telefono()));
        usuario.setContrasenaHash(passwordEncoder.encode(solicitud.contrasena()));
        usuario.setRol(rol);
        usuario.setEstado(solicitud.estado() == null || solicitud.estado());

        return UsuarioResponse.from(usuarioRepository.saveAndFlush(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, AdminActualizarUsuarioRequest solicitud, String correoAdminAutenticado) {
        var usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));

        String nombreLimpio = validarNombre(solicitud.nombreCompleto());
        String correoNormalizado = normalizarCorreo(solicitud.correoElectronico());

        if (usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndIdNot(correoNormalizado, usuario.getId())) {
            throw new ReglaNegocioException("CORREO_YA_REGISTRADO",
                    "Ya existe otra cuenta registrada con ese correo electrónico");
        }

        Rol rolDestino = buscarRolValido(solicitud.rol());
        boolean nuevoEstado = Boolean.TRUE.equals(solicitud.estado());
        validarProteccionAdministrador(usuario, rolDestino, nuevoEstado, correoAdminAutenticado);

        usuario.setNombreCompleto(nombreLimpio);
        usuario.setCorreoElectronico(correoNormalizado);
        usuario.setTelefono(normalizarTelefono(solicitud.telefono()));
        usuario.setRol(rolDestino);
        usuario.setEstado(nuevoEstado);

        return UsuarioResponse.from(usuarioRepository.saveAndFlush(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean estado, String correoAdminAutenticado) {
        var usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));

        validarProteccionAdministrador(usuario, usuario.getRol(), estado, correoAdminAutenticado);
        usuario.setEstado(estado);

        return UsuarioResponse.from(usuarioRepository.saveAndFlush(usuario));
    }

    private String validarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.length() < 3) {
            throw new ReglaNegocioException("NOMBRE_INVALIDO",
                    "El nombre completo debe tener al menos 3 caracteres");
        }
        return limpio;
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizarTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            return null;
        }
        return telefono.trim();
    }

    private Rol buscarRolValido(String nombreRol) {
        String rolLimpio = nombreRol == null ? "" : nombreRol.trim();
        return rolRepository.findByNombreIgnoreCase(rolLimpio)
                .orElseThrow(() -> new ReglaNegocioException("ROL_INVALIDO",
                        "El rol especificado no existe"));
    }

    private void validarProteccionAdministrador(Usuario usuarioActual,
                                                Rol rolDestino,
                                                boolean estadoDestino,
                                                String correoAdminAutenticado) {
        boolean esMismoUsuario = correoAdminAutenticado != null
                && usuarioActual.getCorreoElectronico().equalsIgnoreCase(correoAdminAutenticado.trim());

        boolean destinoEsAdmin = "admin".equalsIgnoreCase(rolDestino.getNombre());

        if (esMismoUsuario && (!estadoDestino || !destinoEsAdmin)) {
            throw new ReglaNegocioException("AUTO_MODIFICACION_NO_PERMITIDA",
                    "No puedes desactivar tu propia cuenta ni retirar tu rol de administrador");
        }

        boolean eraAdminActivo = Boolean.TRUE.equals(usuarioActual.getEstado())
                && "admin".equalsIgnoreCase(usuarioActual.getRol().getNombre());
        boolean seguiraSiendoAdminActivo = estadoDestino && destinoEsAdmin;

        if (eraAdminActivo && !seguiraSiendoAdminActivo
                && usuarioRepository.countByRol_NombreIgnoreCaseAndEstadoTrue("admin") <= 1) {
            throw new ReglaNegocioException("ULTIMO_ADMIN_ACTIVO",
                    "Debe permanecer al menos un administrador activo en el sistema");
        }
    }
}
