package rpg.platform.modules.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rpg.platform.core.spring.data.pageable.FilterMapper;
import rpg.platform.modules.user.model.User;
import rpg.platform.modules.user.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

  private final UserRepository userRepository;

  @Transactional
  public User createUser(User user) {
    if (userRepository.existsByEmail(user.getEmail())) {
      throw new IllegalArgumentException("Email já cadastrado");
    }

    userRepository.save(user);

    return user;
  }


  public Slice<User> getAllUsers(Pageable pageable, FilterMapper<User> filter) {
    Specification<User> specs = filter.toSpecification();
    return userRepository.findAll(specs, pageable);
  }

  public Optional<User> getUser(UUID id) {
    return userRepository.findById(id);
  }
}
