package novikat.library_service.service;

import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import novikat.library_service.config.KeycloakAdminClientProperties;
import novikat.library_service.domain.enums.Role;
import novikat.library_service.exception.KeycloakException;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class KeycloakServiceImpl implements KeycloakService {
    private final Keycloak keycloak;
    private final KeycloakAdminClientProperties properties;

    @Override
    public String createUser(String username, String password) {
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(username);

        CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
        credentialRepresentation.setValue(password);
        credentialRepresentation.setTemporary(false);
        credentialRepresentation.setType(CredentialRepresentation.PASSWORD);

        List<CredentialRepresentation> list = new ArrayList<>();
        list.add(credentialRepresentation);
        user.setCredentials(list);

        Response response = this.getUsersResource().create(user);

        if (!Objects.equals(201, response.getStatus())) {
            throw new KeycloakException("Error creating keycloak user");
        }

        String userId = CreatedResponseUtil.getCreatedId(response);
        response.close();

        return userId;
    }

    @Override
    @Transactional
    public void setRole(String username, Role role) {
        UserResource userResource = this.getUsersResource()
                .get(this.getUserByUsername(username).getId());
        RoleScopeResource roleScopeResource = userResource.roles().realmLevel();
        List<RoleRepresentation> presentRoles = roleScopeResource.listAll().stream()
                .filter(roleRepresentation -> roleRepresentation.getName().startsWith("ROLE_"))
                .toList();
        roleScopeResource.remove(presentRoles);
        roleScopeResource.add(Collections.singletonList(this.getRolesResource().get("ROLE_" + role.name()).toRepresentation()));
    }

    private UsersResource getUsersResource() {
        return this.keycloak.realm(properties.realm()).users();
    }

    private RolesResource getRolesResource() {
        return this.keycloak.realm(properties.realm()).roles();
    }

    private UserRepresentation getUserByUsername(String username) {
        List<UserRepresentation> userRepresentations = this.getUsersResource().searchByUsername(username, true);
        if (!userRepresentations.isEmpty()) {
            return userRepresentations.getFirst();
        } else {
            throw new KeycloakException("User doesn't exist");
        }
    }

    @Override
    public void remove(String userId) {
        Response response = this.getUsersResource().delete(String.valueOf(userId));
        int status = response.getStatus();
        response.close();

        if (status != 204) {
            throw new KeycloakException("Failed to delete keycloak user");
        }
    }
}
