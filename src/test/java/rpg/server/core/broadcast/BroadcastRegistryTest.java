package rpg.server.core.broadcast;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.WebSocketSession;
import rpg.infra.profile.ServerTest;

@ServerTest
@ExtendWith(MockitoExtension.class)
@DisplayName("BroadcastRegistryTest Tests")
public class BroadcastRegistryTest {

  @InjectMocks private BroadcastRegistry broadcastRegistry;

  @BeforeEach
  void setUp() {}

  @Test
  @DisplayName("Should register a WebSocketSession successfully")
  void registerAddsSessionToRegistry() {
    WebSocketSession mockSession = mock(WebSocketSession.class);
    String sessionId = UUID.randomUUID().toString();
    when(mockSession.getId()).thenReturn(sessionId);

    broadcastRegistry.register(mockSession);

    assertNotNull(broadcastRegistry.get(sessionId));
    assertEquals(mockSession, broadcastRegistry.get(sessionId));
    assertEquals(1, broadcastRegistry.getAll().size());
  }

  @Test
  @DisplayName("Should retrieve a registered WebSocketSession")
  void getReturnsRegisteredSession() {
    WebSocketSession mockSession = mock(WebSocketSession.class);
    String sessionId = UUID.randomUUID().toString();
    when(mockSession.getId()).thenReturn(sessionId);

    broadcastRegistry.register(mockSession);

    WebSocketSession retrievedSession = broadcastRegistry.get(sessionId);
    assertNotNull(retrievedSession);
    assertEquals(mockSession, retrievedSession);
  }

  @Test
  @DisplayName("Should return null for a non-existent session ID")
  void getReturnsNullForNonExistentSession() {
    String nonExistentId = UUID.randomUUID().toString();
    assertNull(broadcastRegistry.get(nonExistentId));
  }

  @Test
  @DisplayName("Should remove and close an open WebSocketSession")
  void removeRemovesAndClosesOpenSession() throws IOException {
    WebSocketSession mockSession = mock(WebSocketSession.class);
    String sessionId = UUID.randomUUID().toString();
    when(mockSession.getId()).thenReturn(sessionId);
    when(mockSession.isOpen()).thenReturn(true);

    broadcastRegistry.register(mockSession);
    assertNotNull(broadcastRegistry.get(sessionId));

    broadcastRegistry.remove(mockSession);

    assertNull(broadcastRegistry.get(sessionId));
    verify(mockSession, times(1)).close();
    assertTrue(broadcastRegistry.getAll().isEmpty());
  }

  @Test
  @DisplayName("Should remove a WebSocketSession but not close if already closed")
  void removeRemovesButNotClosesIfAlreadyClosed() throws IOException {
    WebSocketSession mockSession = mock(WebSocketSession.class);
    String sessionId = UUID.randomUUID().toString();
    when(mockSession.getId()).thenReturn(sessionId);
    when(mockSession.isOpen()).thenReturn(false);

    broadcastRegistry.register(mockSession);
    assertNotNull(broadcastRegistry.get(sessionId));

    broadcastRegistry.remove(mockSession);

    assertNull(broadcastRegistry.get(sessionId));
    verify(mockSession, never()).close();
    assertTrue(broadcastRegistry.getAll().isEmpty());
  }

  @Test
  @DisplayName("Should do nothing if session to remove is not in registry")
  void removeDoesNothingIfSessionNotFound() throws IOException {
    WebSocketSession mockSession = mock(WebSocketSession.class);
    String sessionId = UUID.randomUUID().toString();
    when(mockSession.getId()).thenReturn(sessionId);

    broadcastRegistry.remove(mockSession);

    assertNull(broadcastRegistry.get(sessionId));
    verify(mockSession, never()).close();
    assertTrue(broadcastRegistry.getAll().isEmpty());
  }

  @Test
  @DisplayName("Should return all active sessions")
  void getAllReturnsAllSessions() {
    WebSocketSession mockSession1 = mock(WebSocketSession.class);
    WebSocketSession mockSession2 = mock(WebSocketSession.class);
    String sessionId1 = UUID.randomUUID().toString();
    String sessionId2 = UUID.randomUUID().toString();
    when(mockSession1.getId()).thenReturn(sessionId1);
    when(mockSession2.getId()).thenReturn(sessionId2);

    broadcastRegistry.register(mockSession1);
    broadcastRegistry.register(mockSession2);

    Map<String, WebSocketSession> allSessions = broadcastRegistry.getAll();

    assertNotNull(allSessions);
    assertEquals(2, allSessions.size());
    assertTrue(allSessions.containsKey(sessionId1));
    assertTrue(allSessions.containsKey(sessionId2));
    assertEquals(mockSession1, allSessions.get(sessionId1));
    assertEquals(mockSession2, allSessions.get(sessionId2));
  }

  @Test
  @DisplayName(
      "Should handle IOException during session close by rethrowing it (due to @SneakyThrows)")
  void removeHandlesIOExceptionDuringClose() throws IOException {
    WebSocketSession mockSession = mock(WebSocketSession.class);
    String sessionId = UUID.randomUUID().toString();
    lenient().when(mockSession.getId()).thenReturn(sessionId);
    when(mockSession.isOpen()).thenReturn(true);
    doThrow(new IOException("Simulated close error")).when(mockSession).close();

    broadcastRegistry.register(mockSession);
    assertNotNull(broadcastRegistry.get(sessionId));

    assertThrows(IOException.class, () -> broadcastRegistry.remove(mockSession));

    assertNull(broadcastRegistry.get(sessionId));
    verify(mockSession, times(1)).close();
  }
}
