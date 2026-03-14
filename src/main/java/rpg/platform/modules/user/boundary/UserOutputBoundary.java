package rpg.platform.modules.user.boundary;

import java.util.Set;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserOutputBoundary {

  private UUID id;

  private String name;

  private String email;

  private Set<RoleOutputBoundary> roles;
}
