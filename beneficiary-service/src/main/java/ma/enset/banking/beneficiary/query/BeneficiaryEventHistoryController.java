package ma.enset.banking.beneficiary.query;

import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventsourcing.eventstore.DomainEventStream;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

/**
 * Endpoint de demonstration de l'Event Sourcing : relecture du flux d'evenements
 * d'un agregat depuis l'Event Store (audit / tracabilite / reconstruction).
 */
@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryEventHistoryController {

    private final EventStore eventStore;

    public BeneficiaryEventHistoryController(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    @GetMapping("/{id}/history")
    public EventHistory history(@PathVariable String id) {
        DomainEventStream stream = eventStore.readEvents(id);
        List<EventHistoryItem> events = stream.asStream()
                .map(this::toItem)
                .toList();
        return new EventHistory(id, events.size(), events);
    }

    private EventHistoryItem toItem(DomainEventMessage<?> message) {
        return new EventHistoryItem(
                message.getSequenceNumber(),
                message.getPayloadType().getSimpleName(),
                message.getTimestamp(),
                message.getPayload()
        );
    }

    public record EventHistory(String aggregateId, int eventCount, List<EventHistoryItem> events) {
    }

    public record EventHistoryItem(long sequence, String type, Instant timestamp, Object payload) {
    }
}
