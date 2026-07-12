package pe.gob.csjl.soporte.service;

import pe.gob.csjl.soporte.dto.UsuarioRegistroDTO;
import pe.gob.csjl.soporte.model.Usuario;

public interface UsuarioService {

    Usuario registrarUsuario(UsuarioRegistroDTO dto);

    /*
     * Devuelve ADMIN, TECNICO o null
     * según el código ingresado.
     */
    String validarCodigoAcceso(String codigo);
}