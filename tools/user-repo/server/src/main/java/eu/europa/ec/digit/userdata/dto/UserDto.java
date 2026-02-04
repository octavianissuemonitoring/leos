package eu.europa.ec.digit.userdata.dto;

import eu.europa.ec.digit.userdata.dto.validationgroup.Create;
import eu.europa.ec.digit.userdata.dto.validationgroup.Update;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(of = "login")
public class UserDto {
    @NotBlank(groups = Create.class)
    @Null(groups = Update.class)
    private String login;

    @NotBlank(groups = Create.class)
    private String lastName;

    @NotBlank(groups = Create.class)
    private String firstName;

    @NotBlank(groups = Create.class)
    private String email;

    private List<EntityDto> entities;

    private List<String> roles;

    private Date dateCreated;
}
