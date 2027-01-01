package vn.edu.ute.uteexpress.exception;

/** Không tìm thấy dữ liệu, hoặc người dùng không có quyền biết là nó tồn tại. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
