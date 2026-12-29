package com.website.lider.technologies.repository;

import com.website.lider.technologies.entity.User;
import com.website.lider.technologies.enums.UserRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByName(String username);

  Optional<User> findByEmail(String email);

  List<User> findByRole(UserRole role);

  List<User> findByIsActiveTrue();

  boolean existsByName(String username);

  boolean existsByEmail(String email);
}
