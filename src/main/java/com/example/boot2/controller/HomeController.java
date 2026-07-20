package com.example.boot2.controller;

import com.example.boot2.entity.Board;
import com.example.boot2.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final BoardRepository boardRepository;


    @GetMapping("/")
    public String home(Model model){

        List<Board> topBoardList =
                boardRepository.findTop5ByOrderByReadCountDesc();

        model.addAttribute("topBoardList", topBoardList);


        return "index";
    }

}