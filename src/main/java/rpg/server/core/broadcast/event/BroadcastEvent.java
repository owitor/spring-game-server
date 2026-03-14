package rpg.server.core.broadcast.event;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;
import rpg.config.profile.Server;

/** Represents a broadcast event with a generic content type. */
@Data
@Builder
@ToString
@Server
public class BroadcastEvent {
  private BroadcastEventHeader header;

  private Object content;
}
