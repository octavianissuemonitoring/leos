package eu.europa.ec.digit.userdata.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.europa.ec.digit.userdata.dto.EntityDto;
import eu.europa.ec.digit.userdata.dto.UserDto;
import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.repositories.SpecialEntityRepository;
import eu.europa.ec.digit.userdata.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles({"test", "h2"})
@SpringBootTest
@AutoConfigureMockMvc
@Rollback
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SpecialEntityRepository specialEntityRepo;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void GIVEN_no_term_AND_no_pagination_WHEN_search_THEN_all_users_returned() throws Exception {
        long count = userRepository.count();
        mockMvc.perform(get("/users/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.totalElements").value(count));
    }


    @Test
    void GIVEN_a_valid_term_AND_no_pagination_WHEN_search_THEN_filtered_users_returned() throws Exception {
        mockMvc.perform(get("/users/search").param("searchKey", "vader"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void GIVEN_no_term_AND_sorted_by_valid_field_WHEN_search_THEN_sorted_users_returned() throws Exception {
        final long count = userRepository.count();
        mockMvc.perform(get("/users/search")
                        .param("sort", "firstName")
                        .param("size", String.valueOf(count)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(count))
                .andExpect(jsonPath("$.content[0].firstName").value("ADMIN"))
                .andExpect(jsonPath("$.content[" + (count - 1) + "].firstName").value("r2d2"))
                .andExpect(jsonPath("$.totalElements").value(count));

        mockMvc.perform(get("/users/search")
                        .param("sort", "firstName,desc")
                        .param("size", String.valueOf(count)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(count))
                .andExpect(jsonPath("$.content[0].firstName").value("r2d2"))
                .andExpect(jsonPath("$.content[" + (count - 1) + "].firstName").value("ADMIN"))
                .andExpect(jsonPath("$.totalElements").value(count));
    }

    @Test
    void GIVEN_valid_dto_WHEN_create_THEN_user_persisted() throws Exception {
        Random random = new Random();
        String login = "login" + random.nextInt(10000);

        List<SpecialEntity> allEntities = specialEntityRepo.findAll();
        List<EntityDto> addedEntities = allEntities.stream()
                .map(e -> new EntityDto(e.getId(), e.getName(), e.getOrganizationName()))
                .limit(5)
                .toList();

        UserDto userDto = new UserDto(login, "O'Brien", "émily-Claire", "email@email", addedEntities, Arrays.asList("ADMIN", "SUPPORT"), null);
        mockMvc.perform(post("/users")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(userDto))).andExpect(status().isOk());

        User user = userRepository.findByLogin(login);
        assertEquals("émily-Claire", user.getFirstName());
        assertEquals("O'Brien", user.getLastName());
        assertEquals("email@email", user.getEmail());
        assertEquals(addedEntities.stream().map(EntityDto::getId).collect(Collectors.toSet()),
                     user.getEntities().stream().map(Entity::getId).collect(Collectors.toSet()));
        assertTrue(user.getRoles().containsAll(Arrays.asList("ADMIN", "SUPPORT", "USER")), "Expected user to have roles [ADMIN, SUPPORT, USER]");
    }

    @Test
    void GIVEN_entity_not_exists_WHEN_create_THEN_user_persisted() throws Exception {
        Random random = new Random();
        String login = "login" + random.nextInt(10000);

        List<EntityDto> addedEntities = List.of(new EntityDto("nonexistent", "name", "org"));


        UserDto userDto = new UserDto(login, "last", "first", "email@email", addedEntities, Arrays.asList("ADMIN", "SUPPORT"), null);
        mockMvc.perform(post("/users")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isNotFound());

        User user = userRepository.findByLogin(login);
        assertNull(user);
    }

    @Test
    void GIVEN_entities_and_roles_not_set_AND_dateCreated_set_WHEN_create_THEN_date_ignored_AND_user_role_present() throws Exception {
        Random random = new Random();
        String login = "login" + random.nextInt(10000);

        UserDto userDto = new UserDto(login, "last", "first", "email@email", null, null, new Date(0));
        mockMvc.perform(post("/users")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(userDto))).andExpect(status().isOk());

        User user = userRepository.findByLogin(login);
        assertTrue(user.getDateCreated().getTime() > userDto.getDateCreated().getTime(),
                "Expected user.DATE_CREATED " + user.getDateCreated() + " to be greater than the dto.dateCreated " + userDto.getDateCreated().getTime());
        assertArrayEquals(new String[]{"USER"}, user.getRoles().toArray());
        assertTrue(user.getEntities().isEmpty(), "Expected created user to have no entities");
    }


    @Test
    void GIVEN_an_existing_login_WHEN_create_THEN_conflict() throws Exception {
        UserDto userDto = new UserDto("admin", "last", "first", "email@email", null, null, null);
        mockMvc.perform(post("/users")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isConflict());
    }


    @Test
    void GIVEN_login_with_spaces_WHEN_create_THEN_bad_request() throws Exception {
        UserDto userDto = new UserDto("admin 123", "last", "first", "email@email", null, null, null);
        mockMvc.perform(post("/users")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void GIVEN_fields_with_trailing_spaces_WHEN_create_THEN_strings_trimmed() throws Exception {
        Random random = new Random();
        String login = "login" + random.nextInt(10000);

        UserDto userDto = new UserDto(login, "  la st", " fi rst ", "email@email", null, null, null);
        mockMvc.perform(post("/users")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(userDto))).andExpect(status().isOk());

        User user = userRepository.findByLogin(login);
        assertEquals("fi rst", user.getFirstName());
        assertEquals("la st", user.getLastName());
    }

    @Test
    void GIVEN_login_exists_with_different_letter_case_WHEN_create_THEN_conflict() throws Exception {
        UserDto userDto = new UserDto("Admin", "last", "first", "email@email", null, null, null);
        mockMvc.perform(post("/users")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isConflict());
    }

    @Test
    void GIVEN_names_with_invalid_chars_WHEN_create_THEN_bad_request() throws Exception {
        char[] charsToAvoid = {'\\', '%', '"', '+', '[', ']', '*', '?', '^', '$', '@', '!', '#', '&', '/', '(', ')', '{', '}', '`', '~', '<', '>'};

        for (char c : charsToAvoid) {
            Random random = new Random();
            String login = "login" + random.nextInt(10000);
            UserDto userDto = new UserDto(login, "last" + c, "first", "email@email", null, null, null);
            mockMvc.perform(post("/users")
                            .contentType("application/json")
                            .content(objectMapper.writeValueAsString(userDto)))
                    .andExpect(result -> assertEquals(400, result.getResponse().getStatus(),
                        "Expected 400 for lastName with character: '" + c + "'"));
            userDto = new UserDto(login, "last", "first" + c, "email@email", null, null, null);
            mockMvc.perform(post("/users")
                            .contentType("application/json")
                            .content(objectMapper.writeValueAsString(userDto)))
                    .andExpect(result -> assertEquals(400, result.getResponse().getStatus(),
                            "Expected 400 for firstName with character: '" + c + "'"));
        }
    }
}
