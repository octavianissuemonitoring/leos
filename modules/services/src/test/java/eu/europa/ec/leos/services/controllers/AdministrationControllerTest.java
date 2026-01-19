package eu.europa.ec.leos.services.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.europa.ec.leos.integration.UsersProvider;
import eu.europa.ec.leos.integration.dto.EntityDTO;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.rest.handlers.ExceptionType;
import eu.europa.ec.leos.security.SecurityContext;
import eu.europa.ec.leos.services.api.exception.ExceptionResponse;
import eu.europa.ec.leos.services.api.exception.ResponseExceptionHandler;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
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

    @Before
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
}
