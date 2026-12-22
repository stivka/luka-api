package ee.stivka.luka;

import ee.stivka.luka.controller.SseController;
import ee.stivka.luka.repository.AngelPresetRepository;
import ee.stivka.luka.service.VisitorCountService;
import ee.stivka.luka.sse.SseHub;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

class AngelStreamTest {
    @Test
    void onlyGuestbookAndVisitorEventsAreShared() throws Exception {
        var hub = new SseHub();
        var visitors = mock(VisitorCountService.class);
        when(visitors.incrementVisitorCount()).thenReturn(1L, 2L);
        var messages = mock(AngelPresetRepository.class);
        when(messages.findAllByOrderByIdAsc()).thenReturn(List.of(() -> "angel only"));
        var mvc = MockMvcBuilders.standaloneSetup(new SseController(hub, visitors, messages)).build();
        var original = mvc.perform(get("/api/stream")).andReturn().getResponse();
        verifyNoInteractions(messages);
        var angel = mvc.perform(get("/api/stream/angel")).andReturn().getResponse();
        hub.broadcast("notification", Map.of("message","original only"));
        hub.broadcast("guestbookEntry", Map.of("message","shared entry"));
        assertTrue(original.getContentAsString().contains("original only"));
        assertFalse(original.getContentAsString().contains("angel only"));
        assertTrue(angel.getContentAsString().contains("angel only"));
        assertFalse(angel.getContentAsString().contains("original only"));
        for (var response : List.of(original, angel)) {
            assertTrue(response.getContentAsString().contains("shared entry"));
            assertTrue(response.getContentAsString().contains("visitorCount"));
        }
    }
}
