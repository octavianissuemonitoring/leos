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
package eu.europa.ec.leos.security;

import eu.europa.ec.leos.model.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedGrantedAuthoritiesUserDetailsService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class LeosSecurityUserService implements UserDetailsService {

    private final SecurityUserProvider userProvider;

    @Autowired
    public LeosSecurityUserService(SecurityUserProvider userProvider) {
        this.userProvider = userProvider;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            User user = userProvider.getUserByLogin(username);
            if (user == null) {
                throw new UsernameNotFoundException("User not found: " + username);
            }

            AuthenticatedUser authenticatedUser = new AuthenticatedUser(user, "demo");

            List<GrantedAuthority> authorities = new ArrayList<>();
            if (user instanceof SecurityUser securityUser) {
                authorities.add(new SimpleGrantedAuthority("LEOS_USER"));
//                for (String role : securityUser.getRoles()) {
//                    authorities.add(new SimpleGrantedAuthority(role));
//                }
            }

            authenticatedUser.setAuthorities(authorities);
            return authenticatedUser;

        } catch (Exception ex) {
            throw new UsernameNotFoundException("Failed to load user: " + username, ex);
        }
    }
}