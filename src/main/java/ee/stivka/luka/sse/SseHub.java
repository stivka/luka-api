package ee.stivka.luka.sse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SseHub {
    public enum Site { ORIGINAL, ANGEL }
    private final Map<SseEmitter, Site> emitters = new ConcurrentHashMap<>();

    public SseEmitter connect() {
        return connect(Site.ORIGINAL);
    }

    public SseEmitter connect(Site site) {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.put(emitter, site);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));
        return emitter;
    }

    public void sendInitial(SseEmitter emitter, String eventName, Object payload) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(payload));
        } catch (IOException | IllegalStateException e) {
            emitters.remove(emitter);
        }
    }

    public void broadcast(String eventName, Object payload) {
        emitters.forEach((emitter, site) -> {
            // Only guestbook and visitor events are shared. Manual and scheduled
            // transmissions continue to belong exclusively to the original site.
            if (site == Site.ORIGINAL || "guestbookEntry".equals(eventName) || "visitorCount".equals(eventName)) {
                sendInitial(emitter, eventName, payload);
            }
        });
    }
}
