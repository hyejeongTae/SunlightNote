package com.sunlightnote.global.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.sunlightnote.global.exception.FileUploadException;

/**
 * 파일 업로드 유틸리티 클래스
 * 파일 저장, 삭제, 유효성 검사 등의 기능을 제공
 */
@Component
public class FileUploadUtil {

    @Value("${file.upload.dir}")
    private String uploadDir;

    // 허용되는 이미지 파일 확장자
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "heic", "JPG", "JPEG", "PNG", "HEIC");

    // 최대 파일 크기 (10MB)
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    /**
     * 업로드 디렉토리 초기화 (없으면 생성)
     */
    private void initializeUploadDirectory() throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    /**
     * 파일 확장자 추출
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 고유한 파일명 생성 (UUID + timestamp + 원본 확장자)
     */
    private String generateUniqueFilename(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return timestamp + "_" + uuid + "." + extension;
    }

    /**
     * 파일 유효성 검사
     * - 파일이 비어있는지 확인
     * - 파일 크기 확인
     * - 파일 확장자 확인
     */
    public void validateFile(MultipartFile file) {
        // 1. 파일이 비어있는지 확인
        if (file == null || file.isEmpty()) {
            throw new FileUploadException("업로드할 파일이 없습니다.");
        }

        // 2. 파일 크기 확인
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new FileUploadException("파일 크기가 너무 큽니다. 최대 10MB까지 업로드 가능합니다.");
        }

        // 3. 파일 확장자 확인
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new FileUploadException("지원하지 않는 파일 형식입니다. (허용: jpg, jpeg, png, heic)");
        }
    }

    /**
     * 파일 저장
     * 
     * @param file 업로드할 파일
     * @return 저장된 파일의 상대 경로
     */
    public String saveFile(MultipartFile file) {
        try {
            // 디렉토리 초기화
            initializeUploadDirectory();

            // 파일 유효성 검사
            validateFile(file);

            // 고유한 파일명 생성
            String uniqueFilename = generateUniqueFilename(file.getOriginalFilename());

            // 파일 저장 경로
            Path filePath = Paths.get(uploadDir, uniqueFilename);

            // 파일 저장
            Files.write(filePath, file.getBytes());

            // 상대 경로 반환 (DB에 저장할 경로)
            return uploadDir + "/" + uniqueFilename;

        } catch (FileUploadException e) {
            throw e;
        } catch (IOException e) {
            throw new FileUploadException("파일 저장 중 오류가 발생했습니다.", e);
        }
    }

    /**
     * 파일 삭제
     * 
     * @param filePath 삭제할 파일의 경로
     */
    public void deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        try {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            // 파일 삭제 실패 시 로그만 남기고 예외는 던지지 않음
            System.err.println("파일 삭제 실패: " + filePath);
            e.printStackTrace();
        }
    }

    /**
     * 파일이 존재하는지 확인
     */
    public boolean fileExists(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        return Files.exists(Paths.get(filePath));
    }
}
