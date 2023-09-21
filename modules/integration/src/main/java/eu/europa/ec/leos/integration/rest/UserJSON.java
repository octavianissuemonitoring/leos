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

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Role;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.SecurityUser;

import java.util.List;
import java.util.Set;

public class UserJSON extends User implements SecurityUser {

    @JsonCreator
    public UserJSON(
            @JsonProperty("perId") Long perId,
            @JsonProperty("login") String login,
            @JsonProperty("firstName") String firstName,
            @JsonProperty("lastName") String lastName,
            @JsonProperty("email") String email,
            @JsonProperty("entities") List<Entity> entities,
            @JsonProperty("roles") Set<Role> roles,
            @JsonProperty("subgroups") List<Subgroup> subgroups) {
        super(perId, login, firstName, lastName, email, entities, roles, subgroups);
    }

    public Set<String> getRolesToString() {
        return super.getRolesToString();
    }
}