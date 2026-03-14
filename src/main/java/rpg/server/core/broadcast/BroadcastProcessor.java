package rpg.server.core.broadcast;

import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import rpg.config.profile.Server;
import rpg.server.core.broadcast.event.BroadcastEvent;
import rpg.server.core.broadcast.queue.BroadcastEventQueue;
import rpg.server.core.broadcast.queue.BroadcastQueue;

@Slf4j
@Component
@AllArgsConstructor
@Server
public class BroadcastProcessor {

  private final BroadcastSerializer serializer;

  private final BroadcastQueue queue;

  @SneakyThrows
  public void process(TextMessage message, WebSocketSession session) {
    Optional<BroadcastEvent> opEvent = serializer.handle(message, session);

    // if a message is invalid or empty, it returns without processing the event
    if (opEvent.isEmpty()) {
      return;
    }

    BroadcastEventQueue eventQueue = BroadcastEventQueue.from(opEvent.get());

    // Insert event into the queue
    queue.add(eventQueue);

    session.sendMessage(
        new TextMessage("{\"header\":{\"event\":\"TESTE\",\"token\":\"\"},\"content\":{}}"));
  }
}
