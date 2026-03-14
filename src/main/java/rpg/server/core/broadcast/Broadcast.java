package rpg.server.core.broadcast;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import rpg.config.profile.Server;

@Configuration
@EnableWebSocket
@AllArgsConstructor
@Server
public class Broadcast implements WebSocketConfigurer {

  private final BroadcastManager gameWebSocketHandler;

  @Override
  public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
    registry.addHandler(gameWebSocketHandler, "/game").setAllowedOrigins("*");
  }
}
