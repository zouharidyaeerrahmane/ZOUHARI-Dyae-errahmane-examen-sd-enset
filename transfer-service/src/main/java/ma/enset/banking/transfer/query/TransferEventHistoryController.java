package ma.enset.banking.transfer.query;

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
 * Relecture du flux d'evenements d'un virement (audit / tracabilite).
 */
@RestController
@RequestMapping("/api/transfers")
public class TransferEventHistoryController {

    private final EventStore eventStore;

    public TransferEventHistoryController(EventStore eventStore) {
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
