/*
 * Copyright 2019 European Commission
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
package eu.europa.ec.digit.userdata.entities;

import org.hibernate.annotations.LazyCollection;
import org.hibernate.annotations.LazyCollectionOption;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

@javax.persistence.Entity
@Table(name = "LEOS_USER")
public class User implements Serializable {

    private static final long serialVersionUID = -242509624358432413L;

    @Id
    @Column(name = "USER_LOGIN", nullable = false, updatable = true)
    private String login;

    @Column(name = "USER_PER_ID", nullable = false, insertable = false, updatable = false)
    private Long id;

    @Column(name = "USER_LASTNAME", nullable = false)
    private String lastName;

    @Column(name = "USER_FIRSTNAME", nullable = false)
    private String firstName;

    @Column(name = "USER_EMAIL", nullable = false)
    private String email;

    //@JsonIgnore
    @OneToMany
    @LazyCollection(LazyCollectionOption.FALSE)
    @JoinTable(name = "LEOS_USER_ROLE", joinColumns = @JoinColumn(name = "USER_LOGIN"), inverseJoinColumns = @JoinColumn(name = "ROLE_NAME"))
    private List<Role> roles;

    @OneToMany
    @LazyCollection(LazyCollectionOption.FALSE)
    @JoinTable(name = "LEOS_USER_ENTITY", joinColumns = @JoinColumn(name = "USER_LOGIN"), inverseJoinColumns = @JoinColumn(name = "ENTITY_ID"))
    @OrderBy("ENTITY_NAME, ENTITY_ORG_NAME")
    private List<Entity> entities;

    @OneToMany
    @LazyCollection(LazyCollectionOption.FALSE)
    @JoinTable(name = "LEOS_USER_SUBGROUP", joinColumns = @JoinColumn(name = "USER_LOGIN"), inverseJoinColumns = @JoinColumn(name = "SUBGROUP_ID"))
    @OrderBy("SUBGROUP_NAME")
    private List<Subgroup> subgroups;

    public User() {
    }

    public User(String login, Long id, String lastName, String firstName,
            String email, List<Role> roles, List<Entity> entities, List<Subgroup> subgroups) {
        this.login = login;
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.email = email;
        this.entities = entities;
        this.roles = roles;
        this.subgroups = subgroups;
    }

    public String getLogin() {
        return login;
    }

    public Long getId() {
        return id;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getEmail() {
        return email;
    }

    public List<Role> getRoles() {
        roles.add(new Role("USER","Default USER role"));
        return roles;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public List<Subgroup> getSubgroups() {
        return subgroups;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }

    public void setEntities(List<Entity> entities) {
        this.entities = entities;
    }

    public void setSubgroups(List<Subgroup> subgroups) { this.subgroups = subgroups; }
}
