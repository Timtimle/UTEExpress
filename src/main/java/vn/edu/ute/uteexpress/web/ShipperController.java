package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.repository.ShipmentSpecs;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.CashService;
import vn.edu.ute.uteexpress.service.DeliveryService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Khu vực của nhân viên giao nhận, thiết kế cho màn hình điện thoại. */
@Controller
@RequestMapping("/shipper")
public class ShipperController {

    private final DeliveryService deliveryService;
    private final CashService cashService;
    private final ShipmentService shipmentService;

    public ShipperController(DeliveryService deliveryService, CashService cashService, ShipmentService shipmentService) {
        this.deliveryService = deliveryService;
        this.cashService = cashService;
        this.shipmentService = shipmentService;
    }

    @GetMapping
    public String home() {
        return "redirect:/shipper/tasks";
    }

    @GetMapping("/tasks")
    public String tasks(@RequestParam(defaultValue = "delivery") String tab,
                        @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("tab", "pickup".equals(tab) ? "pickup" : "delivery");
        model.addAttribute("pickups", deliveryService.pickups(me.getId()));
        model.addAttribute("deliveries", deliveryService.deliveries(me.getId()));
        model.addAttribute("deliveredToday", deliveryService.deliveredToday(me.getId()));
        model.addAttribute("cashHeld", cashService.totalHeld(me.getId()));
        return "shipper/tasks";
    }

    @GetMapping("/history")
    public String history(@ModelAttribute("filter") ShipmentFilter filter, BindingResult ignored,
                          @RequestParam(defaultValue = "0") int page,
                          @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("result", shipmentService.search(ShipmentSpecs.handledBy(me.getId()), filter, page, 15));
        model.addAttribute("statuses", ShipmentStatus.values());
        return "shipper/history";
    }

    @GetMapping("/cash")
    public String cash(@RequestParam(defaultValue = "0") int page,
                       @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("held", cashService.heldBy(me.getId()));
        model.addAttribute("total", cashService.totalHeld(me.getId()));
        model.addAttribute("result", cashService.submittedBy(me.getId(), page, 15));
        return "shipper/cash";
    }

    @PostMapping("/shipments/{id}/pickup")
    public String pickup(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me,
                         HttpServletRequest request, RedirectAttributes flash) {
        deliveryService.confirmPickup(id, me);
        return done("Đã lấy hàng, hãy mang về bưu cục để nhập kho", request, flash);
    }

    @PostMapping("/shipments/{id}/pickup-failed")
    public String pickupFailed(@PathVariable Long id, @RequestParam String reason,
                               @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        deliveryService.failPickup(id, reason, me);
        flash.addFlashAttribute("success", "Đã báo bưu cục phân công lại");
        return "redirect:/shipper/tasks?tab=pickup";
    }

    @PostMapping("/shipments/{id}/start")
    public String start(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me,
                        HttpServletRequest request, RedirectAttributes flash) {
        deliveryService.startDelivery(id, me);
        return done("Bắt đầu giao, người gửi đã nhận được thông báo", request, flash);
    }

    @PostMapping("/shipments/{id}/complete")
    public String complete(@PathVariable Long id, @RequestParam(required = false) MultipartFile proof,
                           @AuthenticationPrincipal UserPrincipal me, HttpServletRequest request, RedirectAttributes flash) {
        deliveryService.complete(id, proof, me);
        return done("Đã giao thành công", request, flash);
    }

    @PostMapping("/shipments/{id}/fail")
    public String fail(@PathVariable Long id, @RequestParam String reason, @AuthenticationPrincipal UserPrincipal me,
                       HttpServletRequest request, RedirectAttributes flash) {
        deliveryService.fail(id, reason, me);
        return done("Đã ghi nhận, hãy mang hàng về bưu cục", request, flash);
    }

    private static String done(String message, HttpServletRequest request, RedirectAttributes flash) {
        flash.addFlashAttribute("success", message);
        return "redirect:" + BackLink.of(request, "/shipper/tasks");
    }
}
