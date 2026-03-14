package rpg.platform.modules.user.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rpg.platform.core.spring.data.pageable.ApiPageableResponse;
import rpg.platform.core.spring.data.pageable.PageableRequest;
import rpg.platform.modules.user.boundary.CreateUserInputBoundary;
import rpg.platform.modules.user.boundary.UserFilterInputBoundary;
import rpg.platform.modules.user.boundary.UserOutputBoundary;
import rpg.platform.modules.user.boundary.mapper.UserBoundaryMapper;
import rpg.platform.modules.user.service.UserService;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService service;

  private final UserBoundaryMapper userBoundaryMapper;

  @PostMapping
  public ResponseEntity<UserOutputBoundary> createUser(
      @Valid @RequestBody CreateUserInputBoundary input) {
    var user = this.service.createUser(userBoundaryMapper.toUser(input));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(this.userBoundaryMapper.toOutputBoundary(user));
  }

  @GetMapping
  public ResponseEntity<ApiPageableResponse<UserOutputBoundary>> getAllUsers(
      PageableRequest pageable, UserFilterInputBoundary filter) {
    Slice<UserOutputBoundary> users =
        service.getAllUsers(pageable, filter).map(userBoundaryMapper::toOutputBoundary);

    return ResponseEntity.ok(ApiPageableResponse.from(users));
  }

  @GetMapping("/{id}")
  public ResponseEntity<UserOutputBoundary> getUser(@PathVariable UUID id) {
    return service
        .getUser(id)
        .map(userBoundaryMapper::toOutputBoundary)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }
}
