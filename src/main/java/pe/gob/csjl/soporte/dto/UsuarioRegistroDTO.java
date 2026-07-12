package pe.gob.csjl.soporte.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRegistroDTO {

    private String nombres;

    private String apellidos;

    private String correo;

    private String telefono;

    private String password;

    private String confirmarPassword;

    /*
     * Por defecto siempre será USUARIO.
     */
    private String rolSolicitado = "USUARIO";

    /*
     * Solo se utiliza para solicitar
     * el rol TECNICO o ADMIN.
     */
    private String codigoAcceso;
}