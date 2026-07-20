package com.example.boot2.repository;

import com.example.boot2.entity.Board;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;

import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static com.example.boot2.entity.QBoard.board;


@Slf4j
public class BoardCustomRepositoryImpl implements BoardCustomRepository{

    private final JPAQueryFactory jpaQueryFactory;

    public BoardCustomRepositoryImpl(EntityManager em){
        this.jpaQueryFactory = new JPAQueryFactory(em);
    }

    @Override
    public Page<Board> searchBoard(String type, String keyword, Pageable pageable) {

        BooleanExpression condition = null;

        if(type != null && keyword != null){
            String[] typeArr = type.split("");
            for(String t : typeArr){
                switch (t){
                    case "t" :
                        condition = (condition == null) ?
                                board.title.containsIgnoreCase(keyword) :
                                condition.or(board.title.containsIgnoreCase(keyword));                                ;
                        break;
                    case "w" :
                        condition = (condition == null) ?

                                board.writer.containsIgnoreCase(keyword) :

                                condition.or(board.writer.containsIgnoreCase(keyword));
                        break;
                    case "c" :
                        condition = (condition == null) ?
                                board.content.containsIgnoreCase(keyword) :
                                condition.or(board.content.containsIgnoreCase(keyword));
                        break;
                    default: break;
                }
            }
        }

        List<Board> result = jpaQueryFactory
                .selectFrom(board)
                .where(condition)
                .orderBy(board.bno.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        log.info("condition >> {}", condition);
        log.info("offset >> {}", pageable.getOffset());
        log.info("result >> {}", result);

        long total = jpaQueryFactory.selectFrom(board)
                .where(condition)
                .fetch()
                .size();

        return new PageImpl<>(result, pageable, total);
    }
}