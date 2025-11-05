package com.authservice.model;

import com.authservice.dto.ApiResponse;
import com.authservice.dto.RegistrationDto;
import com.authservice.entity.User;
import com.authservice.repositories.UserRepo;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private UserRepo userRepo;
    private PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }


    public ApiResponse<String> register(RegistrationDto userDto) {
        // if exists don't register
        if (userRepo.existsByEmail(userDto.getEmail()) || userRepo.existsByMobile(userDto.getMobile())) {
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("Failed Registration!!! Duplicate Entry!!!");
            response.setCode(300);
            response.setData("Mobile or Email already exists!!! ");
            return response;
            //  if user not exists then Register
        } else {
            User user = new User();
            BeanUtils.copyProperties(userDto, user);
            user.setPassword(passwordEncoder.encode(user.getPassword()));

            userRepo.save(user);
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("Register successful");
            response.setCode(201);
            response.setData("Congratulations!! Welcome to Spring Security !!!");
            return response;
        }


    }

    public long getUserId(String mobile) {
        User user = userRepo.findByMobile(mobile);
        long userId = user.getId();
        return userId;
    }
}
