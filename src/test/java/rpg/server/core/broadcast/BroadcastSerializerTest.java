package rpg.server.core.broadcast;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import rpg.server.core.broadcast.event.BroadcastEvent;
import rpg.infra.profile.ServerTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@ServerTest
@ExtendWith(MockitoExtension.class)
@DisplayName("MessageSerializer Tests")
public class BroadcastSerializerTest {

  private ObjectMapper realObjectMapper;

  @Mock private WebSocketSession session;

  @InjectMocks private BroadcastSerializer messageSerializer;

  private final String SESSION_ID = UUID.randomUUID().toString();

  @BeforeEach
  void setUp() {
    realObjectMapper = new ObjectMapper();
    lenient().when(session.getId()).thenReturn(SESSION_ID);
    messageSerializer = new BroadcastSerializer(realObjectMapper);
  }

  @Test
  @DisplayName("Should return empty Optional for empty JSON payload")
  void handleEmptyJsonPayload_ReturnsEmptyOptional() {
    TextMessage message = new TextMessage("");
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional for blank JSON payload")
  void handleBlankJsonPayload_ReturnsEmptyOptional() {
    TextMessage message = new TextMessage("   ");
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional for invalid JSON format")
  void handleInvalidJsonFormat_ReturnsEmptyOptional() {
    TextMessage message = new TextMessage("{invalid json");
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional for non-object JSON")
  void handleNonObjectJson_ReturnsEmptyOptional() {
    TextMessage message = new TextMessage("[]");
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional if 'header' is missing")
  void handleMissingHeader_ReturnsEmptyOptional() {
    String json = "{\"content\":{\"data\":\"some data\"}}";
    TextMessage message = new TextMessage(json);
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional if 'event' is missing in header")
  void handleMissingEventInHeader_ReturnsEmptyOptional() {
    String json = "{\"header\":{\"token\":\"abc\"},\"content\":{}}";
    TextMessage message = new TextMessage(json);
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional if 'event' is empty in header")
  void handleEmptyEventInHeader_ReturnsEmptyOptional() {
    String json = "{\"header\":{\"event\":\"\",\"token\":\"abc\"},\"content\":{}}";
    TextMessage message = new TextMessage(json);
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional if 'token' is missing in header")
  void handleMissingTokenInHeader_ReturnsEmptyOptional() {
    String json = "{\"header\":{\"event\":\"chat\"},\"content\":{}}";
    TextMessage message = new TextMessage(json);
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should return empty Optional if 'token' is empty in header")
  void handleEmptyTokenInHeader_ReturnsEmptyOptional() {
    String json = "{\"header\":{\"event\":\"chat\",\"token\":\"\"},\"content\":{}}";
    TextMessage message = new TextMessage(json);
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("Should successfully parse a valid JSON with content")
  void handleValidJsonWithContent_ReturnsBroadcastEvent() {
    String eventName = "player_move";
    String token = "player123";
    String contentData = "{\"x\":10,\"y\":20}";
    String json =
        String.format(
            "{\"header\":{\"event\":\"%s\",\"token\":\"%s\"},\"content\":%s}",
            eventName, token, contentData);
    TextMessage message = new TextMessage(json);

    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);

    assertTrue(result.isPresent());
    BroadcastEvent broadcastEvent = result.get();
    assertNotNull(broadcastEvent.getHeader());
    assertEquals(eventName, broadcastEvent.getHeader().getEvent());
    assertEquals(token, broadcastEvent.getHeader().getToken());
    assertEquals(SESSION_ID, broadcastEvent.getHeader().getSessionId());
    assertNotNull(broadcastEvent.getContent());
    assertInstanceOf(JsonNode.class, broadcastEvent.getContent());
    assertEquals(realObjectMapper.readTree(contentData), (JsonNode) broadcastEvent.getContent());
  }

  @Test
  @DisplayName("Should successfully parse a valid JSON without content (empty object)")
  void handleValidJsonWithoutContent_ReturnsBroadcastEventWithEmptyContent() {
    String eventName = "player_login";
    String token = "player456";
    String json =
        String.format("{\"header\":{\"event\":\"%s\",\"token\":\"%s\"}}", eventName, token);
    TextMessage message = new TextMessage(json);

    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);

    assertTrue(result.isPresent());
    BroadcastEvent broadcastEvent = result.get();
    assertNotNull(broadcastEvent.getHeader());
    assertEquals(eventName, broadcastEvent.getHeader().getEvent());
    assertEquals(token, broadcastEvent.getHeader().getToken());
    assertEquals(SESSION_ID, broadcastEvent.getHeader().getSessionId());
    assertNotNull(broadcastEvent.getContent());
    assertInstanceOf(ObjectNode.class, broadcastEvent.getContent());
    ObjectNode contentNode = (ObjectNode) broadcastEvent.getContent();
    assertTrue(contentNode.isObject());
    assertEquals(0, contentNode.size());
  }

  @Test
  @DisplayName("Should successfully parse a valid JSON with null content")
  void handleValidJsonWithNullContent_ReturnsBroadcastEventWithEmptyContent() {
    String eventName = "player_logout";
    String token = "player789";
    String json =
        String.format(
            "{\"header\":{\"event\":\"%s\",\"token\":\"%s\"},\"content\":null}", eventName, token);
    TextMessage message = new TextMessage(json);

    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);

    assertTrue(result.isPresent());
    BroadcastEvent broadcastEvent = result.get();
    assertNotNull(broadcastEvent.getHeader());
    assertEquals(eventName, broadcastEvent.getHeader().getEvent());
    assertEquals(token, broadcastEvent.getHeader().getToken());
    assertEquals(SESSION_ID, broadcastEvent.getHeader().getSessionId());
    assertNotNull(broadcastEvent.getContent());
    assertInstanceOf(ObjectNode.class, broadcastEvent.getContent());
    ObjectNode contentNode = (ObjectNode) broadcastEvent.getContent();
    assertTrue(contentNode.isObject());
    assertTrue(contentNode.isEmpty());
  }

  @Test
  @DisplayName("Should handle JSON parsing exception gracefully")
  void handleJsonParsingException_ReturnsEmptyOptional() {
    ObjectMapper mockObjectMapper = org.mockito.Mockito.mock(ObjectMapper.class);
    messageSerializer = new BroadcastSerializer(mockObjectMapper);

    when(mockObjectMapper.readTree(anyString()))
        .thenThrow(new RuntimeException("Simulated JSON parsing error"));

    TextMessage message = new TextMessage("{\"header\":{\"event\":\"test\",\"token\":\"123\"}}");
    Optional<BroadcastEvent> result = messageSerializer.handle(message, session);
    assertFalse(result.isPresent());
  }
}
