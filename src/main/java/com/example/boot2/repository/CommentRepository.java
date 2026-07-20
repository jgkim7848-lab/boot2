package com.example.boot2.repository;
import com.example.boot2.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByBno(Long bno);

    Page<Comment> findByBno(Long bno, Pageable pageable);

}
