package com.example.boot2.repository;

import com.example.boot2.entity.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BoardCustomRepository {
    Page<Board> searchBoard(String type, String keyword, Pageable pageable);


}
