package eu.europa.ec.leos.services.controllers;

import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.rest.handlers.RepositoryException;
import eu.europa.ec.leos.security.SecurityContext;
import eu.europa.ec.leos.services.api.exception.EntityManagementException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/secured/administration")
@RequiredArgsConstructor
public class AdministrationController {

    private final SecurityContext securityContext;
    private final UsersProvider usersClient;

    private final static Set<String> ROLES_ALLOWED = new HashSet<>(Arrays.asList("ADMIN", "SUPPORT", "USER_MANAGER"));
    private final static Set<String> ADMIN_AND_SUPPORT = new HashSet<>(Arrays.asList("ADMIN", "SUPPORT"));

    @RequestMapping("/entities")
    @Secured({"ADMIN", "SUPPORT", "USER_MANAGER"}) // TODO: This currently has no effect - to be configured
    public List<Object> getEntities() {
        final User user = securityContext.getUser();
        boolean allowed = user.getRoles().stream().anyMatch(ROLES_ALLOWED::contains);
        if (!allowed) {
            throw new RuntimeException("User " + user.getLogin() + " is not allowed to access this resource");
        }
        return usersClient.getEntitiesForUser(user.getLogin());
    }

    @RequestMapping("/entities/{entityId}/users")
    @Secured({"ADMIN", "SUPPORT", "USER_MANAGER"})  // TODO: This currently has no effect - to be configured
    public List<Object> getUsersForEntity(@PathVariable String entityId) {
        final User user = securityContext.getUser();
        boolean allowed = user.getRoles().stream().anyMatch(ROLES_ALLOWED::contains);
        if (!allowed) {
            throw new RuntimeException("User " + user.getLogin() + " is not allowed to access this resource");
        }
        return usersClient.getUsersForEntity(entityId);
    }

    @PostMapping("/entities")
    @Secured({"ADMIN", "SUPPORT", "USER_MANAGER"})  // TODO: This currently has no effect - to be configured
    public Entity saveEntity(@RequestBody final Entity requestEntity) throws EntityManagementException {
        final User user = securityContext.getUser();
        final boolean allowed = user.getRoles().stream().anyMatch(ROLES_ALLOWED::contains);
        if (!allowed) {
            throw new EntityManagementException("User " + user.getLogin() + " is not allowed to access this resource", HttpStatus.FORBIDDEN);
        }
        final boolean adminOrSupport = user.getRoles().stream().anyMatch(ADMIN_AND_SUPPORT::contains);
        final Entity usersEntity = user.getDefaultEntity();
        final String name;
        if (adminOrSupport) {
            name = requestEntity.getName();
        } else {
            if (usersEntity == null) {
                throw new EntityManagementException("User " + user.getLogin() + " has no default entity", HttpStatus.PRECONDITION_FAILED);
            }
            name = usersEntity.getName() + '.' + requestEntity.getName();
        }
        final Entity entity = new Entity(null, name, usersEntity.getName());
        try {
            return usersClient.createEntity(entity);
        } catch (RepositoryException e) {
            throw new EntityManagementException(e.getResponse().getMessage());
        }
    }
}
