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
package eu.europa.ec.digit.userdata.controllers;

import eu.europa.ec.digit.userdata.entities.Subgroup;
import eu.europa.ec.digit.userdata.repositories.SubgroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.stream.Collectors;

@RestController
public class SubgroupController {

    @Autowired
    SubgroupRepository subgroupRepository;

    @RequestMapping(method = RequestMethod.GET, path = "/subgroupNames")
    @Transactional(readOnly = true)
    public Collection<String> getAllSubgroupNames() {
        return subgroupRepository.findAllSubgroupNames()
                .collect(Collectors.toList());
    }

    @RequestMapping(method = RequestMethod.GET, path = "/subgroups")
    @Transactional(readOnly = true)
    public Collection<Subgroup> getAllSubgroups() {
        return subgroupRepository.findAllSubgroups()
                .collect(Collectors.toList());
    }

    @RequestMapping(method = RequestMethod.GET, path = "/subgroups/{name}")
    @Transactional(readOnly = true)
    public Collection<Subgroup> getFullSubgroupByName(
            @PathVariable(value = "name", required = true) String name) {
        return subgroupRepository
                .findSubgroupsByKey(name.trim().replace(" ", "%").concat("%"))
                .collect(Collectors.toList());

    }
}