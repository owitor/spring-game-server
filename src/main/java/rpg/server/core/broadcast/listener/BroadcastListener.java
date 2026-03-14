package rpg.server.core.broadcast.listener;

import rpg.config.profile.Server;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Server
public @interface BroadcastListener {

  /**
   * The event type name to identify this event.
   *
   * @return the event type identifier
   */
  String value();
}
