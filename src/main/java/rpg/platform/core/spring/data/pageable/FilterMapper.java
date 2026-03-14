package rpg.platform.core.spring.data.pageable;

import org.springframework.data.jpa.domain.Specification;

public interface FilterMapper<T> {
  Specification<T> toSpecification();
}
