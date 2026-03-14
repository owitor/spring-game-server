package rpg.platform.modules.user.boundary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import rpg.platform.core.spring.data.pageable.FilterMapper;
import rpg.platform.modules.user.model.User;
import rpg.platform.modules.user.repository.specification.UserSpecification;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserFilterInputBoundary implements FilterMapper<User> {
  private String searchTerm;

  @Override
  public Specification<User> toSpecification() {
    return UserSpecification.builder().build().searchTerm(this.searchTerm).build();
  }
}
