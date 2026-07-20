package com.example.boot2.controller;

import com.example.boot2.dto.BoardDTO;
import com.example.boot2.dto.BoardFileDTO;
import com.example.boot2.dto.FileDTO;
import com.example.boot2.handler.FileHandler;
import com.example.boot2.handler.PagingHandler;
import com.example.boot2.service.BoardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@RequestMapping("/board/*")
@Controller
public class BoardController {
    private final BoardService boardService;
    private final FileHandler fileHandler;

    @GetMapping("/register")
    public void register(){}

    @PostMapping("/register")
    public String register(BoardDTO boardDTO,
                           @RequestParam(name = "files", required = false)MultipartFile[] files){

        List<FileDTO> fileList = null;
        if(files != null && files[0].getSize() > 0){
            fileList = fileHandler.uploadFile(files);
        }
        Long bno = boardService.insert(new BoardFileDTO(boardDTO, fileList));


        return "redirect:/board/list";
    }


    @GetMapping("/list")
    public void list(Model model,
                     @RequestParam(name = "pageNo", required = false,
                             defaultValue = "1") int pageNo,
                     @RequestParam(name = "type", required = false) String type,
                     @RequestParam(name = "keyword", required = false) String keyword){
        log.info("type >> {}", type);
        log.info("keyword >> {}", keyword);
        // page + search
        Page<BoardDTO> list = boardService.getList(pageNo, type, keyword);

        PagingHandler ph = new PagingHandler(list, pageNo, type, keyword);
        log.info("ph>>{}",ph);
        model.addAttribute("ph",ph);
    }

    @GetMapping("/detail")
    public void detail(@RequestParam("bno") Long bno, Model model){
        BoardFileDTO boardFileDTO = boardService.getDetail(bno);
        model.addAttribute("boardFile", boardFileDTO);
    }

    @PostMapping("/update")
    public String update(BoardDTO boardDTO,
                         RedirectAttributes redirectAttributes,
                         @RequestParam(name = "files", required = false)MultipartFile[] files){
        List<FileDTO> fileDTOList = null;
        if(files != null && files[0].getSize() > 0){
            fileDTOList = fileHandler.uploadFile(files);
        }
        boardService.modify(new BoardFileDTO(boardDTO, fileDTOList));

        redirectAttributes.addAttribute("bno",boardDTO.getBno());
        return "redirect:/board/detail";
    }

    @GetMapping("/remove")
    public String remove(@RequestParam("bno")Long bno){
        boardService.remove(bno);
        return "redirect:/board/list";
    }

    @ResponseBody
    @DeleteMapping("/file/{uuid}")
    public String fileRemove(@PathVariable("uuid")String uuid){
        // responseBody만 보내기
        long bno = boardService.fileRemove(uuid);
        return bno > 0 ? "1" : "0";
    }


}



