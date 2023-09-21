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
package eu.europa.ec.leos.model.user;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class User implements Serializable {

    private static final long serialVersionUID = 8047079864010876424L;

    private Long id;

    private String login;

    private String firstName;

    private String lastName;

    private String email;

    private List<Entity> entities;

    private Set<Role> roles;

    private List<Subgroup> subgroups;

    private Entity connectedEntity;

    private Subgroup connectedSubgroup;

    public User() {
    }

    public User(Long id, String login, String firstName, String lastName, String email, List<Entity> entities, Set<Role> roles, List<Subgroup> subgroups) {
        this.id = id;
        this.login = login;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.entities = entities;
        this.roles = roles;
        this.subgroups = subgroups;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    //Ideally it should not be possible to change the login once created.
    public void setLogin(String login) {
        this.login = login;
    }

    public String getLogin() {
        return login;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getFirstName() {
        return this.firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public void setEntities(List<Entity> entities) {
        this.entities = entities;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Subgroup getDefaultSubgroup() {
        if(getConnectedSubgroup() != null) {
            return connectedSubgroup;
        }
        return subgroups != null && !subgroups.isEmpty() ? subgroups.get(0) : null;
    }

    public String getEmail() {
        return email;
    }

    public void setRoles(Set<Role> roles) { this.roles = roles; }

    public Set<Role> getRoles() {
        return roles;
    }

    public List<Subgroup> getSubgroups() {
        return subgroups;
    }

    public void setSubgroups(List<Subgroup> subgroups) {
        this.subgroups = subgroups;
    }

    @JsonIgnore
    public Entity getConnectedEntity() { return connectedEntity; }

    @JsonIgnore
    public void setConnectedEntity(Entity connectedEntity) { this.connectedEntity = connectedEntity; }

    @JsonIgnore
    public Subgroup getConnectedSubgroup() { return connectedSubgroup; }

    @JsonIgnore
    public void setConnectedSubgroup(Subgroup connectedSubgroup) { this.connectedSubgroup = connectedSubgroup; }

    @JsonIgnore
    public Entity getDefaultEntity() {
        if (getConnectedEntity() != null) {
            return connectedEntity;
        }
        return entities != null && !entities.isEmpty() ? entities.get(0) : null;
    }

    @Override
    public String toString() {
        return login;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        if (getLogin() == null) return false;

        User user = (User) o;

        return getLogin().equals(user.getLogin());
    }

    @JsonIgnore
    public String getName() {
        return lastName + " " + firstName;
    }

    @JsonIgnore
    public Set<String> getRolesToString() {
        return roles.stream().map(role -> role.getRole()).collect(Collectors.toSet());
    }

    @JsonIgnore
    public Set<String> getSubgroupsToString() {
        return subgroups.stream().map(subgroup -> subgroup.getName()).collect(Collectors.toSet());
    }

    @JsonIgnore
    public boolean isPersisted() {
        return id != null;
    }

    @Override
    public int hashCode() {
        //Reason for using login: In OS release, we set Id as 0 for all users. so login is better contender
        return ((getLogin() == null) ? 0 : getLogin().hashCode());
    }
}