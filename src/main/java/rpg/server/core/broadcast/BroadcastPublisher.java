package rpg.server.core.broadcast;

import java.io.IOException;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import rpg.config.profile.Server;
import rpg.server.core.broadcast.event.BroadcastEvent;

@Service
@AllArgsConstructor
@Slf4j
@Server
public class BroadcastPublisher {

  private final BroadcastRegistry sessionRegistry;

  /**
   * Sends a network event to a specific session identified by sessionId.
   *
   * @param sessionId the unique identifier of the session
   * @param event the network event to be sent
   */
  @SneakyThrows
  public void send(String sessionId, BroadcastEvent event) {
    WebSocketSession socket = sessionRegistry.get(sessionId);
    sendMessage(socket, event);
  }

  /**
   * Sends a network event to a specific WebSocket session.
   *
   * @param socket the WebSocket session of the session
   * @param event the network event to be sent
   */
  @SneakyThrows
  public void send(WebSocketSession socket, BroadcastEvent event) {
    sendMessage(socket, event);
  }

  /**
   * Broadcasts a network message to all connected sessions.
   *
   * <p>This method iterates through all active WebSocket sessions and sends the message to each
   * session that has an open connection. If a session is closed or null, it is skipped.
   *
   * @param event the network event to be sent all sessions
   */
  public void sendAll(BroadcastEvent event) {
    for (WebSocketSession socket : sessionRegistry.getAll().values()) {
      if (socket != null && socket.isOpen()) {
        sendMessage(socket, event);
      }
    }
  }

  /**
   * Sends a text message through a WebSocket session.
   *
   * <p>This is a private helper method that handles the actual transmission of messages. If an I/O
   * error occurs, the session is automatically removed from the connection manager.
   *
   * @param socket the WebSocket session to send the message through
   * @param event the network event to be sent
   */
  public void sendMessage(WebSocketSession socket, BroadcastEvent event) {
    try {
      socket.sendMessage(new TextMessage(event.toString()));
    } catch (IOException e) {
      log.error("Error sending message: {}", e.getMessage(), e);
      // TODO: check if connection needs to be removed
      sessionRegistry.remove(socket);
    }
  }
}
