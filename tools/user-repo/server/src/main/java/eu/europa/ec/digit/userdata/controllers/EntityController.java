package eu.europa.ec.digit.userdata.controllers;

import eu.europa.ec.digit.userdata.dto.validationgroup.Update;
import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.services.EntityService;
import eu.europa.ec.digit.userdata.dto.EntityDto;
import eu.europa.ec.digit.userdata.mappers.EntityMapper;
import eu.europa.ec.digit.userdata.dto.validationgroup.Create;
import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.services.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
        return entityService.getEntitiesForUser(user);
    }

    @PostMapping
    @Transactional
    public EntityDto createEntity(@RequestBody @Validated(Create.class) final EntityDto dto) {
        final SpecialEntity entity = entityMapper.toSpecialEntity(dto);
        SpecialEntity savedEntity = entityService.createEntity(entity);
        return entityMapper.toDto(savedEntity);
    }

    /**
     * Gets the special entities for the given organization or all special entities if no organization name is passed.
     * If organization name is provided, then the organization is included in the result.
     * @param orgName
     * <ol>
     *     <li>If orgName is null or empty, then all SpecialEntity records are returned</li>
     *     <li>Matching special entities + the organization itself are returned otherwise</li>
     * </ol>
     * @return The special entities + organization
     */
    @GetMapping("/special")
    public Collection<EntityDto> special(@RequestParam(required = false) final String orgName) {
        final Stream<EntityDto> all;
        if (StringUtils.isBlank(orgName)) {
            all = entityService.getAllSpecial().stream().map(entityMapper::toDto);
        } else {
            all = Stream.concat(
                    entityService.getOrganization(orgName).map(entityMapper::toDto).stream(),
                    entityService.getSpecialForOrganization(orgName).stream().map(entityMapper::toDto));
        }
        return all.collect(Collectors.toSet());
    }

    @PatchMapping
    @Transactional
    public EntityDto updateEntity(@RequestBody @Validated(Update.class) final EntityDto dto) {
        final SpecialEntity savedEntity = entityService.updateEntityName(dto);
        return entityMapper.toDto(savedEntity);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void deleteEntity(@PathVariable final String id) {
        entityService.deleteEntity(id);
    }
}
