package com.authservice.model;

import com.authservice.entity.User;
import com.authservice.repositories.UserRepo;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class LoginUserDetailsService implements UserDetailsService {

    private UserRepo userRepo;
    public LoginUserDetailsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String loginBy) throws UsernameNotFoundException {
        //  loginSubject -> loginBy
        User user=userRepo.findByMobile(loginBy);
        //return new org.springframework.security.core.userdetails.User(user.getMobile(),user.getPassword(), Collections.emptyList());
        //  Role Based Login
         return new org.springframework.security.core.userdetails.User(user.getMobile(),user.getPassword(), Collections.singletonList(new SimpleGrantedAuthority(user.getRole().toUpperCase())));

    }
}
