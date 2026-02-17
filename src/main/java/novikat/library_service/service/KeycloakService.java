package novikat.library_service.service;

import novikat.library_service.domain.enums.Role;

public interface KeycloakService {
    String createUser(String username, String password);

    //void updateUsername(String oldUsername, String newUsername);

    void setRole(String username, Role role);

    void remove(String username);
}
