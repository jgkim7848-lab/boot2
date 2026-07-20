package com.example.boot2.service;

import com.example.boot2.dto.AuthUserDTO;
import com.example.boot2.dto.UserDTO;
import com.example.boot2.entity.AuthUser;
import com.example.boot2.entity.User;

import java.util.List;

public interface UserService {

    // convert
    // DTO -> entity
    default User convertDtoToEntity(UserDTO userDTO){
        return User.builder()
                .email(userDTO.getEmail())
                .pwd(userDTO.getPwd())
                .nickName(userDTO.getNickName())
                .build();
    }

    // Entity -> DTO
    default UserDTO convertEntityToDto(User user){
        return UserDTO.builder()
                .email(user.getEmail())
                .nickName(user.getNickName())
                .lastLogin(user.getLastLogin())
                .regDate(user.getRegDate())
                .modDate(user.getModDate())
                .authList(user.getAuthList() == null ?  null :
                        user.getAuthList().stream()
                                .map(this :: convertAuthEntityToAuthDto)
                                .toList())
                .build();
    }

    default AuthUserDTO convertAuthEntityToAuthDto(AuthUser authUser){
        return AuthUserDTO.builder()
                .id(authUser.getId())
                .email(authUser.getUser().getEmail())
                .role(authUser.getAuth().getRoleName())
                .build();
    }


    String insert(UserDTO userDTO);
    boolean checkEmail(String email);


    void lastloginUpdate(String name);

    void grantAdminRole(String adminEmail);

    UserDTO getDetail(String name);

    String modify(UserDTO userDTO);

    List<UserDTO> getList();

    String remove(String name);
}