package eu.europa.ec.digit.userdata.mappers;

import eu.europa.ec.digit.userdata.dto.UserDto;
import eu.europa.ec.digit.userdata.entities.SpecialUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.HashMap;
import java.util.Map;

@Mapper(componentModel = "spring", uses = {EntityMapper.class})
public interface UserMapper {
    Map<String, String> SORT_COLUMN_MAPPING = new HashMap<String, String>(){{
        this.put("login", "USER_LOGIN");
        this.put("lastName", "USER_LASTNAME");
        this.put("firstName", "USER_FIRSTNAME");
        this.put("email", "USER_EMAIL");
        this.put("dateCreated", "DATE_CREATED");
        this.put("USER_LOGIN", "USER_LOGIN");
        this.put("USER_LASTNAME", "USER_LASTNAME");
        this.put("USER_FIRSTNAME", "USER_FIRSTNAME");
        this.put("USER_EMAIL", "USER_EMAIL");
        this.put("DATE_CREATED", "DATE_CREATED");
    }};

    @Mapping(target = "perId", constant = "0L")
    SpecialUser mapToSpecial(UserDto dto);

    UserDto mapToDto(SpecialUser entity);
}
