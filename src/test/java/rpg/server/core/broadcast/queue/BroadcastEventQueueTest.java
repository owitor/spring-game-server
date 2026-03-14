package rpg.server.core.broadcast.queue;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rpg.server.core.broadcast.event.BroadcastEvent;
import rpg.server.core.broadcast.event.BroadcastEventProcessing;
import rpg.infra.profile.ServerTest;

@ServerTest
@ExtendWith(MockitoExtension.class)
@DisplayName("BroadcastEventQueue Tests")
public class BroadcastEventQueueTest {
  @Mock private BroadcastEvent mockBroadcastEvent;

  @BeforeEach
  void setUp() {}

  @Test
  @DisplayName("Should create an instance with default UUID and processing state")
  void constructorInitializesWithDefaults() {
    BroadcastEventQueue eventQueue =
        BroadcastEventQueue.builder().event(mockBroadcastEvent).build();

    assertNotNull(eventQueue);
    assertNotNull(eventQueue.getId());
    assertNotNull(eventQueue.getProcessing());
    assertEquals(mockBroadcastEvent, eventQueue.getEvent());
  }

  @Test
  @DisplayName("Should generate a unique UUID for each new instance")
  void idIsUniqueForEachInstance() {
    BroadcastEventQueue eventQueue1 =
        BroadcastEventQueue.builder().event(mockBroadcastEvent).build();
    BroadcastEventQueue eventQueue2 =
        BroadcastEventQueue.builder().event(mockBroadcastEvent).build();

    assertNotEquals(eventQueue1.getId(), eventQueue2.getId());
  }

  @Test
  @DisplayName("Should use provided UUID if explicitly set")
  void idUsesProvidedValue() {
    UUID customId = UUID.randomUUID();
    BroadcastEventQueue eventQueue =
        BroadcastEventQueue.builder().id(customId).event(mockBroadcastEvent).build();

    assertEquals(customId, eventQueue.getId());
  }

  @Test
  @DisplayName("Should use provided BroadcastEventProcessing if explicitly set")
  void processingUsesProvidedValue() {
    BroadcastEventProcessing customProcessing = mock(BroadcastEventProcessing.class);
    BroadcastEventQueue eventQueue =
        BroadcastEventQueue.builder()
            .processing(customProcessing)
            .event(mockBroadcastEvent)
            .build();

    assertEquals(customProcessing, eventQueue.getProcessing());
  }

  @Test
  @DisplayName("Should create an instance using the static 'from' method")
  void fromCreatesInstanceCorrectly() {
    BroadcastEventQueue eventQueue = BroadcastEventQueue.from(mockBroadcastEvent);

    assertNotNull(eventQueue);
    assertNotNull(eventQueue.getId());
    assertNotNull(eventQueue.getProcessing());
    assertEquals(mockBroadcastEvent, eventQueue.getEvent());
  }

  @Test
  @DisplayName("Should return the same event object that was set")
  void getEventReturnsCorrectEvent() {
    BroadcastEventQueue eventQueue =
        BroadcastEventQueue.builder().event(mockBroadcastEvent).build();
    assertEquals(mockBroadcastEvent, eventQueue.getEvent());
  }
}
