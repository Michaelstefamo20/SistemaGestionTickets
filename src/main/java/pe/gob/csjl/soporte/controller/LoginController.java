package pe.gob.csjl.soporte.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }


    @GetMapping("/login-admin")
    public String loginAdmin() {
        return "auth/login-admin";
    }


}