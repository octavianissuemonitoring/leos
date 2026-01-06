package eu.europa.ec.digit.userdata.services;

import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.repositories.UserRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public List<User> getUsersForEntity(@NonNull final String entityId) {
        return userRepository.findByEntitiesId(entityId).collect(Collectors.toList());
    }

    public User getUser(String userId) {
        return userRepository.findByLogin(userId);
    }

    public Collection<User> search(@NonNull final String searchKey, @NonNull final String organization, final Long limit) {
        return userRepository
                .findUsersByKeyAndOrganization(
                        searchKey.trim().replace(" ", "%").concat("%"),
                        organization)
                .limit(limit != null && limit > 0 ? limit : Long.MAX_VALUE).collect(Collectors.toList());
    }
}
