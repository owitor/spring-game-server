package rpg.platform.modules.user.boundary.mapper;

import org.mapstruct.Mapper;
import rpg.platform.modules.user.boundary.CreateUserInputBoundary;
import rpg.platform.modules.user.boundary.UserOutputBoundary;
import rpg.platform.modules.user.model.User;

@Mapper(componentModel = "spring", uses = RoleBoundaryMapper.class)
public interface UserBoundaryMapper {

  UserOutputBoundary toOutputBoundary(User user);

  User toUser(CreateUserInputBoundary input);
}