package vn.edu.ute.uteexpress.web;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.LinkedHashMap;
import java.util.Map;

/** Chuyển lỗi kiểm tra dữ liệu thành Map để JSP viết ${errors.tenTruong}. Mỗi ô chỉ hiện lỗi đầu tiên. */
public final class FormErrors {

    private FormErrors() {
    }

    public static Map<String, String> of(BindingResult result) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            // Lỗi ép kiểu (gõ chữ vào ô số) có thông báo gốc bằng tiếng Anh nên thay bằng câu dễ hiểu
            errors.putIfAbsent(error.getField(),
                    error.isBindingFailure() ? "Giá trị không hợp lệ" : error.getDefaultMessage());
        }
        return errors;
    }
}
