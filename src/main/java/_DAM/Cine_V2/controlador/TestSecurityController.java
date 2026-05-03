package _DAM.Cine_V2.controlador;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestSecurityController {

    @GetMapping("/publico")
    public String publico() {
        return "Este endpoint es público. Puedes verlo sin token.";
    }

    @GetMapping("/privado")
    public String privado() {
        return "Este endpoint es PRIVADO. Si lees esto, tu token es válido.";
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String soloAdmin() {
        return "Hola, ADMIN. Este mensaje es solo para usuarios con el rol ADMIN.";
    }

    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public String soloUser() {
        return "Hola, USER. Este mensaje es solo para usuarios con el rol USER.";
    }
}
