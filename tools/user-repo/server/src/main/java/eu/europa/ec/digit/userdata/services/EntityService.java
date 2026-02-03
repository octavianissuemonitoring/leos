package eu.europa.ec.digit.userdata.services;

import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.repositories.EntityRepository;
import eu.europa.ec.digit.userdata.repositories.SpecialEntityRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    public Collection<Entity> getAllFullPathEntitiesForUser(final User user) {
        return entityRepository
                .findAllFullPathEntities(user.getEntities().stream()
                        .map(Entity::getId).collect(Collectors.toList()))
                .collect(Collectors.toList());
    }

    public Collection<SpecialEntity> getManagedEntities(@NonNull final User user, @Nullable final String connectedEntityId) {
        final String userId = user.getLogin();
        final Set<String> roleSet = new HashSet<>(user.getRoles());
        if (roleSet.contains("ADMIN") || roleSet.contains("SUPPORT")) {
            return specialEntityRepository.findAll();
        } else if (roleSet.contains("USER_MANAGER")) {
            if (user.getEntities().stream().map(Entity::getId).noneMatch(id -> id.equals(connectedEntityId))) {
                throw new IllegalStateException("User " + userId + " is not allowed to access entity " + connectedEntityId);
            }
            return Stream
                    .concat(specialEntityRepository.findAllFullPathEntities(Collections.singletonList(connectedEntityId)),
                            specialEntityRepository.findDescendants(connectedEntityId))
                    .collect(Collectors.toSet());
        } else {
            throw new IllegalStateException("User " + userId + " is not allowed to access entities");
        }
    }

    public Collection<String> getAllOrganizations() {
        return entityRepository.findAllOrganizations()
                .collect(Collectors.toList());
    }
}
