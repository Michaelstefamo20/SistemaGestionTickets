package pe.gob.csjl.soporte.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecuperarPasswordDTO {

    private String correo;

    private String nuevaPassword;

    private String confirmarPassword;
}