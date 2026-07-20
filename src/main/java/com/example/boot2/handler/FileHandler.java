package com.example.boot2.handler;

import com.example.boot2.dto.FileDTO;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class FileHandler {
    private final String UP_DIR = "C:\\web_260315_kim\\_myProject\\java\\_fileUpload";
    public List<FileDTO> uploadFile(MultipartFile[] files) {
        List<FileDTO> fileDTOList = new ArrayList<>();

        LocalDate date = LocalDate.now();
        String today = date.toString().replace("-", File.separator);
        File folders = new File(UP_DIR, today);

        if(!folders.exists()){
            folders.mkdirs();
        }

        //파일 정보 생성 FileDTO
        for(MultipartFile file: files){
            FileDTO fileDTO = new FileDTO();
            log.info("file >> {}", file.getName());
            log.info("file >> {}", file.getOriginalFilename());

            fileDTO.setFileName(file.getOriginalFilename());
            fileDTO.setFileSize(file.getSize());
            fileDTO.setFileType(file.getContentType().startsWith("image")?1:0);
            fileDTO.setSaveDir(today);


            UUID uuid = UUID.randomUUID();
            String uuidString = uuid.toString();
            fileDTO.setUuid(uuidString);

            fileDTOList.add(fileDTO);
            String fileName = uuidString + "_" + file.getOriginalFilename();
            String fileThName = uuidString + "_th_" + file.getOriginalFilename();

            File storeFile = new File(folders, fileName);

            try {
                file.transferTo(storeFile);
                if(fileDTO.getFileType()==1){
                    File thumbnail = new File(folders, fileThName);
                    Thumbnails.of(storeFile)
                            .size(100, 100)
                            .toFile(thumbnail);
                }

            } catch (Exception e) {
                log.info("file save Error~!!");
                e.printStackTrace();
            }


        }


        return fileDTOList;
    }
}
