package eu.europa.ec.leos.services.controllers;

import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/secured/administration")
@RequiredArgsConstructor
public class AdministrationController {

    private final SecurityContext securityContext;
    private final UsersProvider usersClient;


    @RequestMapping("/entities")
    public List<Object> getEntities() {
        final User user = securityContext.getUser();
        return usersClient.getEntitiesForUser(user.getLogin());
    }

    @RequestMapping("/entities/{entityId}/users")
    public List<Object> getUsersForEntity(@PathVariable String entityId) {
        return usersClient.getUsersForEntity(entityId);
    }
}
