package rpg.platform.modules.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rpg.platform.modules.user.boundary.CreateRoleInputBoundary;
import rpg.platform.modules.user.model.Role;
import rpg.platform.modules.user.repository.RoleRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class RoleService {

  private final RoleRepository roleRepository;

  @Transactional
  public Role createRole(CreateRoleInputBoundary input) {
    if (roleRepository.existsByName(input.getName())) {
      throw new IllegalArgumentException("Role já cadastrada");
    }

    Role role = Role.builder().name(input.getName()).build();

    role = roleRepository.save(role);

    return role;
  }
}
