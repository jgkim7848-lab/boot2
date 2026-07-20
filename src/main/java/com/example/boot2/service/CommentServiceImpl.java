package com.example.boot2.service;
//CommentServiceImpl
import com.example.boot2.dto.CommentDTO;
import com.example.boot2.entity.Board;
import com.example.boot2.entity.Comment;
import com.example.boot2.repository.BoardRepository;
import com.example.boot2.repository.CommentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final BoardRepository boardRepository;

    @Transactional
    @Override
    public long post(CommentDTO commentDTO) {

        Board board = boardRepository.findById(commentDTO.getBno())
                .orElseThrow(() -> new EntityNotFoundException());
        board.setCmtQty(board.getCmtQty()+1);
        long cno = commentRepository.save(convertDtoToEntity(commentDTO)).getCno();// 잘들어갔는지확인을위해getCno를한다?????
        return cno;


    }

    @Transactional
    @Override
    public List<CommentDTO> getList(long bno) {
        List<Comment> list = commentRepository.findByBno(bno);
        List<CommentDTO> commentDTOList = list.stream()
                .map(this::convertEntityToDto)
                .toList();

        return commentDTOList;
    }

    @Transactional
    @Override
    public Page<CommentDTO> getList(long bno, int page) {
        Pageable pageable = PageRequest.of(page-1, 5,
                Sort.by("cno").descending());

        Page<Comment> list = commentRepository.findByBno(bno, pageable);

        return list.map(this::convertEntityToDto);
    }

    @Transactional
    @Override
    public long modify(CommentDTO commentDTO) {
         Comment comment = commentRepository.findById(commentDTO.getCno())
                   .orElseThrow(()->new EntityNotFoundException("해당 댓글을 찾을수 없습니다."));
         comment.setContent(commentDTO.getContent());
         return comment.getCno();

    }

    @Transactional
    @Override
    public void remove(long cno) {
        Comment comment = commentRepository.findById(cno)
                .orElseThrow(()-> new EntityNotFoundException());
        Board board = boardRepository.findById(comment.getBno())
                .orElseThrow(() -> new EntityNotFoundException());
        board.setCmtQty(board.getCmtQty()-1);
        commentRepository.deleteById(cno);
    }

}
