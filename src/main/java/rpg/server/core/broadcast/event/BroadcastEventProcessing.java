package rpg.server.core.broadcast.event;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;
import rpg.config.profile.Server;

@Data
@Builder
@Server
public class BroadcastEventProcessing {
  /** Number of times this event has been attempted so far. */
  @Builder.Default private int retryCount = 0;

  /** Timestamp when this retry info was first created. */
  @Builder.Default private final Instant createdAt = Instant.now();

  /** Timestamp of the last attempt to process this event. */
  private Instant updatedAt;

  public void incrementRetryCount() {
    this.retryCount++;
    this.updatedAt = Instant.now();
  }

  public static BroadcastEventProcessing instance() {
    return BroadcastEventProcessing.builder().build();
  }
}
