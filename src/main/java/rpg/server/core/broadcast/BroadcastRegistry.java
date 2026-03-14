package rpg.server.core.broadcast;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;
import rpg.config.profile.Server;

@Service
@AllArgsConstructor
@Server
public class BroadcastRegistry {

  /**
   * A thread-safe registry for managing active WebSocket session sessions.
   *
   * <p>This class maintains a concurrent map of all connected WebSocket sessions, allowing for
   * efficient registration, retrieval, and removal of session connections. The use of
   * ConcurrentHashMap ensures thread-safe operations without explicit synchronization.
   */
  private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

  /**
   * Registers a new WebSocket session for a session.
   *
   * <p>When a session establishes a WebSocket connection, this method stores the session in the
   * registry using the session's unique identifier as the key. This allows the session to be
   * retrieved later for sending messages to the session.
   *
   * @param session the WebSocket session to be registered
   */
  public void register(WebSocketSession session) {
    String sessionId = session.getId();
    sessions.put(sessionId, session);
  }

  /**
   * Removes and closes a WebSocket session for a session.
   *
   * <p>This method removes the session from the registry and gracefully closes the connection if it
   * is still open. If the session is not found in the registry, no action is taken.
   *
   * @param session the WebSocket session to be removed and closed
   */
  @SneakyThrows
  public void remove(WebSocketSession session) {
    String sessionId = session.getId();
    var clientSession = sessions.remove(sessionId);

    if (clientSession != null && clientSession.isOpen()) {
      clientSession.close();
    }
  }

  /**
   * Retrieves a WebSocket session for a specific session.
   *
   * <p>This method looks up the session in the registry using the provided client ID. If the client
   * is not connected, this method returns null.
   *
   * @param sessionId the unique identifier of the session
   * @return the WebSocket session associated with the session, or null if not found
   */
  public WebSocketSession get(String sessionId) {
    return sessions.get(sessionId);
  }

  /**
   * Retrieves all active WebSocket sessions.
   *
   * <p>This method returns a map containing all currently registered session sessions. The returned
   * map is the internal map used by this registry, so modifications to it will affect the registry.
   * Use with caution in multithreaded environments.
   *
   * @return an unmodifiable view of all active WebSocket sessions, keyed by session ID
   */
  public Map<String, WebSocketSession> getAll() {
    return sessions;
  }
}
