package vn.edu.ute.uteexpress.exception;

/** Lỗi nghiệp vụ; nội dung hiển thị thẳng cho người dùng. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
