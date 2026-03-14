package rpg.server.core.broadcast.queue;

import static java.util.UUID.randomUUID;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;
import rpg.config.profile.Server;
import rpg.server.core.broadcast.event.BroadcastEvent;
import rpg.server.core.broadcast.event.BroadcastEventProcessing;

@Data
@Builder
@Server
public class BroadcastEventQueue {

  @Builder.Default private final UUID id = randomUUID();

  @Builder.Default private BroadcastEventProcessing processing = BroadcastEventProcessing.instance();

  private BroadcastEvent event;

  public static BroadcastEventQueue from(BroadcastEvent event) {
    return builder().event(event).build();
  }
}
