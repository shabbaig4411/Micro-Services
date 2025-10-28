package com.authservice.repositories;

import com.authservice.entity.User;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Long> {

    boolean existsByEmail(@Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Invalid email format"
    ) String email);

    boolean existsByMobile(@Pattern(regexp = "^[6-9]\\d{9}$",message = "Invalid Mobile Number!!!") String mobile);

    User findByMobile(String mobile);
}
