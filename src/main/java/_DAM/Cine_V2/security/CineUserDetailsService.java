package _DAM.Cine_V2.security;

import _DAM.Cine_V2.modelo.Usuario;
import _DAM.Cine_V2.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CineUserDetailsService implements UserDetailsService {

    private final UsuarioRepository repo;

    /**
     * Traduce nuestro Usuario de la BD al formato que Spring Security entiende (UserDetails).
     * Spring llama a este método automáticamente durante la autenticación.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // 1. Buscamos el usuario en NUESTRA base de datos
        Usuario u = repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));

        // 2. Extraemos los nombres de los roles como array de Strings
        String[] roles = u.getRoles().stream()
                .map(rol -> rol.getNombre())
                .toArray(String[]::new);

        // 3. LO TRADUCIMOS al formato que Spring Security entiende
        return User.builder()
                .username(u.getEmail())
                .password(u.getPassword())   // La contraseña cifrada con BCrypt
                .roles(roles)                // Asigna los permisos
                .build();
    }
}
