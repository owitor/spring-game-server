package rpg.platform.core.spring.data.pageable;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiSortRequest {
  private String sortBy;
  private String direction;

  public Sort getSort() {
    if (this.sortBy == null || this.sortBy.isBlank()) {
      return null;
    }

    Sort.Direction dir = Sort.Direction.ASC;
    if (this.direction != null && this.direction.equalsIgnoreCase("DESC")) {
      dir = Sort.Direction.DESC;
    }

    return Sort.by(dir, this.sortBy);
  }
}
