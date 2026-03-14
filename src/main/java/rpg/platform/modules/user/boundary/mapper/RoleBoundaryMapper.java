package rpg.platform.modules.user.boundary.mapper;

import org.mapstruct.Mapper;
import rpg.platform.modules.user.boundary.RoleOutputBoundary;
import rpg.platform.modules.user.model.Role;

@Mapper(componentModel = "spring")
public interface RoleBoundaryMapper {

  RoleOutputBoundary toOutputBoundary(Role role);
}
