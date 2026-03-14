package rpg.server.core.broadcast.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import rpg.config.profile.Server;

/**
 * Global registry for all stream listeners.
 *
 * <p>This component maintains a thread-safe list of all registered stream listeners and provides
 * methods to register new listeners and find listeners by event type.
 */
@Slf4j
@Component
@AllArgsConstructor
@Server
public class BroadcastListenerRegistry {
  /** Thread-safe list of all registered stream listeners. */
  private final List<BroadcastListenerRef> listeners = new CopyOnWriteArrayList<>();

  /**
   * Registers a new stream listener.
   *
   * @param registry the NetworkStreamListenerRegistry to register
   */
  public void register(BroadcastListenerRef registry) {
    listeners.add(registry);
  }

  /**
   * Finds all listeners matching the given event type.
   *
   * @param eventType the event type to match
   * @return a list of matching NetworkStreamListenerRegistry instances
   */
  public List<BroadcastListenerRef> findByEventType(String eventType) {
    List<BroadcastListenerRef> matching = new ArrayList<>();

    for (BroadcastListenerRef listener : listeners) {
      if (listener.getEvent().equals(eventType)) {
        matching.add(listener);
      }
    }

    return matching;
  }
}
