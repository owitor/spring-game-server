package rpg.server.core.broadcast;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import rpg.config.profile.Server;

@Component
@AllArgsConstructor
@Slf4j
@Server
public class BroadcastManager extends TextWebSocketHandler {

  private final BroadcastRegistry registry;

  private final BroadcastProcessor processor;

  @Override
  @SneakyThrows
  public void afterConnectionEstablished(@NonNull WebSocketSession socketSession) {
    registry.register(socketSession);
    log.info("Client Connected: {}", socketSession.getId());
  }

  @Override
  protected void handleTextMessage(
      @NonNull WebSocketSession session, @NonNull TextMessage message) {
    try {
      processor.process(message, session);
    } catch (Exception exception) {
      log.info("Internal Error: {}", exception.getMessage());
    }
  }

  @Override
  @SneakyThrows
  public void afterConnectionClosed(
      @NonNull WebSocketSession socketSession, @NonNull CloseStatus status) {
    registry.remove(socketSession);
    log.info("Client Disconnected: {}", socketSession.getId());
  }
}
