package com.asdf.minilog.repository;

import com.asdf.minilog.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    public Optional<User> findByUserName(String username);
}
