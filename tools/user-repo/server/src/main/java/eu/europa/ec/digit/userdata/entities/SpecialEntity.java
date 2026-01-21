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
package eu.europa.ec.digit.userdata.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

@javax.persistence.Entity
@Table(name = "LEOS_SPECIAL_ENTITY")
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@Data
public class SpecialEntity implements Serializable {

    private static final long serialVersionUID = -8839395581283283812L;

    @Id
    @GeneratedValue(generator = "entity_id_generator")
    // Custom ID generator because of String ID. See StringSequenceIdGenerator for details.
    @GenericGenerator(
            name = "entity_id_generator",
            strategy = "eu.europa.ec.digit.userdata.entities.StringSequenceIdGenerator",
            parameters = {
                    @Parameter(name = "sequence_name", value = "LEOS_SPECIAL_ENTITY_SEQ"),
                    @Parameter(name = "initial_value", value = "1"),
                    @Parameter(name = "increment_size", value = "1"),
                    @Parameter(name = "optimizer", value = "pooled-lo")
            }
    )
    @Column(name = "ENTITY_ID", nullable = false)
    private String id;

    @Column(name = "ENTITY_NAME", nullable = false)
    private String name;

    @JsonIgnore
    @Column(name = "ENTITY_PARENT_ID")
    private String parentId;

    @Column(name = "ENTITY_ORG_NAME", nullable = false)
    private String organizationName;

}