package eu.europa.ec.digit.userdata.services;

import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.repositories.EntityRepository;
import eu.europa.ec.digit.userdata.repositories.SpecialEntityRepository;
import lombok.RequiredArgsConstructor;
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
        final Optional<Entity> byName = entityRepository.findByName(name);
        if (byName.isPresent()) {
            throw new IllegalArgumentException("page.workspace.administration.entity-info.entity-name-conflict");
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
}
