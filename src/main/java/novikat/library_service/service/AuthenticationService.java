package novikat.library_service.service;

import novikat.library_service.domain.enums.Role;
import org.springframework.security.core.Authentication;

public interface AuthenticationService {
    Authentication getAuthentication();

    String getUsername();

    Boolean evaluateByUsername(String username);

    Boolean evaluateByRole(Role role);
}
