package com.example.boot2.service;

import com.example.boot2.dto.UserDTO;
import com.example.boot2.entity.AuthRole;
import com.example.boot2.entity.User;
import com.example.boot2.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

@Override
public String insert(UserDTO userDTO) {

    if(userRepository.existsByEmail(userDTO.getEmail())){
        return null;
    }

    userDTO.setPwd(passwordEncoder.encode(userDTO.getPwd()));

    User user = convertDtoToEntity(userDTO);

    user.addAuth(AuthRole.USER);

    return userRepository.save(user).getEmail();
}

    @Override
    public boolean checkEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    @Override
    public void lastloginUpdate(String name) {
        User user = userRepository.findById(name)
                .orElseThrow(() -> new EntityNotFoundException("해당 사용자가 없습니다."));
        user.setLastLogin(LocalDateTime.now());
    }

    @Transactional
    @Override
    public void grantAdminRole(String adminEmail) {

        User user = userRepository.findById(adminEmail)
                .orElseThrow(()-> new EntityNotFoundException("존재하지 않는 회원입니다."));
        boolean hasAdmin = user.getAuthList().stream()
                .anyMatch(auth -> auth.getAuth() == AuthRole.ADMIN);
        if(!hasAdmin){
            user.addAuth(AuthRole.ADMIN);
        }else{
            user.removeAuth(AuthRole.ADMIN);
        }
    }

    @Override
    public UserDTO getDetail(String name) {
        User user = userRepository.findByEmailWithAuth(name)
                .orElseThrow(()-> new EntityNotFoundException("해당 유저가 없습니다."));
        return convertEntityToDto(user);
    }

    @Transactional
    @Override
    public String modify(UserDTO userDTO) {
        User user = userRepository.findById(userDTO.getEmail())
                .orElseThrow(()-> new EntityNotFoundException("해당 유저가 없습니다."));
        log.info(">>>> userDTO >> {}",userDTO);
        if(!userDTO.getPwd().isEmpty() && userDTO.getPwd() != null){
            String changePwd = passwordEncoder.encode(userDTO.getPwd());
            user.setPwd(changePwd);
        }
        user.setNickName(userDTO.getNickName());
        log.info(">>>> changeUser >> {}",user);
        return user.getEmail();
    }

    @Override
    public List<UserDTO> getList() {
        return userRepository.findByAllwithAuthList()
                .stream()
                .map(this :: convertEntityToDto)
                .toList();
    }

    @Transactional
    @Override
    public String remove(String name) {
        User user = userRepository.findById(name)
                .orElseThrow(()-> new EntityNotFoundException("해당 유저가 없습니다."));
        userRepository.deleteById(name);
        return user.getEmail();
    }
}