package com.furniture.shop.global.common;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Component
public class FileUtil {

    @Value("${config.upload.root}")
    private String uploadDir;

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
    /**
     * DB에 저장된 URL(상대 경로)을 기반으로 서버에서 물리 파일을 삭제합니다.
     * @param fileUrl DB에 저장된 파일 URL (예: /uploads/abc.jpg)
     * @return 삭제 성공 여부
     */
    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty() || !fileUrl.startsWith("/uploads/")) {
            // 유효하지 않은 URL은 처리하지 않음
            return false;
        }

        // 1. 상대 경로(/uploads/)에서 저장된 파일 이름 추출
        // "/uploads/" 문자열을 제거하고 파일 이름만 남깁니다.
        String savedName = fileUrl.substring("/uploads/".length());

        // 2. 실제 파일 시스템 경로 생성
        File fileToDelete = new File(uploadDir, savedName);

        // 3. 파일 존재 여부 확인 및 삭제
        if (fileToDelete.exists() && fileToDelete.isFile()) {
            boolean isDeleted = fileToDelete.delete();
            if (isDeleted) {
                System.out.println("파일 삭제 성공: " + fileToDelete.getAbsolutePath());
            } else {
                System.err.println("파일 삭제 실패 (권한 문제 등): " + fileToDelete.getAbsolutePath());
            }
            return isDeleted;
        } else {
            System.out.println("삭제할 파일이 서버에 존재하지 않습니다: " + fileToDelete.getAbsolutePath());
            return false;
        }
    }
}
