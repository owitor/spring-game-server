package rpg.platform.modules.user.repository.specification;

import static org.springframework.util.StringUtils.hasText;

import java.util.List;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.jpa.domain.Specification;
import rpg.platform.modules.user.model.User;

@Builder
@Data
public class UserSpecification {
  @Builder.Default
  private Specification<User> specs = Specification.where((root, query, criteriaBuilder) -> null);

  public Specification<User> build() {
    return this.specs;
  }

  public UserSpecification searchTerm(String searchTerm) {
    if (hasText(searchTerm)) {
      this.specs = this.specs.and(searchByNameOrEmail(searchTerm));
    }

    return this;
  }

  public UserSpecification roles(List<String> roles) {
    if (roles != null && !roles.isEmpty()) {
      this.specs = this.specs.and(filterByRoles(roles));
    }

    return this;
  }

  private Specification<User> searchByNameOrEmail(String search) {
    return (root, query, criteriaBuilder) -> {
      if (!hasText(search)) {
        return null;
      }

      String pattern = "%" + search.toLowerCase() + "%";

      return criteriaBuilder.or(
          criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
          criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), pattern));
    };
  }

  private Specification<User> filterByRoles(List<String> roles) {
    return (root, query, criteriaBuilder) -> root.get("roles").in(roles);
  }
}
