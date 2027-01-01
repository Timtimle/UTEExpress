package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.config.AppProperties;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Lưu ảnh tải lên. Loại tệp được nhận diện từ nội dung, không tin vào tên hay Content-Type do client gửi. */
@Service
public class FileStorageService {

    public static final String AVATARS = "avatars";
    public static final String PROOFS = "proofs";

    private static final long MAX_BYTES = 5 * 1024 * 1024;

    private final Path root;

    public FileStorageService(AppProperties properties) {
        this.root = Path.of(properties.getUploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root.resolve(AVATARS));
            Files.createDirectories(root.resolve(PROOFS));
        } catch (IOException ex) {
            throw new UncheckedIOException("Không tạo được thư mục lưu ảnh " + root, ex);
        }
    }

    /** Lưu ảnh với tên ngẫu nhiên và trả về tên tệp. */
    public String saveImage(MultipartFile file, String folder) {
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessException("Ảnh quá lớn, hãy chọn ảnh dưới 5 MB");
        }
        try {
            String fileName = UUID.randomUUID() + "." + detectExtension(file);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, root.resolve(folder).resolve(fileName));
            }
            return fileName;
        } catch (IOException ex) {
            throw new UncheckedIOException("Không lưu được ảnh", ex);
        }
    }

    public Resource load(String folder, String fileName) {
        Path dir = root.resolve(folder);
        Path file = dir.resolve(fileName).normalize();
        if (!file.startsWith(dir) || !Files.isRegularFile(file)) {
            throw new NotFoundException("Không tìm thấy ảnh");
        }
        return new FileSystemResource(file);
    }

    /** Địa chỉ dạng file:/.../ để Spring MVC phục vụ như tệp tĩnh. */
    public String locationOf(String folder) {
        String uri = root.resolve(folder).toUri().toString();
        return uri.endsWith("/") ? uri : uri + "/";
    }

    private static String detectExtension(MultipartFile file) throws IOException {
        byte[] head;
        try (InputStream in = file.getInputStream()) {
            head = in.readNBytes(12);
        }
        if (head.length >= 3 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (head.length >= 4 && (head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G') {
            return "png";
        }
        if (head.length >= 12 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
            return "webp";
        }
        throw new BusinessException("Chỉ nhận ảnh JPG, PNG hoặc WEBP");
    }
}
