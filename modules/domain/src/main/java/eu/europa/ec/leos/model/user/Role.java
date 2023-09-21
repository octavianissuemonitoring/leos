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

import java.io.Serializable;

public class Role implements Serializable {

    private static final long serialVersionUID = 7727461372817817872L;

    private String role;
    private String roleDesc;

    public Role() {
    }

    public Role(String role, String roleDesc) {
        this.role = role;
        this.roleDesc = roleDesc;
    }

    public Role(String role) {
        this.role = role;
        this.roleDesc = "";
    }

    public String getRole() {
        return role;
    }

    public String getRoleDesc() {
        return roleDesc;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setRoleDesc(String roleDesc) {
        this.roleDesc = roleDesc;
    }
}
