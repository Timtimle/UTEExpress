package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.enums.Role;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.ChatService;
import vn.edu.ute.uteexpress.service.FileStorageService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import vn.edu.ute.uteexpress.service.TrackingService;
import vn.edu.ute.uteexpress.service.UserService;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Trang chi tiết vận đơn dùng chung cho cả bốn vai trò; quyền xem do ShipmentAccess quyết định. */
@Controller
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final TrackingService trackingService;
    private final ChatService chatService;
    private final UserService userService;
    private final FileStorageService storage;

    public ShipmentController(ShipmentService shipmentService, TrackingService trackingService,
                              ChatService chatService, UserService userService, FileStorageService storage) {
        this.shipmentService = shipmentService;
        this.trackingService = trackingService;
        this.chatService = chatService;
        this.userService = userService;
        this.storage = storage;
    }

    @GetMapping("/shipments/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("s", shipmentService.getAccessible(id, me));
        model.addAttribute("history", trackingService.history(id));
        model.addAttribute("messages", chatService.messages(id, me));
        if (me.hasRole(Role.MANAGER)) {
            model.addAttribute("shippers", userService.availableShippers(me.getBranchId()));
        }
        return "shipment/detail";
    }

    /** Ô tìm nhanh trên thanh đầu trang; máy quét mã vạch gõ mã rồi tự nhấn Enter. */
    @GetMapping("/shipments/find")
    public String find(@RequestParam String code, @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        try {
            return "redirect:/shipments/" + shipmentService.getAccessibleByCode(code, me).getId();
        } catch (NotFoundException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:" + me.getRole().getHomePath();
        }
    }

    @GetMapping("/shipments/{id}/label")
    public String label(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("s", shipmentService.getAccessible(id, me));
        return "shipment/label";
    }

    @GetMapping("/shipments/{id}/proof")
    public ResponseEntity<Resource> proof(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        Shipment s = shipmentService.getAccessible(id, me);
        if (s.getProofImage() == null) {
            throw new NotFoundException("Vận đơn chưa có ảnh xác nhận");
        }
        Resource image = storage.load(FileStorageService.PROOFS, s.getProofImage());
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(image).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .cacheControl(CacheControl.noStore())
                .body(image);
    }

    @PostMapping("/shipments/{id}/cancel")
    public String cancel(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        shipmentService.cancel(id, me);
        flash.addFlashAttribute("success", "Đã hủy đơn");
        return "redirect:/shipments/" + id;
    }
}
