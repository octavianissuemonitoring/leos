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
package eu.europa.ec.leos.services.user;

import com.fasterxml.jackson.core.JsonProcessingException;
import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Role;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.AuthenticatedUser;
import eu.europa.ec.leos.security.SecurityUser;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserServiceImpl.class);

    private UsersProvider usersClient;

    @Autowired
    public UserServiceImpl(UsersProvider usersClient) {
        this.usersClient = usersClient;
    }

    @Override
    public User getUser(String login) {
        User result = usersClient.getUserByLogin(login);
        return result;
    }

    @Override
    public List<User> searchUsersByKey(String key) {
        List<User> result = usersClient.searchUsers(key);
        return result;
    }

    @Override
    public List<String> getSubgroupNames() {
        List<String> result = usersClient.getSubgroupNames();
        return result;
    }

    @Override
    public List<Subgroup> searchSubgroups() {
        List<Subgroup> result = usersClient.searchSubgroups();
        return result;
    }

    @Override
    public List<Subgroup> searchSubgroupsByName(String name) {
        List<Subgroup> result = usersClient.searchSubgroupsByName(name);
        return result;
    }

    @Override
    public List<User> searchUsersBySubgroupKey(String key) {
        List<User> result = usersClient.searchUsersBySubgroup(key);
        return result;
    }

    @Override
    public List<User> searchUsersInContextByKeyAndReference(String key, String searchContext, String searchReference) {
        List<User> result = usersClient.searchUsersInContext(key, searchContext, searchReference);
        return result;
    }

    @Override
    public void switchUser(String login) {
        Validate.notNull(login, "login is required!");
        LOG.debug("User switch request received for user -" + login);
        PreAuthenticatedAuthenticationToken preAuthRequest =
                new PreAuthenticatedAuthenticationToken(new AuthenticatedUser(usersClient.getUserByLogin(login)), "");
        preAuthRequest.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(preAuthRequest);
        LOG.debug("User switch request is successful. New user is -" + login);
    }

    @Override
    public void switchUserWithAuthorities(String login, Collection<? extends GrantedAuthority> authorities) {
        Validate.notNull(login, "login is required!");
        LOG.debug("User switch request received for user -" + login);
        PreAuthenticatedAuthenticationToken preAuthRequest =
                new PreAuthenticatedAuthenticationToken(new AuthenticatedUser(usersClient.getUserByLogin(login)), "", authorities);
        SecurityContextHolder.getContext().setAuthentication(preAuthRequest);
        LOG.debug("User switch request is successful. New user is -" + login);
    }

    @Override
    public Authentication createUserWithAuthorities(String login) {
        Validate.notNull(login, "login is required!");
        LOG.debug("Create user received for user -" + login);
        User user = usersClient.getUserByLogin(login);
        List<GrantedAuthority> allRoles = new ArrayList<GrantedAuthority>();
        if(user instanceof SecurityUser) {
            Set<String> leosRoles = ((SecurityUser) user).getRolesToString();
            leosRoles.forEach(auth -> {
                allRoles.add(new SimpleGrantedAuthority(auth));
            });
        }
        PreAuthenticatedAuthenticationToken preAuthRequest = new PreAuthenticatedAuthenticationToken(new AuthenticatedUser(user), "", allRoles);
        preAuthRequest.setAuthenticated(true);
        LOG.debug("Create user is successful. User is - " + login);
        return preAuthRequest;
    }

    @Override
    public User save(User user) throws JsonProcessingException {
        usersClient.save(user);
        LOG.debug("User successfully created. User is - " + user.getLogin());
        return user;
    }

    @Override
    public Set<Role> getRoles(){
        Set<Role> result = usersClient.getRoles();
        return result;
    }

    @Override
    public Set<Subgroup> getSubgroups(){
        Set<Subgroup> result = usersClient.getSubgroups();
        return result;
    }

    @Override
    public Set<Entity> getEntities(){
        Set<Entity> result = usersClient.getEntities();
        return result;
    }

    @Override
    public void delete(User user) throws JsonProcessingException {
        usersClient.delete(user);
        LOG.debug("User successfully deleted. User is - " + user.getLogin());
    }
}
