package rpg.server.core.broadcast.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import rpg.infra.profile.ServerTest;

@ServerTest
@ExtendWith(MockitoExtension.class)
@DisplayName("BroadcastEvent and BroadcastEventHeader Tests")
public class BroadcastEventTest {

  private static final String TEST_EVENT_NAME = "PLAYER_MOVED";
  private static final String TEST_SESSION_ID = "session123";
  private static final String TEST_TOKEN = "tokenABC";
  private static final Object TEST_CONTENT = "{\"x\":10, \"y\":20}";

  @BeforeEach
  void setUp() {}

  @Test
  @DisplayName("BroadcastEventHeader should be created with all fields set")
  void broadcastEventHeaderBuilderAllFieldsSet() {
    BroadcastEventHeader header =
        BroadcastEventHeader.builder()
            .event(TEST_EVENT_NAME)
            .sessionId(TEST_SESSION_ID)
            .token(TEST_TOKEN)
            .build();

    assertNotNull(header);
    assertEquals(TEST_EVENT_NAME, header.getEvent());
    assertEquals(TEST_SESSION_ID, header.getSessionId());
    assertEquals(TEST_TOKEN, header.getToken());
  }

  @Test
  @DisplayName("BroadcastEventHeader should be created with null fields if not set")
  void broadcastEventHeaderBuilderNullFields() {
    BroadcastEventHeader header = BroadcastEventHeader.builder().build();

    assertNotNull(header);
    assertNull(header.getEvent());
    assertNull(header.getSessionId());
    assertNull(header.getToken());
  }

  @Test
  @DisplayName("BroadcastEventHeader should allow setting fields via setters")
  void broadcastEventHeaderSettersWorkCorrectly() {
    BroadcastEventHeader header = BroadcastEventHeader.builder().build();

    header.setEvent(TEST_EVENT_NAME);
    header.setSessionId(TEST_SESSION_ID);
    header.setToken(TEST_TOKEN);

    assertEquals(TEST_EVENT_NAME, header.getEvent());
    assertEquals(TEST_SESSION_ID, header.getSessionId());
    assertEquals(TEST_TOKEN, header.getToken());
  }

  @Test
  @DisplayName("BroadcastEvent should be created with header and content set")
  void broadcastEventBuilderAllFieldsSet() {
    BroadcastEventHeader header =
        BroadcastEventHeader.builder().event(TEST_EVENT_NAME).sessionId(TEST_SESSION_ID).build();

    BroadcastEvent event = BroadcastEvent.builder().header(header).content(TEST_CONTENT).build();

    assertNotNull(event);
    assertEquals(header, event.getHeader());
    assertEquals(TEST_CONTENT, event.getContent());
  }

  @Test
  @DisplayName("BroadcastEvent should be created with null fields if not set")
  void broadcastEventBuilderNullFields() {
    BroadcastEvent event = BroadcastEvent.builder().build();

    assertNotNull(event);
    assertNull(event.getHeader());
    assertNull(event.getContent());
  }

  @Test
  @DisplayName("BroadcastEvent should allow setting fields via setters")
  void broadcastEventSettersWorkCorrectly() {
    BroadcastEventHeader header = BroadcastEventHeader.builder().build();
    BroadcastEvent event = BroadcastEvent.builder().build();

    event.setHeader(header);
    event.setContent(TEST_CONTENT);

    assertEquals(header, event.getHeader());
    assertEquals(TEST_CONTENT, event.getContent());
  }

  @Test
  @DisplayName("BroadcastEvent should correctly encapsulate a full header and content")
  void broadcastEventFullEncapsulation() {
    BroadcastEventHeader header =
        BroadcastEventHeader.builder()
            .event(TEST_EVENT_NAME)
            .sessionId(TEST_SESSION_ID)
            .token(TEST_TOKEN)
            .build();

    BroadcastEvent event = BroadcastEvent.builder().header(header).content(TEST_CONTENT).build();

    assertNotNull(event.getHeader());
    assertEquals(TEST_EVENT_NAME, event.getHeader().getEvent());
    assertEquals(TEST_SESSION_ID, event.getHeader().getSessionId());
    assertEquals(TEST_TOKEN, event.getHeader().getToken());
    assertEquals(TEST_CONTENT, event.getContent());
  }
}
