package eu.europa.ec.digit.userdata.services;

import eu.europa.ec.digit.userdata.entities.SpecialEntity;
import eu.europa.ec.digit.userdata.repositories.SpecialEntityRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@ActiveProfiles("test")
public class EntityServiceTest {
    @Autowired
    private EntityService entityService;

    @Autowired
    private SpecialEntityRepository specialEntityRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    @Rollback
    public void GIVEN_id_NOT_set_AND_name_unique_WHEN_createEntity_THEN_entityCreated() {
        SpecialEntity entity = new SpecialEntity();
        entity.setName("test");
        SpecialEntity created = entityService.createEntity(entity);
        assertNotNull(created.getId());
        assertEquals("test", created.getName());

        Long currSeqVal = jdbcTemplate.queryForObject("select LEOS_SPECIAL_ENTITY_SEQ.CURRVAL FROM DUAL", Long.class);
        assertEquals(String.valueOf(currSeqVal), created.getId());

        Optional<SpecialEntity> fromRepo = specialEntityRepository.findById(created.getId());
        assertTrue(fromRepo.isPresent());
        assertEquals("test", fromRepo.get().getName());
    }

    @Test
    @Transactional
    @Rollback
    public void GIVEN_id_NOT_set_AND_name_NOT_unique_WHEN_createEntity_THEN_entityCreated() {
        List<SpecialEntity> page = specialEntityRepository.findAll();
        SpecialEntity any = page.iterator().next();

        SpecialEntity entity = new SpecialEntity();
        entity.setName(any.getName());
        assertThrows("page.workspace.administration.entity-info.entity-name-conflict",
                IllegalArgumentException.class,
                () -> entityService.createEntity(entity));
    }

    @Test
    @Transactional
    @Rollback
    public void GIVEN_id_set_AND_name_unique_WHEN_createEntity_THEN_entityCreated() {
        SpecialEntity entity = new SpecialEntity();
        entity.setId("123");
        entity.setName("test");
        assertThrows("page.workspace.administration.entity-info.invalid-request",
                IllegalArgumentException.class,
                () -> entityService.createEntity(entity));
    }

}
