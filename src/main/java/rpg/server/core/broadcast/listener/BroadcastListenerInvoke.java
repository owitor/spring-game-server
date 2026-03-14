package rpg.server.core.broadcast.listener;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import rpg.config.profile.Server;
import rpg.server.core.broadcast.event.BroadcastEvent;

@Slf4j
@Component
@AllArgsConstructor
@Server
public class BroadcastListenerInvoke {
  private final BroadcastListenerRegistry manager;

  /**
   * Invokes all listeners matching the given event type.
   *
   * @param event the BroadcastEvent to pass to listeners
   */
  @SneakyThrows
  public void invoke(BroadcastEvent event) {
    var eventType = event.getHeader().getEvent();

    List<BroadcastListenerRef> matchingListeners = manager.findByEventType(eventType);

    for (BroadcastListenerRef listener : matchingListeners) {
      listener.invoke(event);
    }
  }
}
