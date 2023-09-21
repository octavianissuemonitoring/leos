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

import eu.europa.ec.leos.model.user.Subgroup;

/*Note: this class has a natural ordering that is inconsistent with equals.*/
public class SubgroupVO extends Subgroup implements Comparable {

    public SubgroupVO(Subgroup subgroup) {
        super(subgroup.getId(), subgroup.getName(), subgroup.getDescription());
    }

    @Override public int compareTo(Object o) {
        if (o == null) {
            return -1;
        }
        SubgroupVO other = (SubgroupVO) o;
        return getName().compareTo(other.getName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        else
            return false;
    }

}
