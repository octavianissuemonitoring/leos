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
package eu.europa.ec.leos.integration.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Role;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.SecurityContext;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestOperations;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Component
class UsersClientImpl implements UsersProvider {
    private static Logger LOG = LoggerFactory.getLogger(UsersClientImpl.class);

    @Value("#{integrationProperties['leos.user.repository.url']}")
    private String repositoryUrl;

    @Value("#{integrationProperties['leos.role.repository.roles.uri']}")
    private String repositoryUrlRoles;

    @Value("#{integrationProperties['leos.role.repository.subgroups.uri']}")
    private String repositoryUrlSubgroups;

    @Value("#{integrationProperties['leos.role.repository.entities.uri']}")
    private String repositoryUrlEntities;

    @Value("#{integrationProperties['leos.user.repository.searchsubgroupbykey.uri']}")
    private String searchSubgroupByKeyUri;

    @Value("#{integrationProperties['leos.user.repository.users.uri']}")
    private String repositoryUrlUsers;

    @Value("#{integrationProperties['leos.user.repository.findbylogin.uri']}")
    private String findByLoginUri;

    @Value("#{integrationProperties['leos.user.repository.searchbykey.uri']}")
    private String searchByKeyUri;

    @Value("#{integrationProperties['leos.user.repository.searchbyentity.uri']}")
    private String searchByEntityUri;

    @Value("#{integrationProperties['leos.user.repository.searchsubgroupNames.uri']}")
    private String searchsubgroupNamesUri;

    @Value("#{integrationProperties['leos.user.repository.searchsubgroups.uri']}")
    private String searchSubgroupsUri;

    @Value("#{integrationProperties['leos.user.repository.searchbyentitykey.uri']}")
    private String findByEntityKeyUri;

    @Autowired
    private RestOperations restTemplate;

    @Autowired
    private SecurityContext securityContext;

    @Override
    public List<User> searchUsers(String searchKey) {
        Validate.notNull(searchKey, "Search Key must not be null!");

        final String uri = repositoryUrl + searchByKeyUri;
        Map<String, String> params = new HashMap<String, String>();
        params.put("searchKey", searchKey);

        List<UserJSON> results = null;
        try {
            ResponseEntity<List<UserJSON>> entity = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<List<UserJSON>>() {
            }, params);
            results = entity.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching user. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptyList();
        }
        List<User> users = (List<User>) (List<? extends User>) results;
        return users;
    }

    @Override
    public List<Subgroup> searchSubgroupsByName(String name) {
        Validate.notNull(name, "Name must not be null!");

        final String uri = repositoryUrl + searchSubgroupByKeyUri;
        Map<String, String> params = new HashMap<String, String>();
        params.put("name", name);

        List<SubgroupJSON> results = null;
        try {
            ResponseEntity<List<SubgroupJSON>> subgroup = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<List<SubgroupJSON>>() {
            }, params);
            results = subgroup.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching user. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptyList();
        }
        List<Subgroup> subgroups = (List<Subgroup>) (List<? extends Subgroup>) results;
        return subgroups;
    }

    @Override
    public List<Subgroup> searchSubgroups() {
        final String uri = repositoryUrl + searchSubgroupsUri;

        List<SubgroupJSON> results = null;
        try {
            ResponseEntity<List<SubgroupJSON>> subgroup = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<List<SubgroupJSON>>() {
            });
            results = subgroup.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching user. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptyList();
        }
        List<Subgroup> subgroups = (List<Subgroup>) (List<? extends Subgroup>) results;
        return subgroups;
    }

    @Override
    public List<String> getSubgroupNames() {

        final String uri = repositoryUrl + searchsubgroupNamesUri;

        List<String> results = null;
        try {
            ResponseEntity<List<String>> subgroups = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<List<String>>() {
            });
            results = subgroups.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching user. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptyList();
        }
        List<String> subgroups = (List<String>) (List<? extends String>) results;
        return subgroups;
    }

    @Override
    public List<User> searchUsersBySubgroup(String searchKey) {
        Validate.notNull(searchKey, "Search Key must not be null!");

        final String uri = repositoryUrl + searchByEntityUri;
        Map<String, String> params = new HashMap<String, String>();
        params.put("searchKey", searchKey);

        List<User> results;
        try {
            ResponseEntity<List<User>> entity = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<List<User>>() {
            }, params);
            results = entity.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching user. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptyList();
        }
        return results;
    }

    @Override
    public List<User> searchUsersInContext(String searchKey, String searchContext, String searchReference) {
        Validate.notNull(searchKey, "Search Key must not be null!");

        final String uri = repositoryUrl + "/users";

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("searchKey", searchKey)
                .queryParam("searchContext", searchContext.replaceAll(" ", ""))
                .queryParam("searchReference", searchReference);

        List<UserJSON> results;
        try {
            ResponseEntity<List<UserJSON>> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, null, new ParameterizedTypeReference<List<UserJSON>>() {
            });
            results = entity.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching user. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptyList();
        }
        List<User> users = (List<User>) (List<? extends User>) results;
        return users;
    }

    @Override
    @Cacheable(value = "users")
    public User getUserByLogin(String userId) {
        final String uri = repositoryUrl + findByLoginUri;
        Validate.notNull(userId, "User ID must not be null!");
        Map<String, String> params = new HashMap<String, String>();
        params.put("userId", userId);
        UserJSON result;
        try {
            LOG.debug("Searching for user: {}", userId);
            result = restTemplate.getForObject(uri, UserJSON.class, params);
        } catch (RestClientException e) {
            LOG.warn("Exception while getting user by login. Failed calling: {}, Exception: () ", uri, e.getMessage());
            throw new RuntimeException("Unable to look at user with login ", e);
        }

        return result;
    }

    @Override
    public List<String> searchUsersByEntityIdAndKey(String entity, String searchKey) {
        final String uri = repositoryUrl + findByEntityKeyUri;

        Validate.notNull(entity, "Entity must not be null!");
        Validate.notNull(searchKey, "Search Key must not be null!");

        Map<String, String> params = new HashMap<String, String>();
        params.put("entity", entity);
        params.put("searchKey", searchKey);

        List<String> results = null;
        try {
            results = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<List<String>>() {
            }).getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while searching for users in an entity. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptyList();
        }

        return results;
    }

    @Override
    public ResponseEntity<User> save(User user) throws JsonProcessingException {
        final String uri = repositoryUrl + repositoryUrlUsers;

        HttpHeaders headers = getHttpHeaders();
        String reqBodyData = getReqBodyData(user);
        HttpEntity<String> request = new HttpEntity<>(reqBodyData, headers);

        ResponseEntity<User> response;
        try {
            response = restTemplate.postForEntity(uri, request, User.class);
            LOG.debug("User successfully saved: {}", reqBodyData);
        } catch (RestClientException e) {
            LOG.debug("An error occurred while saving the user: {}", reqBodyData);
            throw new RuntimeException("Unable to save user", e);
        }
        return response;
    }

    @Override
    public Set<Role> getRoles() {
        final String uri = repositoryUrl + repositoryUrlRoles;

        Set<Role> results;
        try {
            ResponseEntity<Set<Role>> entity = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<Set<Role>>() {
            });
            results = entity.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching roles. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptySet();
        }
        return results;
    }

    @Override
    public Set<Subgroup> getSubgroups() {
        final String uri = repositoryUrl + repositoryUrlSubgroups;

        Set<Subgroup> results;
        try {
            ResponseEntity<Set<Subgroup>> subgroup = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<Set<Subgroup>>() {
            });
            results = subgroup.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching roles. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptySet();
        }
        return results;
    }

    @Override
    public Set<Entity> getEntities() {
        final String uri = repositoryUrl + repositoryUrlEntities;

        Set<Entity> results;
        try {
            ResponseEntity<Set<Entity>> entity = restTemplate.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<Set<Entity>>() {
            });
            results = entity.getBody();
        } catch (RestClientException e) {
            LOG.warn("Exception while getting searching entities. Failed calling: {}, Exception: () ", uri, e.getMessage());
            results = Collections.emptySet();
        }
        return results;
    }

    @Override
    public void delete(User user) throws JsonProcessingException {
        final String uri = repositoryUrl + repositoryUrlUsers;

        HttpHeaders headers = getHttpHeaders();
        String reqBodyData = getReqBodyData(user);
        HttpEntity<String> request = new HttpEntity<>(reqBodyData, headers);

        try {
            restTemplate.exchange(uri, HttpMethod.DELETE, request, User.class);
            LOG.debug("User successfully deleted: {}", user);
        } catch (RestClientException e) {
            LOG.warn("An error occurred while deleting the user: {}", user.getLogin());
            throw new RuntimeException("Unable to delete user", e);
        }
    }

    private static String getReqBodyData(User user) throws JsonProcessingException {
        String reqBodyData = new ObjectMapper().writeValueAsString(user);
        return reqBodyData;
    }

    private static HttpHeaders getHttpHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}