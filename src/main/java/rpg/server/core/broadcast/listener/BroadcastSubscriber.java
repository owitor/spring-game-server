package rpg.server.core.broadcast.listener;

import org.springframework.stereotype.Component;
import rpg.config.profile.Server;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Component
@Server
public @interface BroadcastSubscriber {}
