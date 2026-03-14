package rpg.server.modules.game;

import lombok.extern.slf4j.Slf4j;
import rpg.server.core.broadcast.event.BroadcastEvent;
import rpg.server.core.broadcast.listener.BroadcastListener;
import rpg.server.core.broadcast.listener.BroadcastSubscriber;

@SuppressWarnings("unused")
@Slf4j
@BroadcastSubscriber
public class Example {

  @BroadcastListener(value = "TESTE")
  public void example(BroadcastEvent event) {
    log.info("Example: {}", event.getHeader().getEvent());
  }
}
