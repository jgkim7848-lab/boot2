package com.example.boot2.repository;

import com.example.boot2.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoardRepository extends JpaRepository<Board, Long>, BoardCustomRepository {
    List<Board> findTop5ByOrderByReadCountDesc();
}