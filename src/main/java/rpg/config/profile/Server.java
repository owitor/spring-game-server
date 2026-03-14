package rpg.config.profile;

import java.lang.annotation.*;
import org.springframework.context.annotation.Profile;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Profile("server")
public @interface Server {}
