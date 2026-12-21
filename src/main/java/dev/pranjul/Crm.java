package dev.pranjul;

import java.io.Serializable;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@SpringBootApplication
public class Crm {
    public static void main(String[] args) {
        SpringApplication.run(Crm.class, args);
    }
}

enum Stage { Lead, Proposal, Won }

record Deal(@NotBlank @Size(max=50) String company,
            @Min(1) @Max(99999999) long amount,
            @NotNull Stage stage) implements Serializable {}

@Component
@SessionScope
class Pipeline implements Serializable {
    private final Map<UUID, Deal> deals = new LinkedHashMap<>();

    Pipeline() {
        add(new Deal("Northstar Labs", 85000, Stage.Lead));
        add(new Deal("Paper Kite", 48000, Stage.Lead));
        add(new Deal("Orbit Studio", 120000, Stage.Proposal));
        add(new Deal("Fern Works", 64000, Stage.Won));
    }

    synchronized Map<UUID, Deal> snapshot() { return new LinkedHashMap<>(deals); }
    synchronized void add(Deal deal) { deals.put(UUID.randomUUID(), deal); }
    synchronized void change(UUID id, Stage stage) {
        Deal previous = deals.get(id);
        if (previous == null) throw new ResponseStatusException(NOT_FOUND);
        if (stage == null) deals.remove(id);
        else deals.put(id, new Deal(previous.company(), previous.amount(), stage));
    }
}

@RestController
@RequestMapping("/api/deals")
class Deals {
    private final Pipeline pipeline;
    Deals(Pipeline pipeline) { this.pipeline = pipeline; }

    @GetMapping
    Map<UUID, Deal> list() { return pipeline.snapshot(); }

    @PostMapping
    @ResponseStatus(CREATED)
    void create(@Valid @RequestBody Deal deal) { pipeline.add(deal); }

    @PatchMapping("/{id}")
    void move(@PathVariable UUID id, @RequestParam Stage stage) {
        pipeline.change(id, stage);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    void delete(@PathVariable UUID id) { pipeline.change(id, null); }
}
