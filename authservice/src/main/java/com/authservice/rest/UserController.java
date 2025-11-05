package com.authservice.rest;

import com.authservice.dto.ApiResponse;
import com.authservice.dto.LoginDto;
import com.authservice.dto.ForgotPasswordDto;
import com.authservice.dto.RegistrationDto;
import com.authservice.entity.User;
import com.authservice.exception.InvalidPasswordException;
import com.authservice.model.JwtService;
import com.authservice.model.RegistrationService;
import com.authservice.repositories.UserRepo;
import com.authservice.util.OtpEntry;
import com.authservice.util.OtpUtil;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private RegistrationService registrationService;
    private UserRepo userRepo;
    private AuthenticationManager authenticationManager;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private OtpUtil otpUtil;

    private final Map<String, OtpEntry> otpStore = new HashMap<>();

    public UserController(RegistrationService registrationService, UserRepo userRepo, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, JwtService jwtService, OtpUtil otpUtil) {
        this.registrationService = registrationService;
        this.userRepo = userRepo;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpUtil = otpUtil;
    }

    // http://localhost:5555/auth/api/v1/register
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@RequestBody @Valid RegistrationDto userDto, BindingResult bindingResult) {

        //  validation
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .toList();

            ApiResponse<List<String>> response = new ApiResponse<>();
            response.setMessage("Validation Failed!");
            response.setCode(400);
            response.setData(errors);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } else {

            ApiResponse<String> response = registrationService.register(userDto);
            return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
        }
    }

    //  login by Mobile And Password
    // http://localhost:5555/auth/api/v1/login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> loginCheck(@RequestBody @Valid LoginDto loginDto, BindingResult bindingResult) {

        //  validation
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .toList();

            ApiResponse<List<String>> response = new ApiResponse<>();
            response.setMessage("Validation Failed!");
            response.setCode(400);
            response.setData(errors);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        boolean result = userRepo.existsByMobile(loginDto.getMobile());
        if (result) {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(loginDto.getMobile(), loginDto.getPassword());
            try {
                Authentication authentication = authenticationManager.authenticate(token);

                if (authentication.isAuthenticated()) {
                    //  Generate Token
                    long userId=registrationService.getUserId(loginDto.getMobile());

                    String jwtToken = jwtService.generateToken(userId);

                    //  returning back Jwt Token to Client to handle manually
                    ApiResponse response = new ApiResponse<>();
                    response.setMessage("Logged in successfully!");
                    response.setCode(200);
                    response.setData("Token: " + jwtToken);
                    return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
                }
            } catch (BadCredentialsException e) {
                throw new InvalidPasswordException("Invalid Password!!!!");
            } catch (AuthenticationException e) {
                throw new InvalidPasswordException("Invalid Password!!!!");
            }
        }
        ApiResponse response = new ApiResponse<>();
        response.setMessage("Not Registered");
        response.setCode(404);
        response.setData("User not found");
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
    }

    // http://localhost:5555/auth/api/v1/otp/9876543210
    @PostMapping("/otp/{mobile}")
    public ResponseEntity<ApiResponse<?>> generateOtp(@PathVariable String mobile) {
        //  validate mobile
        boolean result = userRepo.existsByMobile(mobile);
        if (result) {
            String otp = otpUtil.generateOtp(mobile);
            otpStore.put(mobile, new OtpEntry(mobile, otp, LocalDateTime.now().plusMinutes(5))); // valid for 5 mins
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("OTP Sent Successful to Registered Mobile and Email.");
            response.setCode(200);
            response.setData("OTP Sent Successful to Registered Mobile and Email. Which is valid for 5 minutes. ");
            return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
        } else {
            // user not found
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("User not registered");
            response.setCode(403);
            response.setData("User Not Found!!");
            return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
        }

    }


    // http://localhost:5555/auth/api/v1/forgotpassword
    @PostMapping("/forgotpassword")
    public ResponseEntity<ApiResponse<?>> forgotPassword(@RequestBody @Valid ForgotPasswordDto forgotPasswordDto, BindingResult bindingResult) {

        //  validation
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .toList();

            ApiResponse<List<String>> response = new ApiResponse<>();
            response.setMessage("Validation Failed!");
            response.setCode(400);
            response.setData(errors);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        //  newPassword.equals(confirmNewPassword)
        boolean result = userRepo.existsByMobile(forgotPasswordDto.getMobile());
        if (result) {

            OtpEntry entry = otpStore.get(forgotPasswordDto.getMobile());

            if (entry.mobile().equals(forgotPasswordDto.getMobile())
                    && LocalDateTime.now().isBefore(entry.expiry())
                    && entry.otp().equals(forgotPasswordDto.getOtp())) {

                User user = new User();
                BeanUtils.copyProperties(forgotPasswordDto, user);
                userRepo.save(user);

                ApiResponse res = new ApiResponse();
                res.setMessage("New Password set Successful.");
                res.setCode(200);
                res.setData(" Updated password Done.");
                return new ResponseEntity<>(res, HttpStatusCode.valueOf(res.getCode()));

            }
        }
        ApiResponse res = new ApiResponse();
        res.setMessage("Failed to set Password!!!");
        res.setCode(400);
        res.setData(" Invalid OTP!!! ");
        return new ResponseEntity<>(res, HttpStatusCode.valueOf(res.getCode()));

    }




    
}






