package eu.europa.ec.digit.userdata.dto;

import eu.europa.ec.digit.userdata.dto.validationgroup.Create;
import eu.europa.ec.digit.userdata.dto.validationgroup.Update;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;
import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(of = "login")
public class UserDto {
    @NotNull(groups = {Create.class, Update.class})
    @Size(min = 1, max = 50, groups = {Create.class, Update.class})
    private String login;

    @NotNull(groups = {Create.class}) // Old value will be kept if null on update
    @Size(min = 1, max = 50, groups = {Create.class, Update.class})
    private String lastName;

    @NotNull(groups = {Create.class}) // Old value will be kept if null on update
    @Size(min = 1, max = 50, groups = {Create.class, Update.class})
    private String firstName;

    @NotBlank(groups = Create.class) // Old value will be kept if null on update
    @Email(groups = {Create.class, Update.class})
    private String email;

    // Old value will be kept if null on update
    private List<EntityDto> entities;

    // Old value will be kept if null on update
    private List<String> roles;

    // Automatically generated value
    @Null(groups = {Create.class, Update.class})
    private Date dateCreated;
}
