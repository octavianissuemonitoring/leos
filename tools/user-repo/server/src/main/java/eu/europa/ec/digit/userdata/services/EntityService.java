package eu.europa.ec.digit.userdata.services;

import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.exception.ConflictException;
import eu.europa.ec.digit.userdata.repositories.EntityRepository;
import eu.europa.ec.digit.userdata.repositories.SpecialEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EntityService {
    private final EntityRepository entityRepository;
    private final SpecialEntityRepository specialEntityRepository;

    @Transactional
    public SpecialEntity createEntity(final SpecialEntity entity) {
        if (entity.getId() != null) {
            throw new IllegalArgumentException("page.workspace.administration.entity-info.invalid-request");
        }
        final String name = entity.getName();
        if (!entityRepository.findByNameIgnoreCase(name).isEmpty()) {
            throw new ConflictException("page.workspace.administration.entity-info.entity-name-conflict");
        }
        return specialEntityRepository.save(entity);
    }

    public Collection<Entity> getEntitiesForUser(final User user) {
        return entityRepository
                .findAllFullPathEntities(user.getEntities().stream()
                        .map(Entity::getId).collect(Collectors.toList()))
                .collect(Collectors.toList());
    }

    public Collection<String> getAllOrganizations() {
        return entityRepository.findAllOrganizations()
                .collect(Collectors.toList());
    }

    /**
     * Returns all the special entities.
     * @return collection of SpecialEntity
     */
    public Collection<SpecialEntity> getAllSpecial() {
        return specialEntityRepository.findAll();
    }

    /**
     * Returns all the special entities for the given organization.
     * @param orgName the organization name;
     * @return collection of SpecialEntity for the given orgName
     */
    public Collection<SpecialEntity> getSpecialForOrganization(@Nullable final String orgName) {
        return specialEntityRepository.findAllByOrganizationName(orgName);
    }

    /**
     * Get an Entity (LEOS_ENTITY) record matching the following criteria:
     * <ol>
     *     <li>entity.organizationName = entity.name = name</li>
     *     <li>parentId = null</li>
     * </ol>
     * @param name the organization name
     * @return Optional of Entity
     * @see EntityRepository#findFirstByNameAndOrganizationNameAndParentIdIsNull(String, String)
     */
    public Optional<Entity> getOrganization(final String name) {
        return entityRepository.findFirstByNameAndOrganizationNameAndParentIdIsNull(name, name);
    }
}
