package com.furniture.shop.global.common;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Component
public class FileUtil {

    private final String uploadDir = "C:/upload/files";

    public String saveFile(MultipartFile file) throws IOException {

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalName = file.getOriginalFilename();
        String savedName = UUID.randomUUID() + "" + originalName;

        File target = new File(dir, savedName);
        file.transferTo(target);

        return "/uploads/" + savedName;
    }
}
