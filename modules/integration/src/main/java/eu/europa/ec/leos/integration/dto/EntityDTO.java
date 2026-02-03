package eu.europa.ec.leos.integration.dto;

import lombok.*;

import java.io.Serializable;

@EqualsAndHashCode(of = {"id"})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class EntityDTO implements Serializable {

    private static final long serialVersionUID = 7727461372817817872L;

    private String id;
    private String name;
    private String organizationName;
    private String parentId;

    public EntityDTO(String id, String name, String organizationName) {
        this.id = id;
        this.name = name;
        this.organizationName = organizationName;
    }
}