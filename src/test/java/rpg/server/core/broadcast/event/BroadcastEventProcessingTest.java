package rpg.server.core.broadcast.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mockStatic;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import rpg.infra.profile.ServerTest;

@ServerTest
@ExtendWith(MockitoExtension.class)
@DisplayName("BroadcastEventProcessingTest Tests")
public class BroadcastEventProcessingTest {
  private Instant fixedInstant;

  @BeforeEach
  void setUp() {
    fixedInstant = Instant.parse("2026-03-09T10:00:00Z");
  }

  @Test
  @DisplayName("Should create an instance with default retry count and createdAt timestamp")
  void instanceInitializesWithDefaults() {
    try (MockedStatic<Instant> mockedInstant = mockStatic(Instant.class)) {
      mockedInstant.when(Instant::now).thenReturn(fixedInstant);

      BroadcastEventProcessing processing = BroadcastEventProcessing.instance();

      assertNotNull(processing);
      assertEquals(0, processing.getRetryCount());
      assertEquals(fixedInstant, processing.getCreatedAt());
      assertNull(processing.getUpdatedAt());
    }
  }

  @Test
  @DisplayName("Should create an instance using builder with default values")
  void builderInitializesWithDefaults() {
    try (MockedStatic<Instant> mockedInstant = mockStatic(Instant.class)) {
      mockedInstant.when(Instant::now).thenReturn(fixedInstant);

      BroadcastEventProcessing processing = BroadcastEventProcessing.builder().build();

      assertNotNull(processing);
      assertEquals(0, processing.getRetryCount());
      assertEquals(fixedInstant, processing.getCreatedAt());
      assertNull(processing.getUpdatedAt());
    }
  }

  @Test
  @DisplayName("Should allow setting initial retry count and timestamps via builder")
  void builderUsesProvidedValues() {
    Instant customCreatedAt = Instant.parse("2026-03-08T09:00:00Z");
    Instant customUpdatedAt = Instant.parse("2026-03-08T10:00:00Z");

    BroadcastEventProcessing processing =
        BroadcastEventProcessing.builder()
            .retryCount(5)
            .createdAt(customCreatedAt)
            .updatedAt(customUpdatedAt)
            .build();

    assertNotNull(processing);
    assertEquals(5, processing.getRetryCount());
    assertEquals(customCreatedAt, processing.getCreatedAt());
    assertEquals(customUpdatedAt, processing.getUpdatedAt());
  }

  @Test
  @DisplayName("Should increment retry count and update timestamp")
  void incrementRetryCountUpdatesFields() {
    Instant initialFixedInstant = Instant.parse("2026-03-09T10:00:00Z");
    Instant firstRetryInstant = initialFixedInstant.plusSeconds(60);
    Instant secondRetryInstant = firstRetryInstant.plusSeconds(120);

    try (MockedStatic<Instant> mockedInstant = mockStatic(Instant.class)) {
      mockedInstant.when(Instant::now).thenReturn(initialFixedInstant);
      BroadcastEventProcessing processing = BroadcastEventProcessing.instance();

      assertEquals(0, processing.getRetryCount());
      assertNull(processing.getUpdatedAt());

      mockedInstant.when(Instant::now).thenReturn(firstRetryInstant);
      processing.incrementRetryCount();

      assertEquals(1, processing.getRetryCount());
      assertEquals(firstRetryInstant, processing.getUpdatedAt());
      assertEquals(initialFixedInstant, processing.getCreatedAt());

      mockedInstant.when(Instant::now).thenReturn(secondRetryInstant);
      processing.incrementRetryCount();

      assertEquals(2, processing.getRetryCount());
      assertEquals(secondRetryInstant, processing.getUpdatedAt());
      assertEquals(initialFixedInstant, processing.getCreatedAt());
    }
  }

  @Test
  @DisplayName("Should allow setting fields via setters")
  void settersWorkCorrectly() {
    BroadcastEventProcessing processing = BroadcastEventProcessing.builder().build();
    Instant newUpdatedAt = Instant.parse("2026-03-07T09:00:00Z");

    processing.setRetryCount(3);
    processing.setUpdatedAt(newUpdatedAt);

    assertEquals(3, processing.getRetryCount());
    assertEquals(newUpdatedAt, processing.getUpdatedAt());
  }
}
