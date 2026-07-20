package com.example.boot2.security;

import com.example.boot2.entity.User;
import com.example.boot2.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class CustomUserService implements UserDetailsService {
    @Autowired
    UserRepository userRepository;

    @Transactional(readOnly = true)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = userRepository
                .findByEmailWithAuth(username)
                .orElseThrow(() -> new EntityNotFoundException(("user not found: " + username)));
        log.info(">>>>>> login User >> {}", user);
        log.info(">>>>>>>>login User>> {}", user.getAuthList());

        return new CustomAuthUser(user);
    }
}
