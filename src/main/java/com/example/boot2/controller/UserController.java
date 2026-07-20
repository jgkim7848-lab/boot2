package com.example.boot2.controller;

import com.example.boot2.dto.UserDTO;
import com.example.boot2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RequestMapping("/user/*")
@Controller
public class UserController {
    private final UserService userService;

    @GetMapping("/join")
    public void join(){}


    @PostMapping("/join")
    public String join(UserDTO userDTO,
                       Model model){

        if(userService.checkEmail(userDTO.getEmail())){

            log.info("중복 이메일 가입 시도");

            model.addAttribute(
                    "joinMsg",
                    "이미 존재하는 이메일입니다."
            );

            return "user/join";
        }


        String email = userService.insert(userDTO);

        log.info("회원가입 완료 : {}", email);

        return "redirect:/";
    }


    @GetMapping("/login")
    public void login(HttpServletRequest request, Model model){
        String errMsg = (String)request.getSession().getAttribute("errMsg");
        if(errMsg != null){
            log.info(">> errMsg>>{}", errMsg);
            model.addAttribute("errMsg", errMsg);
        }
        // 전송 후 지우기
        request.getSession().removeAttribute("errMsg");
    }

    @GetMapping("/admin")
    public String admin(@RequestParam("email")String adminEmail){
        //String adminEmail = "admin@test.com";
        userService.grantAdminRole(adminEmail);
        log.info(">>> grantADminRole success!!");
        return "redirect:/user/list";
    }

    @GetMapping("/modify")
    public void modify(Model model, Principal principal){
        UserDTO userDTO = userService.getDetail(principal.getName());
        model.addAttribute("userDTO", userDTO);
    }

    @PostMapping("/modify")
    public String modify(UserDTO userDTO ,
                         RedirectAttributes redirectAttributes,
                         HttpServletRequest request,
                         HttpServletResponse response){

        String email = userService.modify(userDTO);

        if(email != null){
            redirectAttributes.addFlashAttribute("modMsg","ok");
            logout(request, response);
            return "redirect:/";
        }else{
            redirectAttributes.addFlashAttribute("modMsg","fail");
            return "redirect:/user/modify";
        }

    }

    @GetMapping("/list")
    public void list(Model model){
        List<UserDTO> userList = userService.getList();
        model.addAttribute("userList", userList);
    }

    @GetMapping("/remove")
    public String remove(Principal principal,
                         RedirectAttributes redirectAttributes,
                         HttpServletRequest request,
                         HttpServletResponse response){
        String email = userService.remove(principal.getName());

        if(email != null){
            redirectAttributes.addFlashAttribute("delMsg","ok");
            logout(request, response);
            return "redirect:/";
        }else{
            redirectAttributes.addFlashAttribute("delMsg","fail");
            return "redirect:/user/modify";
        }

    }

    private void logout(HttpServletRequest request,
                        HttpServletResponse response){
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();
        if(auth != null){
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }
    }


    @GetMapping("/checkEmail")
    @ResponseBody
    public String checkEmail(String email){

        boolean result = userService.checkEmail(email);
        log.info("중복 결과 = {}", result);
        if(result){
            return "1"; // 중복
        }else{
            return "0"; // 사용가능
        }
    }


}