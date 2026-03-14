package rpg.server.core.broadcast.listener;

import java.lang.reflect.Method;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import rpg.config.profile.Server;

@Slf4j
@Component
@AllArgsConstructor
@Server
public class BroadcastListenerProcessor implements BeanPostProcessor {
  private final BroadcastListenerRegistry listenerStore;

  @Override
  public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) {
    Class<?> beanClass = ClassUtils.getUserClass(bean);

    if (!beanClass.isAnnotationPresent(BroadcastSubscriber.class)) {
      return bean;
    }

    // Scan all methods in the bean
    for (Method method : beanClass.getDeclaredMethods()) {
      BroadcastListener listener = method.getAnnotation(BroadcastListener.class);

      if (listener == null) continue;

      // Register the listener
      BroadcastListenerRef registry = BroadcastListenerRef.from(listener.value(), method, bean);

      listenerStore.register(registry);
    }

    return bean;
  }
}
