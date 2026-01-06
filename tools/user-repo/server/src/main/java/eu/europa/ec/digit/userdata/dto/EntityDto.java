package eu.europa.ec.digit.userdata.dto;

import eu.europa.ec.digit.userdata.dto.validationgroup.Create;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;

@Data
@EqualsAndHashCode(of = "id")
public class EntityDto {

    @Null(groups = Create.class)
    private String id;

    @NotNull(groups = Create.class)
    @NotEmpty(groups = Create.class)
    private String name;

    private String organizationName;
}
