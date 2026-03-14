package rpg.server.core.broadcast.listener;

import java.lang.reflect.Method;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.SneakyThrows;
import rpg.config.profile.Server;
import rpg.server.core.broadcast.event.BroadcastEvent;

@Data
@AllArgsConstructor
@Builder
@Server
public class BroadcastListenerRef {
  /** The event type condition this listener responds to. */
  private String event;

  /** The method to invoke when the condition matches. */
  private Method method;

  /** The component instance that contains the method. */
  private Object bean;

  /**
   * Invokes the listener method with the given input and output.
   *
   * <p>The input event is converted to the expected parameter type before invocation.
   */
  @SneakyThrows
  public void invoke(BroadcastEvent broadcastEvent) {
    method.invoke(bean, broadcastEvent);
  }

  public static BroadcastListenerRef from(String event, Method method, Object bean) {
    return builder().event(event).method(method).bean(bean).build();
  }
}
