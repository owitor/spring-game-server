package rpg.platform.modules.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rpg.platform.modules.user.boundary.CreateRoleInputBoundary;
import rpg.platform.modules.user.boundary.RoleOutputBoundary;
import rpg.platform.modules.user.boundary.mapper.RoleBoundaryMapper;
import rpg.platform.modules.user.service.RoleService;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

  private final RoleService service;

  private final RoleBoundaryMapper roleBoundaryMapper;

  @PostMapping
  public ResponseEntity<RoleOutputBoundary> createRole(
      @Valid @RequestBody CreateRoleInputBoundary input) {
    var role = this.service.createRole(input);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(this.roleBoundaryMapper.toOutputBoundary(role));
  }
}
