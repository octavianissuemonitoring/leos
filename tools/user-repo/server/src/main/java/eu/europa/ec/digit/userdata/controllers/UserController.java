/*
 * Copyright 2024 European Union
 *
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 *     https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and limitations under the Licence.
 */
package eu.europa.ec.digit.userdata.controllers;

import eu.europa.ec.digit.userdata.dto.UserDto;
import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.entities.SpecialUser;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.mappers.UserMapper;
import eu.europa.ec.digit.userdata.repositories.EntityRepository;
import eu.europa.ec.digit.userdata.repositories.SpecialEntityRepository;
import eu.europa.ec.digit.userdata.repositories.SpecialUserRepository;
import eu.europa.ec.digit.userdata.repositories.UserRepository;
import eu.europa.ec.digit.userdata.request.SpecialEntityRequest;
import eu.europa.ec.digit.userdata.services.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private static final Logger LOG = LoggerFactory.getLogger(UserController.class);
    private static final int MAX_RECORDS = 100;

    private final UserRepository userRepository;
    private final EntityRepository entityRepository;
    private final SpecialEntityRepository specialEntityRepository;
    private final SpecialUserRepository specialUserRepository;
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping
    @Transactional(readOnly = true)
    public Collection<User> searchUsers(
            @RequestParam(value = "searchKey") String searchKey,
            @RequestParam(value = "searchContext", required = false) String searchContext,
            @RequestParam(value = "searchReference", required = false) String searchReference) {
        return userRepository
                .findUsersByKey(searchKey.trim().replace(" ", "%").concat("%"))
                .limit(MAX_RECORDS).collect(Collectors.toList());
    }

    @GetMapping( "/{userId}")
    @Transactional(readOnly = true)
    public User getUser(@PathVariable(value = "userId") String userId) {
        return userRepository.findByLogin(userId);
    }

    @GetMapping("/jobTitle/{jobTitle}")
    @Transactional(readOnly = true)
    public Collection<User> getUsersForJobTitle(@PathVariable(value = "jobTitle") String jobTitle) {
        return userRepository.findByJobTitle(jobTitle).collect(Collectors.toList());
    }

    @GetMapping("/connectedEntity")
    @Transactional
    public Boolean addSpecialEntityForUser(@RequestBody SpecialEntityRequest request) {
        LOG.debug("Adding special entity to LEOS_SPECIAL_ENTITY table in ud-repo ---Started");
        SpecialUser specialUser = specialUserRepository.findByLogin(request.getUserId());
        if (specialUser == null) {
            LOG.debug("Special user does not exists, adding to the special user table");
            User user = getUser(request.getUserId());
            specialUser = new SpecialUser(user.getLogin(), user.getPerId(), user.getLastName(), user.getFirstName(),
                    user.getEmail());
            specialUser = specialUserRepository.save(specialUser);
            LOG.debug("Added special user to LEOS_SPECIAL_USER table in ud-repo");
        }
        if (specialUser != null) {
            LOG.debug("Searching special entity in LEOS_SPECIAL_ENTITY table");
            SpecialEntity specialEntity = specialEntityRepository.findByName(request.getEntity());
            if (specialEntity == null) {
                LOG.debug("Special entity in LEOS_SPECIAL_ENTITY table not found, adding to the table");
                Random random = new Random();
                // generate random number from 0 to 10000
                int number = random.nextInt(10000);
                specialEntity = new SpecialEntity((long)number, request.getEntity(), null,
                        request.getEntity());
                SpecialEntity insertedEntity = specialEntityRepository.save(specialEntity);
                LOG.debug("Adding special entity to LEOS_SPECIAL_ENTITY table in ud-repo ---Finished");
                return insertedEntity != null;
            } else {
                return true;
            }
        }
        return false;
    }

    @GetMapping("/{userId}/entities")
    @Transactional(readOnly = true)
    public Collection<SpecialEntity> getAllEntitiesForUser(@PathVariable String userId) {
        User user = getUser(userId);
        final Set<String> roleSet = new HashSet<>(user.getRoles());
        if (roleSet.contains("ADMIN") || roleSet.contains("SUPPORT")) {
            return specialEntityRepository.findAll();
        } else if (roleSet.contains("USER_MANAGER")) {
            List<Long> userEntityIds = user.getEntities().stream().map(Entity::getId).map(Long::valueOf).collect(Collectors.toList());
            return specialEntityRepository.findAllFullPathEntities(userEntityIds).collect(Collectors.toSet());
        } else {
            throw new IllegalStateException("User " + userId + " is not allowed to access entities");
        }
    }

    @GetMapping("/special")
    @Transactional(readOnly = true)
    public Page<SpecialUser> searchSpecialUsers(@RequestParam(value = "searchKey") final String searchKey,
                                                final Pageable pageable) {
        return userService.searchSpecial(searchKey, pageable);
    }

    @PostMapping()
    @Transactional
    public UserDto createUser(@RequestBody @Validated final UserDto userDto) {
        final SpecialUser specialUser = userMapper.mapToSpecial(userDto);
        final SpecialUser created = this.userService.addSpecialUser(specialUser);
        return userMapper.mapToDto(created);
    }
}
