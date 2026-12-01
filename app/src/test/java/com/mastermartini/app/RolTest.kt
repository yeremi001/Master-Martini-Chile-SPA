package com.mastermartini.app

import com.mastermartini.app.model.Rol
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Permisos de cada rol sobre el catálogo (POST/PUT/DELETE del backend). */
class RolTest {
    @Test fun clienteSoloConsulta() {
        assertFalse(Rol.USUARIO.puedeGestionar)
        assertFalse(Rol.USUARIO.puedeEliminar)
    }

    @Test fun chefAgregaYEditaPeroNoElimina() {
        assertTrue(Rol.CHEF.puedeGestionar)
        assertFalse(Rol.CHEF.puedeEliminar)
    }

    @Test fun administradorPuedeTodo() {
        assertTrue(Rol.ADMIN.puedeGestionar)
        assertTrue(Rol.ADMIN.puedeEliminar)
    }
}
