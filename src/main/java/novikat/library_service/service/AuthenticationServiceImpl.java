package novikat.library_service.service;

import novikat.library_service.domain.enums.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AuthenticationServiceImpl implements AuthenticationService {

    @Override
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Override
    public String getUsername() {
        return this.getAuthentication().getName();
    }

    @Override
    public Boolean evaluateByUsername(String username) {
        return this.getUsername().equals(username);
    }

    @Override
    public Boolean evaluateByRole(Role role) {
        return this.getAuthentication().getAuthorities().stream()
                .anyMatch(authority ->
                        Objects.equals(authority.getAuthority(), "ROLE_" + role.name()));
    }
}
