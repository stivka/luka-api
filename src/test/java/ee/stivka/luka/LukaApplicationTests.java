package ee.stivka.luka;

import ee.stivka.luka.repository.AngelPresetRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:angel;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "ANGEL_ORIGINS=https://angel.example, https://preview.example"
})
@AutoConfigureMockMvc
class LukaApplicationTests {

    @Test
    void angelPresetsReturnOnlyContentInIdOrder(@Autowired JdbcTemplate db,
                                                @Autowired AngelPresetRepository presets) {
        db.update("insert into preset_messages_angel (id, content, created_at, updated_at) values " +
                "(2, 'second', current_timestamp, current_timestamp), (1, 'first', current_timestamp, current_timestamp)");
        assertThat(presets.findAllByOrderByIdAsc())
                .extracting(AngelPresetRepository.ContentOnly::getContent)
                .containsExactly("first", "second");
    }

    @Test
    void angelOriginsAreLimitedToSharedRoutes(@Autowired MockMvc mvc) throws Exception {
        checkOrigin(mvc, "/api/guestbook", "https://angel.example", true);
        checkOrigin(mvc, "/api/stream/angel", "https://preview.example", true);
        checkOrigin(mvc, "/api/stream", "https://angel.example", false);
        checkOrigin(mvc, "/api/stream", "https://haveyouseenluka.com", true);
        checkOrigin(mvc, "/api/guestbook", "https://unknown.example", false);
    }

    private void checkOrigin(MockMvc mvc, String path, String origin, boolean allowed) throws Exception {
        mvc.perform(options(path).header("Origin", origin).header("Access-Control-Request-Method", "GET"))
                .andExpect(allowed ? header().string("Access-Control-Allow-Origin", origin)
                                   : header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
