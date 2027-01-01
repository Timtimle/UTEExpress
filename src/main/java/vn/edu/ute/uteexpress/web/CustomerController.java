package vn.edu.ute.uteexpress.web;

import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.dto.ShipmentForm;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.enums.FeePayer;
import vn.edu.ute.uteexpress.enums.GoodsType;
import vn.edu.ute.uteexpress.enums.ShipmentStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.ShipmentSpecs;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.CashService;
import vn.edu.ute.uteexpress.service.CatalogService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import vn.edu.ute.uteexpress.service.StatsService;
import vn.edu.ute.uteexpress.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private static final int PAGE_SIZE = 10;

    private final ShipmentService shipmentService;
    private final CatalogService catalog;
    private final StatsService stats;
    private final CashService cashService;
    private final UserService userService;

    public CustomerController(ShipmentService shipmentService, CatalogService catalog, StatsService stats,
                              CashService cashService, UserService userService) {
        this.shipmentService = shipmentService;
        this.catalog = catalog;
        this.stats = stats;
        this.cashService = cashService;
        this.userService = userService;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("counts", stats.statusCountsForSender(me.getId()));
        model.addAttribute("codOnTheWay", cashService.codOnTheWay(me.getId()));
        model.addAttribute("codWaiting", cashService.codWaiting(me.getId()));
        model.addAttribute("recent", shipmentService.search(
                ShipmentSpecs.sentBy(me.getId()), new ShipmentFilter(), 0, 6).getContent());
        return "customer/dashboard";
    }

    @GetMapping("/shipments")
    public String shipments(@ModelAttribute("filter") ShipmentFilter filter, BindingResult ignored,
                            @RequestParam(defaultValue = "0") int page,
                            @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("result", shipmentService.search(ShipmentSpecs.sentBy(me.getId()), filter, page, PAGE_SIZE));
        model.addAttribute("statuses", ShipmentStatus.values());
        return "customer/shipments";
    }

    /** Form tạo đơn; ?copy=ID điền sẵn thông tin từ một đơn cũ. */
    @GetMapping("/shipments/new")
    public String newShipment(@RequestParam(required = false) Long copy,
                              @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("form", copy == null ? blankForm(me)
                : ShipmentForm.copyOf(shipmentService.getAccessible(copy, me)));
        return formView(model);
    }

    @PostMapping("/shipments")
    public String create(@Valid @ModelAttribute("form") ShipmentForm form, BindingResult result,
                         @AuthenticationPrincipal UserPrincipal me, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Shipment s = shipmentService.create(form, me);
                flash.addFlashAttribute("success", "Đã tạo vận đơn " + s.getTrackingCode());
                return "redirect:/shipments/" + s.getId();
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("errors", FormErrors.of(result));
        return formView(model);
    }

    @GetMapping("/cod")
    public String cod(@ModelAttribute("filter") ShipmentFilter filter, BindingResult ignored,
                      @RequestParam(defaultValue = "0") int page,
                      @AuthenticationPrincipal UserPrincipal me, Model model) {
        model.addAttribute("result", shipmentService.search(
                ShipmentSpecs.sentBy(me.getId()).and(ShipmentSpecs.hasCod()), filter, page, PAGE_SIZE));
        model.addAttribute("codWaiting", cashService.codWaiting(me.getId()));
        model.addAttribute("codOnTheWay", cashService.codOnTheWay(me.getId()));
        model.addAttribute("codPaid", cashService.codPaid(me.getId()));
        model.addAttribute("codStatuses", CodStatus.values());
        return "customer/cod";
    }

    private ShipmentForm blankForm(UserPrincipal me) {
        User user = userService.get(me.getId());
        ShipmentForm form = new ShipmentForm();
        form.setSenderName(user.getFullName());
        form.setSenderPhone(user.getPhone());
        form.setSenderAddress(user.getAddress());
        form.setSenderProvinceId(user.getProvince() == null ? null : user.getProvince().getId());
        return form;
    }

    private String formView(Model model) {
        model.addAttribute("provinces", catalog.provinces());
        model.addAttribute("packages", catalog.activePackages());
        model.addAttribute("goodsTypes", GoodsType.values());
        model.addAttribute("feePayers", FeePayer.values());
        return "customer/shipment-form";
    }
}
