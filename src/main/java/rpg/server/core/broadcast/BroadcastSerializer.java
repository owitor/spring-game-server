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
import rpg.server.core.broadcast.event.BroadcastEventHeader;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.MissingNode;

@Component
@Slf4j
@AllArgsConstructor
@Server
public class BroadcastSerializer {

  private final ObjectMapper objectMapper;

  private Optional<BroadcastEvent> from(TextMessage message, WebSocketSession session) {
    try {
      var json = message.getPayload();

      if (json.trim().isEmpty()) {
        return Optional.empty();
      }

      JsonNode jsonNode = objectMapper.readTree(json);

      if (!jsonNode.isObject()) {
        return Optional.empty();
      }

      JsonNode headerNode = jsonNode.path("header");
      if (headerNode instanceof MissingNode) {
        return Optional.empty();
      }

      JsonNode eventNode = headerNode.path("event");
      if (eventNode instanceof MissingNode) {
        return Optional.empty();
      }

      String event = eventNode.asString();
      if (event == null || event.trim().isEmpty()) {
        return Optional.empty();
      }

      JsonNode tokenNode = headerNode.path("token");
      if (tokenNode instanceof MissingNode) {
        return Optional.empty();
      }

      String token = tokenNode.asString();
      if (token == null || token.trim().isEmpty()) {
        return Optional.empty();
      }

      JsonNode contentNode = jsonNode.path("content");

      if (contentNode instanceof MissingNode || contentNode.isNull()) {
        contentNode = objectMapper.createObjectNode();
      }

      BroadcastEventHeader header =
          BroadcastEventHeader.builder()
              .event(event)
              .token(token)
              .sessionId(session.getId())
              .build();

      BroadcastEvent broadcastEvent =
          BroadcastEvent.builder().header(header).content(contentNode).build();

      return Optional.of(broadcastEvent);
    } catch (Exception e) {
      return Optional.empty();
    }
  }

  @SneakyThrows
  public Optional<BroadcastEvent> handle(TextMessage message, WebSocketSession session) {
    return from(message, session);
  }
}
