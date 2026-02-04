package eu.europa.ec.leos.services.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.integration.dto.EntityDTO;
import eu.europa.ec.leos.integration.dto.UserDTO;
import eu.europa.ec.leos.integration.rest.RestPageImpl;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.rest.handlers.ExceptionResponse;
import eu.europa.ec.leos.rest.handlers.ExceptionType;
import eu.europa.ec.leos.security.SecurityContext;
import eu.europa.ec.leos.services.api.exception.ResponseExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.mockito.Mockito.*;

@ContextConfiguration(locations = {
        "classpath:test-servicesContext.xml"
})
@WebAppConfiguration
public class AdministrationControllerTest {
    private MockMvc mockMvc;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private UsersProvider usersClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AdministrationController(securityContext, usersClient))
                .setControllerAdvice(new ResponseExceptionHandler())
                .build();
    }

    @Test
    public void GIVEN_user_is_ADMIN_WHEN_createEntity_THEN_entity_created_with_no_prefix() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("ADMIN"));
        when(securityContext.getUser()).thenReturn(user);
        ArgumentCaptor<Entity> captor = ArgumentCaptor.forClass(Entity.class);
        EntityDTO response = new EntityDTO("2", "test", "Entity");
        when(usersClient.createEntity(captor.capture())).thenReturn(response);

        mockMvc.perform(post("/secured/administration/entities")
                            .content("{\"name\":\"test\"}")
                            .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(response)));
        assertEquals("test", captor.getValue().getName());
        assertEquals("Entity", captor.getValue().getOrganizationName());
    }

    @Test
    public void GIVEN_user_is_SUPPORT_WHEN_createEntity_THEN_entity_created_with_no_prefix() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("SUPPORT"));
        when(securityContext.getUser()).thenReturn(user);
        ArgumentCaptor<Entity> captor = ArgumentCaptor.forClass(Entity.class);
        EntityDTO response = new EntityDTO("2", "test", "Entity");
        when(usersClient.createEntity(captor.capture())).thenReturn(response);

        mockMvc.perform(post("/secured/administration/entities")
                        .content("{\"name\":\"test\"}")
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(response)));
        assertEquals("test", captor.getValue().getName());
        assertEquals("Entity", captor.getValue().getOrganizationName());
    }

    @Test
    public void GIVEN_user_is_USER_MANAGER_WHEN_createEntity_THEN_entity_created_with_no_prefix() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("USER_MANAGER"));
        when(securityContext.getUser()).thenReturn(user);
        ArgumentCaptor<Entity> captor = ArgumentCaptor.forClass(Entity.class);
        EntityDTO response = new EntityDTO("2", "test", "Entity");
        when(usersClient.createEntity(captor.capture())).thenReturn(response);

        mockMvc.perform(post("/secured/administration/entities")
                        .content("{\"name\":\"test\"}")
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(response)));
        assertEquals("Entity.test", captor.getValue().getName());
        assertEquals("Entity", captor.getValue().getOrganizationName());
    }

    @Test
    public void GIVEN_user_is_TEMPLATE_MANAGER_WHEN_createEntity_THEN_error() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("TEMPLATE_MANAGER"));
        when(securityContext.getUser()).thenReturn(user);
        ExceptionResponse exceptionResponse = new ExceptionResponse("G001", "Operation not allowed", ExceptionType.ERROR);
        mockMvc.perform(post("/secured/administration/entities")
                        .content("{\"name\":\"test\"}")
                        .contentType("application/json"))
                .andExpect(status().isForbidden())
                .andExpect(content().string(objectMapper.writeValueAsString(exceptionResponse)));
    }

    @Test
    public void GIVEN_user_has_no_role_WHEN_createEntity_THEN_error() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                new ArrayList<>());
        when(securityContext.getUser()).thenReturn(user);
        ExceptionResponse exceptionResponse = new ExceptionResponse("G001", "Operation not allowed", ExceptionType.ERROR);
        mockMvc.perform(post("/secured/administration/entities")
                        .content("{\"name\":\"test\"}")
                        .contentType("application/json"))
                .andExpect(status().isForbidden())
                .andExpect(content().string(objectMapper.writeValueAsString(exceptionResponse)));
    }

    @Test
    public void GIVEN_user_is_support_AND_search_term_empty_AND_page_size_10_WHEN_getUsers_THEN_userClient_invoked() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("SUPPORT"));
        when(securityContext.getUser()).thenReturn(user);
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

        UserDTO returnedUser = new UserDTO("login", null, null, null, null, null, null, null, null, null);

        Page<UserDTO> response = new RestPageImpl<>(Collections.singletonList(returnedUser), PageRequest.of(0, 10), 1);

        when(usersClient.searchSpecialUsers(eq(""), captor.capture())).thenReturn(response);

        mockMvc.perform(get("/secured/administration/users")
                        .param("query", "")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "login,desc"))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(response)));
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(10, captor.getValue().getPageSize());
        assertEquals(Sort.Direction.DESC, captor.getValue().getSort().getOrderFor("login").getDirection());
    }

    @Test
    public void GIVEN_user_is_support_WHEN_addUser_THEN_userClient_invoked() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("SUPPORT"));
        when(securityContext.getUser()).thenReturn(user);

        List<EntityDTO> entitiesForDto = Arrays.asList(
                new EntityDTO("1", "Entity", "Entity"));

        UserDTO dto = new UserDTO("login",null, null, null, null, null, null, null, entitiesForDto, null);

        when(usersClient.addSpecialUser(dto)).thenReturn(dto);

        mockMvc.perform(post("/secured/administration/users")
                        .content(objectMapper.writeValueAsString(dto))
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(dto)));

        verify(usersClient, times(0)).getEntitiesForUser(any());
    }

    @Test
    public void GIVEN_user_is_user_manager_AND_entity_in_user_entities_WHEN_addUser_THEN_userClient_invoked() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("USER_MANAGER"));
        when(securityContext.getUser()).thenReturn(user);

        List<EntityDTO> entitiesForLoggedInUser = Arrays.asList(
                new EntityDTO("1", "Entity", "Entity"),
                new EntityDTO("2", "Entity", "Entity"));
        when(usersClient.getEntitiesForUser(eq("user"))).thenReturn(entitiesForLoggedInUser);

        List<EntityDTO> entitiesForDto = Arrays.asList(
                new EntityDTO("1", "Entity", "Entity"));

        UserDTO dto = new UserDTO("login",null, null, null, null, null, null, null, entitiesForDto, null);

        when(usersClient.addSpecialUser(dto)).thenReturn(dto);

        mockMvc.perform(post("/secured/administration/users")
                        .content(objectMapper.writeValueAsString(dto))
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(dto)));
    }

    @Test
    public void GIVEN_user_is_user_manager_AND_entity_not_in_user_entities_WHEN_addUser_THEN_forbidden() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("USER_MANAGER"));
        when(securityContext.getUser()).thenReturn(user);

        List<EntityDTO> entitiesForLoggedInUser = Arrays.asList(
                new EntityDTO("2", "Entity", "Entity"));
        when(usersClient.getEntitiesForUser(eq("user"))).thenReturn(entitiesForLoggedInUser);

        List<EntityDTO> entitiesForDto = Arrays.asList(
                new EntityDTO("1", "Entity", "Entity"));

        UserDTO dto = new UserDTO("login",null, null, null, null, null, null, null, entitiesForDto, null);

        mockMvc.perform(post("/secured/administration/users")
                        .content(objectMapper.writeValueAsString(dto))
                        .contentType("application/json"))
                .andExpect(status().isForbidden());

        verify(usersClient, times(0)).addSpecialUser(any());
    }

    @Test
    public void GIVEN_dto_contains_roles_AND_user_is_support_WHEN_addUser_THEN_userClient_invoked() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("SUPPORT"));
        when(securityContext.getUser()).thenReturn(user);

        List<String> roles = Arrays.asList("ADMIN", "USER_MANAGER", "SUPPORT", "TEMPLATE_MANAGER");

        UserDTO dto = new UserDTO("login",null, null, null, null, null, roles, null, null, null);

        when(usersClient.addSpecialUser(dto)).thenReturn(dto);

        mockMvc.perform(post("/secured/administration/users")
                        .content(objectMapper.writeValueAsString(dto))
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(dto)));

        verify(usersClient, times(0)).getEntitiesForUser(any());
    }

    @Test
    public void GIVEN_dto_contains_roles_AND_user_is_user_manager_WHEN_addUser_THEN_forbidden() throws Exception {
        User user = new User(1L, "user", "User",
                Collections.singletonList(new Entity("1", "Entity", "Entity")), // user's default entity
                "a@b.com",
                Collections.singletonList("USER_MANAGER"));
        when(securityContext.getUser()).thenReturn(user);

        List<String> roles = Arrays.asList("ADMIN", "USER_MANAGER", "SUPPORT", "TEMPLATE_MANAGER");

        UserDTO dto = new UserDTO("login",null, null, null, null, null, roles, null, null, null);

        mockMvc.perform(post("/secured/administration/users")
                        .content(objectMapper.writeValueAsString(dto))
                        .contentType("application/json"))
                .andExpect(status().isForbidden());

        verify(usersClient, times(0)).addSpecialUser(any());
    }
}
