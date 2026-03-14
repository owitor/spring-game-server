package rpg.server.core.broadcast.queue;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rpg.infra.profile.ServerTest;

@ServerTest
@ExtendWith(MockitoExtension.class)
@DisplayName("BroadcastQueue Tests")
public class BroadcastQueueTest {

  @InjectMocks private BroadcastQueue broadcastQueue;

  @Mock private BroadcastEventQueue mockEvent1;

  @Mock private BroadcastEventQueue mockEvent2;

  @Mock private BroadcastEventQueue mockEvent3;

  @BeforeEach
  void setUp() {}

  @Test
  @DisplayName("Should add an event to the queue successfully")
  void addAddsEventSuccessfully() {
    assertTrue(broadcastQueue.add(mockEvent1));
    assertEquals(1, broadcastQueue.size());
    try {
      assertEquals(mockEvent1, broadcastQueue.take());
    } catch (InterruptedException e) {
      fail("Should not have been interrupted");
    }
  }

  @Test
  @DisplayName("Should return false if adding an event is interrupted while blocking")
  void addReturnsFalseOnInterruption() throws InterruptedException {
    for (int i = 0; i < 100; i++) {
      broadcastQueue.add(mock(BroadcastEventQueue.class));
    }

    assertEquals(100, broadcastQueue.size());

    Thread.currentThread().interrupt();
    assertFalse(broadcastQueue.add(mockEvent1));
    assertTrue(Thread.currentThread().isInterrupted());
    assertEquals(100, broadcastQueue.size());
  }

  @Test
  @DisplayName("Should retrieve and remove the next event from the queue")
  void takeRetrievesEventSuccessfully() throws InterruptedException {
    broadcastQueue.add(mockEvent1);
    assertEquals(mockEvent1, broadcastQueue.take());
    assertEquals(0, broadcastQueue.size());
  }

  @Test
  @DisplayName("Should block when taking from an empty queue until an event is available")
  void takeBlocksUntilEventAvailable() throws InterruptedException {
    new Thread(
            () -> {
              try {
                TimeUnit.MILLISECONDS.sleep(100);
                broadcastQueue.add(mockEvent1);
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              }
            })
        .start();

    BroadcastEventQueue retrievedEvent = broadcastQueue.take();
    assertEquals(mockEvent1, retrievedEvent);
    assertEquals(0, broadcastQueue.size());
  }

  @Test
  @DisplayName("Should return the current size of the queue")
  void sizeReturnsCorrectSize() {
    assertEquals(0, broadcastQueue.size());
    broadcastQueue.add(mockEvent1);
    assertEquals(1, broadcastQueue.size());
    broadcastQueue.add(mockEvent2);
    assertEquals(2, broadcastQueue.size());
    try {
      broadcastQueue.take();
    } catch (InterruptedException e) {
      fail("Should not have been interrupted");
    }
    assertEquals(1, broadcastQueue.size());
  }

  @Test
  @DisplayName("Should add an event to the front of the queue")
  void nextAddsEventToFront() throws InterruptedException {
    broadcastQueue.add(mockEvent1);
    broadcastQueue.add(mockEvent2);

    broadcastQueue.next(mockEvent3);

    assertEquals(3, broadcastQueue.size());
    assertEquals(mockEvent3, broadcastQueue.take());
    assertEquals(mockEvent1, broadcastQueue.take());
    assertEquals(mockEvent2, broadcastQueue.take());
  }

  @Test
  @DisplayName("Should restore interrupt flag if next() is interrupted while blocking")
  void nextRestoresInterruptFlagOnInterruption() throws InterruptedException {
    for (int i = 0; i < 100; i++) {
      broadcastQueue.add(mock(BroadcastEventQueue.class));
    }
    assertEquals(100, broadcastQueue.size());

    Thread.currentThread().interrupt();
    broadcastQueue.next(mockEvent2);
    assertTrue(Thread.currentThread().isInterrupted());
    assertEquals(100, broadcastQueue.size());
  }
}
