package eu.europa.ec.digit.userdata.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.europa.ec.digit.userdata.dto.EntityDto;
import eu.europa.ec.digit.userdata.entities.Entity;
import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.entities.User;
import eu.europa.ec.digit.userdata.mappers.EntityMapper;
import eu.europa.ec.digit.userdata.services.EntityService;
import eu.europa.ec.digit.userdata.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EntityController.class)
class EntityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntityService entityService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private EntityMapper entityMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllOrganizations_ShouldReturnOrganizations() throws Exception {
        List<String> organizations = Arrays.asList("Org1", "Org2");
        when(entityService.getAllOrganizations()).thenReturn(organizations);

        mockMvc.perform(get("/entities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void searchUsersByOrganizationAndKey_ShouldReturnUsers() throws Exception {
        List<User> users = Arrays.asList(
                new User("1", 1L, "first", "last", "a@b.com", "job", new ArrayList<>(), new ArrayList<>()),
                new User("2", 2L, "first", "last", "XXXXXXX", "job", new ArrayList<>(), new ArrayList<>()));
        when(userService.search(anyString(), anyString(), any(Long.class))).thenReturn(users);

        mockMvc.perform(get("/entities/testOrg/users")
                        .param("searchKey", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAllFullPathEntitiesForUser_ShouldReturnEntities() throws Exception {
        User user = new User();
        List<Entity> entities = Arrays.asList(new Entity(), new Entity());
        when(userService.getUser(anyString())).thenReturn(user);
        when(entityService.getEntitiesForUser(any(User.class))).thenReturn(entities);

        mockMvc.perform(get("/entities/userId123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getUsersForEntity_ShouldReturnUsers() throws Exception {
        List<User> users = Arrays.asList(
                new User("1", 1L, "first", "last", "a@b.com", "job", new ArrayList<>(), new ArrayList<>()),
                new User("2", 2L, "first", "last", "XXXXXXX", "job", new ArrayList<>(), new ArrayList<>()));
        when(userService.getUsersForEntity(anyString())).thenReturn(users);

        mockMvc.perform(get("/entities/entityId123/entityusers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void createEntity_ShouldReturnCreatedEntity() throws Exception {
        EntityDto inputDto = new EntityDto();
        inputDto.setName("Test Entity");
        
        SpecialEntity entity = new SpecialEntity();
        SpecialEntity savedEntity = new SpecialEntity();
        EntityDto outputDto = new EntityDto();
        outputDto.setId("123");
        outputDto.setName("Test Entity");

        when(entityMapper.toSpecialEntity(any(EntityDto.class))).thenReturn(entity);
        when(entityService.createEntity(any(SpecialEntity.class))).thenReturn(savedEntity);
        when(entityMapper.toDto(any(SpecialEntity.class))).thenReturn(outputDto);

        mockMvc.perform(post("/entities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.name").value("Test Entity"));
    }

    @Test
    void GIVEN_entity_name_empty_WHEN_createEntity_THEN_validation_error() throws Exception {
        EntityDto inputDto = new EntityDto();

        SpecialEntity entity = new SpecialEntity();
        SpecialEntity savedEntity = new SpecialEntity();
        EntityDto outputDto = new EntityDto();
        outputDto.setId("123");
        outputDto.setName("Test Entity");

        when(entityMapper.toSpecialEntity(any(EntityDto.class))).thenReturn(entity);
        when(entityService.createEntity(any(SpecialEntity.class))).thenReturn(savedEntity);
        when(entityMapper.toDto(any(SpecialEntity.class))).thenReturn(outputDto);

        mockMvc.perform(post("/entities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void GIVEN_entity_id_NOT_empty_WHEN_createEntity_THEN_validation_error() throws Exception {
        EntityDto inputDto = new EntityDto();
        inputDto.setId("123");
        inputDto.setName("Test Entity");

        SpecialEntity entity = new SpecialEntity();
        SpecialEntity savedEntity = new SpecialEntity();
        EntityDto outputDto = new EntityDto();
        outputDto.setId("123");
        outputDto.setName("Test Entity");

        when(entityMapper.toSpecialEntity(any(EntityDto.class))).thenReturn(entity);
        when(entityService.createEntity(any(SpecialEntity.class))).thenReturn(savedEntity);
        when(entityMapper.toDto(any(SpecialEntity.class))).thenReturn(outputDto);

        mockMvc.perform(post("/entities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isBadRequest());
    }
}