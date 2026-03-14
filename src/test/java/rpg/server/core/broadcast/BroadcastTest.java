package rpg.server.core.broadcast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistration;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import rpg.infra.profile.ServerTest;

@ServerTest
@ExtendWith(MockitoExtension.class)
@DisplayName("Broadcast WebSocket Configuration Tests")
public class BroadcastTest {

  @Mock private BroadcastManager broadcastManager;

  @Mock private WebSocketHandlerRegistry registry;

  @InjectMocks private Broadcast broadcast;

  @Mock private WebSocketHandlerRegistration handlerRegistration;

  @BeforeEach
  void setUp() {}

  @Test
  @DisplayName("Should register BroadcastManager with correct path and allowed origins")
  void registerWebSocketHandlersRegistersHandlerCorrectly() {
    when(registry.addHandler(any(WebSocketHandler.class), anyString()))
        .thenReturn(handlerRegistration);

    broadcast.registerWebSocketHandlers(registry);

    ArgumentCaptor<WebSocketHandler> handlerCaptor =
        ArgumentCaptor.forClass(WebSocketHandler.class);
    ArgumentCaptor<String[]> pathCaptor = ArgumentCaptor.forClass(String[].class);

    verify(registry, times(1)).addHandler(handlerCaptor.capture(), pathCaptor.capture());

    assertEquals(broadcastManager, handlerCaptor.getValue());
    assertEquals(1, pathCaptor.getValue().length);
    assertEquals("/game", pathCaptor.getValue()[0]);

    verify(handlerRegistration, times(1)).setAllowedOrigins("*");
  }
}
