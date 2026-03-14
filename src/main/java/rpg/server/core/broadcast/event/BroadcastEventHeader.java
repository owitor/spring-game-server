package rpg.server.core.broadcast.event;

import lombok.Builder;
import lombok.Data;
import rpg.config.profile.Server;

@Data
@Builder
@Server
public class BroadcastEventHeader {
  private String event;

  private String sessionId;

  private String token;
}
