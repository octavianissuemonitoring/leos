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
package eu.europa.ec.leos.web.model;

import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;

import java.util.Objects;

/*Note: this class has a natural ordering that is inconsistent with equals.*/
public class UserVO extends User implements Comparable {

    private Entity selectedEntity;
    private Subgroup selectedSubgroup;

    public UserVO(User user) {
        super(user.getId(), user.getLogin(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getEntities(), user.getRoles(), user.getSubgroups());
    }

    public UserVO(User user, Entity selectedEntity, Subgroup selectedSubgroup) {
        super(user.getId(), user.getLogin(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getEntities(), user.getRoles(), user.getSubgroups());
        this.selectedEntity = selectedEntity;
        this.selectedSubgroup = selectedSubgroup;
    }

    public void setEntity(String entity){ //exposed for collaborator editing
    }

    public String getEntity() {
        if(selectedEntity != null) {
            return selectedEntity.getName();
        } else {
            return getDefaultEntity() != null ? getDefaultEntity().getName() : null;
        }
    }

    public void setSubgroup(String subgroup){ //exposed for collaborator editing
    }

    public String getSubgroup() {
        if(selectedSubgroup != null) {
            return selectedSubgroup.getName();
        } else {
            return null;
        }
    }

    public Subgroup getSelectedSubgroup() {
        return selectedSubgroup;
    }

    public void setSelectedSubgroup(Subgroup subgroup) {
        this.selectedSubgroup = subgroup;
    }


    public Entity getSelectedEntity() {
        return selectedEntity;
    }

    public void setSelectedEntity(Entity entity) {
        this.selectedEntity = entity;
    }

    public String getNameWithOrg() {
        StringBuilder nameWithOrg = new StringBuilder(getName());
        if (getDefaultEntity() != null) {
            nameWithOrg.append(" (");
            if (this.selectedEntity != null) {
                nameWithOrg.append(this.selectedEntity.getName());
            } else {
                nameWithOrg.append(getDefaultEntity().getName());
            }
            nameWithOrg.append(")");
        }
        return nameWithOrg.toString();
    }

    /*Presence of  setLogin and setName is required as com.vaadin.server.JsonCodec.encodeObject() reads properties
    of beans using getter and setter methods via see om.vaadin.server.JsonCodec.MethodProperty.find(type).
    But it is not called. So keeping the implementation as blank for setLogin and setName*/
    public void setLogin(String login){ //exposed for editor extension
        throw new UnsupportedOperationException("Setting login is not supported!!!");
    }

    public void setName(String name){ //exposed for editor extension
        throw new UnsupportedOperationException("Setting name is not supported!!!");
    }

    @Override public int compareTo(Object o) {
        if (o == null) {
            return -1;
        }
        UserVO other = (UserVO) o;
        return getName().compareTo(other.getName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserVO)) return false;
        if (getLogin() == null) return false;
        if (getSelectedEntity() == null) return false;

        UserVO userVO = (UserVO) o;

        return getLogin().equals(userVO.getLogin()) && getSelectedEntity().equals(userVO.getSelectedEntity());
    }


    @Override
    public UserVO clone() throws CloneNotSupportedException {
        return (UserVO) super.clone();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLogin(), getSelectedEntity());
    }
}
