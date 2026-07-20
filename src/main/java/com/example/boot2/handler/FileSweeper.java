package com.example.boot2.handler;

import com.example.boot2.dto.FileDTO;
import com.example.boot2.service.BoardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// 스케줄링 사용
@EnableScheduling
@Slf4j
@Component
@RequiredArgsConstructor
public class FileSweeper {
    private final BoardService boardService;
    private final String BASE_PATH = "D:\\web_260316_omr\\_myProject\\_java\\_fileUpload\\";

    @Scheduled(cron = "00 29 11 * * * ")
    public void fileSweeper(){
        log.info(">>>>> fileSweeper Start >> {}", LocalDateTime.now());
        LocalDate now = LocalDate.now();
        String today = now.toString().replace("-", File.separator);

        List<FileDTO> dbFileList = boardService.getTodayFileList(today);
        log.info(">>> dbFileList >> {}", dbFileList);

        List<String> currFile = new ArrayList<>();
        for(FileDTO fileDTO : dbFileList){
            String fileName = BASE_PATH + today + File.separator + fileDTO.getUuid()+"_"+fileDTO.getFileName();
            currFile.add(fileName);

            if(fileDTO.getFileType() == 1){
                String fileThName = BASE_PATH + today + File.separator + fileDTO.getUuid()+"_th_"+fileDTO.getFileName();
                currFile.add(fileThName);
            }
        }
        log.info(">>> currFile >> {}", currFile);

        File dir = Paths.get(BASE_PATH+today).toFile();

        File[] allFileObject = dir.listFiles();

        for(File file: allFileObject){
            String storedFileName = file.toPath().toString();
            if(!currFile.contains(storedFileName)){
                file.delete(); // 삭제
                log.info(">>> 삭제되는 파일이름 >> {}", storedFileName);
            }
        }

        log.info(">>>>> fileSweeper End >> {}", LocalDateTime.now());
    }
}

