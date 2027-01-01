package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Lỗi nghiệp vụ khi gửi form: quay lại trang trước và hiện thông báo.
 * Lỗi khi mở trang: hiện trang lỗi (quay lại sẽ tạo vòng lặp chuyển hướng).
 */
@ControllerAdvice(basePackages = "vn.edu.ute.uteexpress.web")
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ModelAndView onBusinessError(BusinessException ex, HttpServletRequest request, RedirectAttributes flash) {
        if ("GET".equals(request.getMethod())) {
            return errorPage(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        return back(ex.getMessage(), request, flash);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ModelAndView onConflict(HttpServletRequest request, RedirectAttributes flash) {
        return back("Vận đơn vừa được người khác cập nhật, hãy kiểm tra lại rồi thao tác tiếp", request, flash);
    }

    @ExceptionHandler(NotFoundException.class)
    public ModelAndView onNotFound(NotFoundException ex) {
        return errorPage(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    private static ModelAndView back(String message, HttpServletRequest request, RedirectAttributes flash) {
        flash.addFlashAttribute("error", message);
        return new ModelAndView("redirect:" + BackLink.of(request, "/dashboard"));
    }

    private static ModelAndView errorPage(HttpStatus status, String detail) {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(status);
        view.addObject("status", status.value());
        view.addObject("detail", detail);
        return view;
    }
}
