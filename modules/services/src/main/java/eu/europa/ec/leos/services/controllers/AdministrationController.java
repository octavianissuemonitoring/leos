package eu.europa.ec.leos.services.controllers;

import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
