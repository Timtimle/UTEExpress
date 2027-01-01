package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.dto.TripForm;
import vn.edu.ute.uteexpress.dto.UserForm;
import vn.edu.ute.uteexpress.entity.Trip;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.CashService;
import vn.edu.ute.uteexpress.service.CatalogService;
import vn.edu.ute.uteexpress.service.OperationsService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import vn.edu.ute.uteexpress.service.StatsService;
import vn.edu.ute.uteexpress.service.TripService;
import vn.edu.ute.uteexpress.service.UserService;
import vn.edu.ute.uteexpress.util.ViewUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Khu vực của quản lý bưu cục. */
@Controller
@RequestMapping("/manager")
public class ManagerController {

    private static final int PAGE_SIZE = 20;

    private final ShipmentService shipmentService;
    private final OperationsService operations;
    private final TripService tripService;
    private final CashService cashService;
    private final UserService userService;
    private final CatalogService catalog;
    private final StatsService stats;

    public ManagerController(ShipmentService shipmentService, OperationsService operations, TripService tripService,
                             CashService cashService, UserService userService, CatalogService catalog, StatsService stats) {
        this.shipmentService = shipmentService;
        this.operations = operations;
        this.tripService = tripService;
        this.cashService = cashService;
        this.userService = userService;
        this.catalog = catalog;
        this.stats = stats;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserPrincipal me, Model model) {
        Long branchId = requireBranch(me);
        model.addAttribute("tabs", ManagerTab.values());
        model.addAttribute("tabCounts", tabCounts(branchId));
        model.addAttribute("incomingTrips", tripService.countIncoming(branchId));
        model.addAttribute("series", stats.dailyForBranch(14, branchId));
        model.addAttribute("held", cashService.heldInBranch(branchId));
        return "manager/dashboard";
    }

    // ----- Điều phối vận đơn -----

    @GetMapping("/shipments")
    public String shipments(@RequestParam(defaultValue = "PICKUP") ManagerTab tab,
                            @ModelAttribute("filter") ShipmentFilter filter, BindingResult ignored,
                            @RequestParam(defaultValue = "0") int page,
                            @AuthenticationPrincipal UserPrincipal me, Model model) {
        Long branchId = requireBranch(me);
        model.addAttribute("tab", tab);
        model.addAttribute("tabs", ManagerTab.values());
        model.addAttribute("tabCounts", tabCounts(branchId));
        model.addAttribute("result", shipmentService.search(tab.scope(branchId), filter, page, PAGE_SIZE));
        model.addAttribute("shippers", userService.availableShippers(branchId));
        model.addAttribute("statuses", ShipmentStatus.values());
        return "manager/shipments";
    }

    @PostMapping("/shipments/assign-pickup")
    public String assignPickup(@RequestParam(required = false) List<Long> ids, @RequestParam(required = false) Long shipperId,
                               @AuthenticationPrincipal UserPrincipal me, HttpServletRequest request, RedirectAttributes flash) {
        int count = operations.assignPickup(ids, shipperId, me);
        return done("Đã phân công lấy " + count + " đơn", request, flash);
    }

    @PostMapping("/shipments/receive")
    public String receive(@RequestParam(required = false) List<Long> ids,
                          @AuthenticationPrincipal UserPrincipal me, HttpServletRequest request, RedirectAttributes flash) {
        int count = operations.receive(ids, me);
        return done("Đã nhập kho " + count + " kiện", request, flash);
    }

    @PostMapping("/shipments/assign-delivery")
    public String assignDelivery(@RequestParam(required = false) List<Long> ids, @RequestParam(required = false) Long shipperId,
                                 @AuthenticationPrincipal UserPrincipal me, HttpServletRequest request, RedirectAttributes flash) {
        int count = operations.assignDelivery(ids, shipperId, me);
        return done("Đã phân công giao " + count + " đơn", request, flash);
    }

    @PostMapping("/shipments/{id}/return")
    public String startReturn(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me,
                              HttpServletRequest request, RedirectAttributes flash) {
        operations.startReturn(id, me);
        return done("Đã chuyển hoàn vận đơn", request, flash);
    }

    @PostMapping("/shipments/{id}/complete-return")
    public String completeReturn(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me,
                                 HttpServletRequest request, RedirectAttributes flash) {
        operations.completeReturn(id, me);
        return done("Đã trả hàng cho người gửi", request, flash);
    }

    // ----- Trung chuyển -----

    @GetMapping("/trips")
    public String trips(@RequestParam(defaultValue = "0") int page,
                        @AuthenticationPrincipal UserPrincipal me, Model model) {
        Long branchId = requireBranch(me);
        Page<Trip> result = tripService.list(branchId, page, PAGE_SIZE);
        model.addAttribute("result", result);
        model.addAttribute("shipmentCounts", tripService.shipmentCounts(result.getContent()));
        model.addAttribute("readyCount", tripService.readyToTransfer(branchId).size());
        return "manager/trips";
    }

    @GetMapping("/trips/new")
    public String newTrip(@ModelAttribute("form") TripForm form, BindingResult ignored,
                          @AuthenticationPrincipal UserPrincipal me, Model model) {
        return tripFormView(me, model);
    }

    @PostMapping("/trips")
    public String depart(@Valid @ModelAttribute("form") TripForm form, BindingResult result,
                         @AuthenticationPrincipal UserPrincipal me, Model model, RedirectAttributes flash) {
        requireBranch(me);
        if (!result.hasErrors()) {
            try {
                Trip trip = tripService.depart(form, me);
                flash.addFlashAttribute("success", "Chuyến " + trip.getCode() + " đã xuất bến");
                return "redirect:/manager/trips/" + trip.getId();
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        return tripFormView(me, model);
    }

    @GetMapping("/trips/{id}")
    public String trip(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("trip", tripService.get(id, me));
        return "manager/trip-detail";
    }

    @PostMapping("/trips/{id}/arrive")
    public String arrive(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        Trip trip = tripService.arrive(id, me);
        flash.addFlashAttribute("success", "Đã nhập kho toàn bộ hàng của chuyến " + trip.getCode());
        return "redirect:/manager/trips/" + id;
    }

    // ----- Nhân viên giao nhận -----

    @GetMapping("/shippers")
    public String shippers(@AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("shippers", userService.shippers(requireBranch(me)));
        return "manager/shippers";
    }

    @GetMapping({"/shippers/new", "/shippers/{id}"})
    public String shipperForm(@PathVariable(required = false) Long id,
                              @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("form", id == null ? new UserForm()
                : UserForm.of(userService.shipperOfBranch(id, requireBranch(me))));
        return "manager/shipper-form";
    }

    @PostMapping("/shippers")
    public String saveShipper(@Valid @ModelAttribute("form") UserForm form, BindingResult result,
                              @AuthenticationPrincipal UserPrincipal me, Model model, RedirectAttributes flash) {
        requireBranch(me);
        Map<String, String> errors = FormErrors.of(result);
        errors.remove("role");   // vai trò do hệ thống gán, không nhập trên form này
        if (errors.isEmpty()) {
            try {
                User shipper = userService.saveShipper(form, me);
                flash.addFlashAttribute("success", "Đã lưu nhân viên " + shipper.getFullName());
                return "redirect:/manager/shippers";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", errors);
        return "manager/shipper-form";
    }

    @PostMapping("/shippers/{id}/lock")
    public String lockShipper(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        userService.shipperOfBranch(id, requireBranch(me));
        User shipper = userService.toggleLock(id, me);
        flash.addFlashAttribute("success", (shipper.isLocked() ? "Đã khóa " : "Đã mở khóa ") + shipper.getFullName());
        return "redirect:/manager/shippers";
    }

    // ----- Đối soát tiền -----

    @GetMapping("/cash")
    public String cash(@AuthenticationPrincipal UserPrincipal me, Model model) {
        Long branchId = requireBranch(me);
        model.addAttribute("held", cashService.heldInBranch(branchId));
        model.addAttribute("payables", cashService.codPayables(branchId));
        return "manager/cash";
    }

    @PostMapping("/cash/receive")
    public String receiveCash(@RequestParam Long shipperId, @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        long total = cashService.receiveFrom(shipperId, me);
        flash.addFlashAttribute("success", "Đã nhận " + ViewUtils.money(total));
        return "redirect:/manager/cash";
    }

    @PostMapping("/cash/pay-cod")
    public String payCod(@RequestParam Long senderId, @AuthenticationPrincipal UserPrincipal me, RedirectAttributes flash) {
        long total = cashService.payCod(senderId, me);
        flash.addFlashAttribute("success", "Đã ghi nhận trả COD " + ViewUtils.money(total));
        return "redirect:/manager/cash";
    }

    private String tripFormView(UserPrincipal me, Model model) {
        Long branchId = requireBranch(me);
        model.addAttribute("ready", tripService.readyToTransfer(branchId));
        model.addAttribute("branches", catalog.activeBranches().stream().filter(b -> !b.getId().equals(branchId)).toList());
        return "manager/trip-form";
    }

    private Map<String, Long> tabCounts(Long branchId) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ManagerTab tab : ManagerTab.values()) {
            counts.put(tab.name(), shipmentService.count(tab.scope(branchId)));
        }
        return counts;
    }

    private static Long requireBranch(UserPrincipal me) {
        if (me.getBranchId() == null) {
            throw new BusinessException("Tài khoản chưa được gán bưu cục, hãy liên hệ quản trị viên");
        }
        return me.getBranchId();
    }

    private static String done(String message, HttpServletRequest request, RedirectAttributes flash) {
        flash.addFlashAttribute("success", message);
        return "redirect:" + BackLink.of(request, "/manager/shipments");
    }
}
