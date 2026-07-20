package com.example.boot2.service;

import com.example.boot2.dto.BoardDTO;
import com.example.boot2.dto.BoardFileDTO;
import com.example.boot2.dto.FileDTO;
import com.example.boot2.entity.Board;
import com.example.boot2.entity.File;
import com.example.boot2.repository.BoardRepository;
import com.example.boot2.repository.FileRepository;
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
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
@Service
public class BoardServiceImpl implements BoardService{
    private final BoardRepository boardRepository;
    private final FileRepository fileRepository;

    @Transactional
    @Override
    public Long insert(BoardFileDTO boardFileDTO) {
        Board board = convertDtoToEntity(boardFileDTO.getBoardDTO());
        List<FileDTO> fileDTOList = boardFileDTO.getFileList();
        // fileQty 값만 넣어서 저장
        if(fileDTOList != null){
            board.setFileQty(fileDTOList.size());
        }
        long bno = boardRepository.save(board).getBno();
        // bno 얻어서 fileDto bno setting
        if(bno > 0 && fileDTOList != null){
            for(FileDTO fileDTO : fileDTOList){
                fileDTO.setBno(bno);
                fileRepository.save(convertDtoToEntity(fileDTO));
            }
        }

        return bno;
    }

    @Override
    public FileDTO getFile(String uuid) {
        File file = fileRepository.findById(uuid)
                .orElseThrow(()-> new EntityNotFoundException("해당 파일이 없습니다."));
        FileDTO fileDTO = convertEntityToDto(file);
        return fileDTO;
    }

    @Transactional
    @Override
    public long fileRemove(String uuid) {
        File file = fileRepository.findById(uuid)
                .orElseThrow(()-> new EntityNotFoundException("해당 파일이 없습니다."));
        // 파일 갯수 차감 -1
        Board board = boardRepository.findById(file.getBno())
                .orElseThrow(()-> new EntityNotFoundException("해당 파일이 없습니다."));
        board.setFileQty(board.getFileQty()-1);
        fileRepository.deleteById(uuid);
        return board.getBno();
    }

    @Transactional
    @Override
    public void modify(BoardFileDTO boardFileDTO) {
        Board board = boardRepository.findById(boardFileDTO.getBoardDTO().getBno())
                .orElseThrow(()-> new EntityNotFoundException("존재하지 않는 게시글입니다."));
        board.setTitle(boardFileDTO.getBoardDTO().getTitle());
        board.setContent(boardFileDTO.getBoardDTO().getContent());
        board.setReadCount(board.getReadCount()-1);

        if(boardFileDTO.getFileList() != null){
            board.setFileQty(board.getFileQty()+boardFileDTO.getFileList().size());
            for(FileDTO fileDTO : boardFileDTO.getFileList()){
                // bno가 없음.
                fileDTO.setBno(board.getBno());
                fileRepository.save(convertDtoToEntity(fileDTO));
            }
        }
    }

    @Override
    public List<FileDTO> getTodayFileList(String today) {
        // select * from file where save_dir = today
        // findBy**  => repository에 등록
        List<File> fileList = fileRepository.findBySaveDir(today);
        if(fileList != null || fileList.isEmpty()){
            return fileList.stream()
                    .map(this::convertEntityToDto)
                    .toList();
        }
        return null;
    }



    @Override
    public Long insert(BoardDTO boardDTO) {
        Board board = convertDtoToEntity(boardDTO);
        Long bno = boardRepository.save(board).getBno();  // 저장 후 bno 가져가기
        return bno;
    }

    @Override
    public List<BoardDTO> getList() {
        List<Board> boardList = boardRepository.findAll(
                Sort.by(Sort.Direction.DESC, "bno"));

        List<BoardDTO> boardDTOList = boardList
                .stream()
                .map(board -> convertEntityToDto(board))
                .toList();
        return boardDTOList;
    }

    @Override
    public BoardFileDTO getDetail(Long bno) {
        Optional<Board> optional =  boardRepository.findById(bno);
        if(optional.isPresent()){
            Board board = optional.get();
            BoardDTO boardDTO = convertEntityToDto(board);
            board.setReadCount(board.getReadCount()+1);
            boardRepository.save(board);
            List<File> fileList = fileRepository.findByBno(bno);
            List<FileDTO> fileDTOList = fileList.stream()
                    .map(this::convertEntityToDto)
                    .toList();

            BoardFileDTO boardFileDTO = new BoardFileDTO(boardDTO, fileDTOList);

            return boardFileDTO;
        }
        return null;
    }

    @Override
    public void update(BoardDTO boardDTO) {
        Optional<Board> optional = boardRepository.findById(boardDTO.getBno());
        if(optional.isPresent()){
            Board board = optional.get();
            board.setTitle(boardDTO.getTitle());
            board.setContent(boardDTO.getContent());
            board.setReadCount(board.getReadCount()-1);
            boardRepository.save(board);
        }
    }

    @Override
    public void remove(Long bno) {
        boardRepository.deleteById(bno);
    }

    @Override
    public Page<BoardDTO> getList(int pageNo) {
        Pageable pageable = PageRequest.of(pageNo-1, 10,
                Sort.by("bno").descending());
        Page<Board> pageList = boardRepository.findAll(pageable);
        log.info("pageList >> {}", pageList);
        Page<BoardDTO> boardDTOPage = pageList.map(this :: convertEntityToDto);
        return boardDTOPage;
    }

    @Override
    public List<BoardDTO> getTop5List() {
        return boardRepository.findTop5ByOrderByReadCountDesc()
                .stream()
                .map(this::convertEntityToDto)
                .toList();
    }


    @Override
    public Page<BoardDTO> getList(int pageNo, String type, String keyword) {
        Pageable pageable = PageRequest.of(pageNo-1, 10,
                Sort.by("bno").descending());
        Page<Board> pageList = boardRepository.searchBoard(type, keyword, pageable);

        return pageList.map(this::convertEntityToDto);
    }


}

