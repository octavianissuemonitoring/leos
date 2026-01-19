package eu.europa.ec.digit.userdata.mappers;

import org.mapstruct.Mapper;

import java.util.HashMap;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface UserMapper {
    Map<String, String> SORT_COLUMN_MAPPING = new HashMap<String, String>(){{
        this.put("login", "USER_LOGIN");
        this.put("lastName", "USER_LASTNAME");
        this.put("firstName", "USER_FIRSTNAME");
        this.put("email", "USER_EMAIL");
        this.put("USER_LOGIN", "USER_LOGIN");
        this.put("USER_LASTNAME", "USER_LASTNAME");
        this.put("USER_FIRSTNAME", "USER_FIRSTNAME");
        this.put("USER_EMAIL", "USER_EMAIL");
    }};
}
