package com.example.boot2.service;

import com.example.boot2.dto.BoardDTO;
import com.example.boot2.dto.BoardFileDTO;
import com.example.boot2.dto.FileDTO;
import com.example.boot2.entity.Board;
import com.example.boot2.entity.File;
import org.springframework.data.domain.Page;

import java.util.List;

public interface BoardService {
    default Board convertDtoToEntity(BoardDTO boardDTO){
        return Board.builder()
                .bno(boardDTO.getBno())
                .title(boardDTO.getTitle())
                .writer(boardDTO.getWriter())
                .content(boardDTO.getContent())
                .readCount(boardDTO.getReadCount())
                .cmtQty(boardDTO.getCmtQty())
                .fileQty(boardDTO.getFileQty())
                .build();
    }

    default BoardDTO convertEntityToDto(Board board){
        return BoardDTO.builder()
                .bno(board.getBno())
                .title(board.getTitle())
                .writer(board.getWriter())
                .content(board.getContent())
                .readCount(board.getReadCount())
                .cmtQty(board.getCmtQty())
                .fileQty(board.getFileQty())
                .regDate(board.getRegDate())
                .modDate(board.getModDate())
                .build();
    }

    Long insert(BoardDTO boardDTO);
    List<BoardDTO> getList();
    BoardFileDTO getDetail(Long bno);
    void update(BoardDTO boardDTO);
    void remove(Long bno);
    Page<BoardDTO> getList(int pageNo);

    default File convertDtoToEntity(FileDTO fileDTO){
        return File.builder()
                .uuid(fileDTO.getUuid())
                .saveDir(fileDTO.getSaveDir())
                .fileName(fileDTO.getFileName())
                .fileType(fileDTO.getFileType())
                .bno(fileDTO.getBno()) // 의미 없는 값 => 나중에 따로 설정해야 됨.
                .fileSize(fileDTO.getFileSize())
                .build();
    }

    default FileDTO convertEntityToDto(File file){
        return FileDTO.builder()
                .uuid(file.getUuid())
                .saveDir(file.getSaveDir())
                .fileName(file.getFileName())
                .fileType(file.getFileType())
                .bno(file.getBno())
                .fileSize(file.getFileSize())
                .regDate(file.getRegDate())
                .modDate(file.getModDate())
                .build();
    }

    List<BoardDTO> getTop5List();

    Long insert(BoardFileDTO boardFileDTO);

    FileDTO getFile(String uuid);

    long fileRemove(String uuid);

    void modify(BoardFileDTO boardFileDTO);

    List<FileDTO> getTodayFileList(String today);

    Page<BoardDTO> getList(int pageNo, String type, String keyword);
}

