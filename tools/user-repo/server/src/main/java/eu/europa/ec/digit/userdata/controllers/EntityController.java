package eu.europa.ec.digit.userdata.controllers;

import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.services.EntityService;
import eu.europa.ec.digit.userdata.dto.EntityDto;
import eu.europa.ec.digit.userdata.mappers.EntityMapper;
import eu.europa.ec.digit.userdata.dto.validationgroup.Create;
import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/entities")
@RequiredArgsConstructor
public class EntityController {

    private static final int MAX_RECORDS = 100;

    private final EntityService entityService;
    private final UserService userService;
    private final EntityMapper entityMapper;

    @GetMapping
    @Transactional(readOnly = true)
    public Collection<String> getAllOrganizations() {
        return entityService.getAllOrganizations();
    }

    @GetMapping("/{org}/users")
    @Transactional(readOnly = true)
    public Collection<User> searchUsersByOrganizationAndKey(
            @PathVariable(value = "org", required = false) String organization,
            @RequestParam(value = "searchKey") String searchKey) {
        return userService.search(searchKey, organization, (long) MAX_RECORDS);
    }

    @GetMapping("/{userId}")
    @Transactional(readOnly = true)
    public Collection<Entity> getAllFullPathEntitiesForUser(@PathVariable String userId) {
        User user = userService.getUser(userId);
        return entityService.getAllFullPathEntitiesForUser(user);
    }

    @GetMapping("/{entityId}/entityusers")
    @Transactional(readOnly = true)
    public Collection<User> getUsersForEntity(@PathVariable String entityId) {
        return userService.getUsersForEntity(entityId);
    }

    @PostMapping
    @Transactional
    public EntityDto createEntity(@RequestBody @Validated(Create.class) final EntityDto dto) {
        final SpecialEntity entity = entityMapper.toSpecialEntity(dto);
        SpecialEntity savedEntity = entityService.createEntity(entity);
        return entityMapper.toDto(savedEntity);
    }
}
