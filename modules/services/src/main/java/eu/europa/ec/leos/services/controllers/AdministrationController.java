package eu.europa.ec.leos.services.controllers;

import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.integration.dto.EntityDTO;
import eu.europa.ec.leos.integration.dto.UserDTO;
import eu.europa.ec.leos.integration.rest.PaginationHelper;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.SecurityContext;
import eu.europa.ec.leos.services.api.exception.EntityManagementException;
import eu.europa.ec.leos.services.api.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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
    public List<EntityDTO> getEntities() throws ForbiddenException, EntityManagementException {
        final User user = checkUser(ROLES_ALLOWED);
        final boolean adminOrSupport = user.getRoles().stream().anyMatch(ADMIN_AND_SUPPORT::contains);
        if (!adminOrSupport && user.getDefaultEntity() == null) {
            throw new EntityManagementException("User " + user.getLogin() + " has no default entity", HttpStatus.PRECONDITION_FAILED);
        }
        return usersClient.specialEntities(adminOrSupport ? null : user.getDefaultEntity().getOrganizationName());
    }

    @RequestMapping("/entities/{entityId}/users")
    @Secured({"ADMIN", "SUPPORT", "USER_MANAGER"})  // TODO: This currently has no effect - to be configured
    public List<UserDTO> getUsersForEntity(@PathVariable String entityId) throws ForbiddenException {
        checkUser(ROLES_ALLOWED);
        return usersClient.getUsersForEntity(entityId);
    }

    @PostMapping("/entities")
    @Secured({"ADMIN", "SUPPORT", "USER_MANAGER"})  // TODO: This currently has no effect - to be configured
    public EntityDTO saveEntity(@RequestBody final Entity requestEntity) throws EntityManagementException, ForbiddenException {
        final User user = checkUser(ROLES_ALLOWED);
        final boolean adminOrSupport = user.getRoles().stream().anyMatch(ADMIN_AND_SUPPORT::contains);
        final Entity usersEntity = user.getDefaultEntity();
        final String name;
        if (adminOrSupport) {
            name = requestEntity.getName();
        } else {
            if (usersEntity == null) {
                throw new EntityManagementException("User " + user.getLogin() + " has no default entity", HttpStatus.PRECONDITION_FAILED);
            }
            name = usersEntity.getOrganizationName() + '.' + requestEntity.getName();
        }
        final Entity entity = new Entity(null, name, usersEntity.getOrganizationName());
        return usersClient.createEntity(entity);
    }

    @GetMapping("/users")
    @Secured({"ADMIN", "SUPPORT", "USER_MANAGER"})  // TODO: This currently has no effect - to be configured
    public Page<UserDTO> getUsers(@RequestParam final String query,
                                  // TODO: Replace custom pagination params with Spring Pageable
                                  @RequestParam(required = false) final Integer page,
                                  @RequestParam(required = false) final Integer size,
                                  @RequestParam final String sort
                                  ) throws ForbiddenException {

        checkUser(ROLES_ALLOWED);
        final Pageable pageable = PaginationHelper.preparePaginationObject(page, size, sort);
        return usersClient.searchSpecialUsers(query, pageable);
    }

    @PostMapping("/users")
    @Secured({"ADMIN", "SUPPORT", "USER_MANAGER"})  // TODO: This currently has no effect - to be configured
    public UserDTO addUser(@RequestBody @Validated final UserDTO dto) throws ForbiddenException {
        final User user = checkUser(ROLES_ALLOWED);
        final Set<EntityDTO> entitiesInDto = dto.getEntities() != null
                ? new HashSet<>(dto.getEntities())
                : null;
        final boolean adminOrSupport = user.getRoles().stream().anyMatch(ADMIN_AND_SUPPORT::contains);
        if (!adminOrSupport) {
            if (dto.getRoles() != null && !dto.getRoles().isEmpty()) {
                throw new ForbiddenException("User " + user.getLogin() + " is not allowed to assign roles");
            }
            if(entitiesInDto != null && !entitiesInDto.isEmpty()) {
                final Set<EntityDTO> allowedEntities = new HashSet<>(usersClient
                        .specialEntities(user.getDefaultEntity().getOrganizationName()));
                if(!allowedEntities.containsAll(entitiesInDto)) {
                    throw new ForbiddenException(
                            "User " + user.getLogin() + " tried to add a user to an entity he/she cannot manage.");
                }
            }
        }
        return usersClient.addSpecialUser(dto);
    }

    private User checkUser(final Set<String> rolesAllowed) throws ForbiddenException {
        final User user = securityContext.getUser();
        final boolean allowed = user.getRoles().stream().anyMatch(rolesAllowed::contains);
        if (!allowed) {
            throw new ForbiddenException();
        }
        return user;
    }
}
