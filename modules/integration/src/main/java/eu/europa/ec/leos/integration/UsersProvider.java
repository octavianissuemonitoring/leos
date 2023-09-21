/*
 * Copyright 2017 European Commission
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
package eu.europa.ec.leos.integration;

import com.fasterxml.jackson.core.JsonProcessingException;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Role;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.SecurityUserProvider;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Set;

public interface UsersProvider extends SecurityUserProvider {
    List<User> searchUsers(String searchKey);

    List<User> searchUsersBySubgroup(String searchKey);

    List<Subgroup> searchSubgroupsByName(String name);

    List<Subgroup> searchSubgroups();

    List<String> getSubgroupNames();

    List<User> searchUsersInContext(String searchKey, String searchContext, String searchReference);

    User getUserByLogin(String userId);

    List<String> searchUsersByEntityIdAndKey(String entity, String searchKey);

    ResponseEntity<User> save(User user) throws JsonProcessingException;

    Set<Role> getRoles();

    Set<Subgroup> getSubgroups();

    Set<Entity> getEntities();

    void delete(User user) throws JsonProcessingException;
}
