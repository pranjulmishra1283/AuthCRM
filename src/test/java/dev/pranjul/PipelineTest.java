package dev.pranjul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.web.server.ResponseStatusException;

class PipelineTest {
    @Test void movingAndDeletingDoesNotAffectOtherSessions() {
        var first = new Pipeline();
        var second = new Pipeline();
        var lead = new Deal("Example", 100, Stage.Lead);
        first.add(lead);
        var id = first.snapshot().entrySet().stream()
            .filter(e -> e.getValue().equals(lead)).findFirst().orElseThrow().getKey();
        first.change(id, Stage.Won);
        assertEquals(new Deal("Example", 100, Stage.Won), first.snapshot().get(id));
        assertFalse(second.snapshot().containsKey(id));
        first.change(id, null);
        assertFalse(first.snapshot().containsKey(id));
        assertEquals(404, assertThrows(ResponseStatusException.class,
            () -> first.change(id, Stage.Lead)).getStatusCode().value());
    }
}
