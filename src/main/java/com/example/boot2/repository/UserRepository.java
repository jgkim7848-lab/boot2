package com.example.boot2.repository;

import com.example.boot2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {

    @Query("select u from User u left join fetch u.authList where u.email = :email")
    Optional<User> findByEmailWithAuth(@Param("email")String email);

    @Query("select distinct u from User u left join fetch u.authList")
    List<User> findByAllwithAuthList();

    //1번과제??
    boolean existsByEmail(String email);

}