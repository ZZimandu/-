package example.be.storage;

import example.be.exception.CustomException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

// 이미지 파일을 저장하고 URL을 돌려준다.
// 지금은 서버 폴더(uploads/)에 저장한다. S3로 바꿀 때는 이 클래스만 바꾸면 된다.
@Component
public class ImageStorage {

    private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/webp");

    private final Path uploadDir;

    public ImageStorage(@Value("${file.upload-dir}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath();
    }

    // 저장 후 "/images/파일명" 형태의 URL 반환
    public String save(MultipartFile file) {
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "jpg, png, webp 이미지만 올릴 수 있습니다.");
        }

        // 원래 파일명 대신 UUID를 써서 이름 중복과 한글 파일명 문제를 피한다.
        String extension = getExtension(file.getContentType());
        String fileName = UUID.randomUUID() + extension;

        try {
            Files.createDirectories(uploadDir);
            file.transferTo(uploadDir.resolve(fileName));
        } catch (IOException e) {
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "이미지 저장에 실패했습니다.");
        }

        return "/images/" + fileName;
    }

    // 장소를 삭제할 때 이미지 파일도 지운다.
    public void delete(String imageUrl) {
        if (imageUrl == null) {
            return;
        }
        String fileName = imageUrl.replace("/images/", "");
        try {
            Files.deleteIfExists(uploadDir.resolve(fileName));
        } catch (IOException e) {
            // 파일 삭제에 실패해도 장소 삭제는 계속 진행한다.
        }
    }

    public Path getUploadDir() {
        return uploadDir;
    }

    private String getExtension(String contentType) {
        if (contentType.equals("image/png")) {
            return ".png";
        }
        if (contentType.equals("image/webp")) {
            return ".webp";
        }
        return ".jpg";
    }
}
