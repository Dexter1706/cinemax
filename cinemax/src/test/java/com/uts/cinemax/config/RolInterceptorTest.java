package com.uts.cinemax.config;

import com.uts.cinemax.model.Rol;
import com.uts.cinemax.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de EARS-01 y EARS-04 sin necesidad de base de datos. */
class RolInterceptorTest {

    private final RolInterceptor interceptor = new RolInterceptor();

    private Usuario usuarioConRol(String nombreRol) {
        Rol rol = new Rol();
        rol.setNombre(nombreRol);
        Usuario u = new Usuario();
        u.setNombre("Prueba");
        u.setRol(rol);
        return u;
    }

    @Test
    void sinSesionRedirigeALogin() throws Exception {                 // EARS-01
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/cliente/mis-boletas");
        MockHttpServletResponse res = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(req, res, new Object()));
        assertEquals("/login", res.getRedirectedUrl());
    }

    @Test
    void taquilleroNoEntraAAdmin() throws Exception {                 // EARS-04
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/admin/usuarios");
        req.getSession().setAttribute("usuario", usuarioConRol("TAQUILLERO"));
        MockHttpServletResponse res = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(req, res, new Object()));
        assertEquals(403, res.getStatus());
    }

    @Test
    void adminEntraAAdmin() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/admin/usuarios");
        req.getSession().setAttribute("usuario", usuarioConRol("ADMIN"));

        assertTrue(interceptor.preHandle(req, new MockHttpServletResponse(), new Object()));
    }

    @Test
    void adminTambienEntraAGerente() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/gerente/funciones");
        req.getSession().setAttribute("usuario", usuarioConRol("ADMIN"));

        assertTrue(interceptor.preHandle(req, new MockHttpServletResponse(), new Object()));
    }

    @Test
    void clienteNoEntraATaquilla() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/taquilla");
        req.getSession().setAttribute("usuario", usuarioConRol("CLIENTE"));
        MockHttpServletResponse res = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(req, res, new Object()));
        assertEquals(403, res.getStatus());
    }
}
