package vn.edu.ute.uteexpress.api;

import vn.edu.ute.uteexpress.api.ApiModels.ReasonRequest;
import vn.edu.ute.uteexpress.api.ApiModels.ShipmentInfo;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.service.DeliveryService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/** API cho ứng dụng di động của shipper; chỉ vai trò SHIPPER gọi được (xem SecurityConfig). */
@RestController
@RequestMapping("/api/v1/shipper")
public class ShipperApiController {

    private final DeliveryService deliveryService;
    private final ShipmentService shipmentService;

    public ShipperApiController(DeliveryService deliveryService, ShipmentService shipmentService) {
        this.deliveryService = deliveryService;
        this.shipmentService = shipmentService;
    }

    @GetMapping("/tasks")
    public Map<String, List<ShipmentInfo>> tasks(@AuthenticationPrincipal UserPrincipal me) {
        return Map.of(
                "pickups", deliveryService.pickups(me.getId()).stream().map(ShipmentInfo::of).toList(),
                "deliveries", deliveryService.deliveries(me.getId()).stream().map(ShipmentInfo::of).toList());
    }

    @PostMapping("/shipments/{id}/pickup")
    public ShipmentInfo pickup(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        deliveryService.confirmPickup(id, me);
        return current(id, me);
    }

    @PostMapping("/shipments/{id}/start")
    public ShipmentInfo start(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        deliveryService.startDelivery(id, me);
        return current(id, me);
    }

    @PostMapping("/shipments/{id}/complete")
    public ShipmentInfo complete(@PathVariable Long id, @RequestParam(required = false) MultipartFile proof,
                                 @AuthenticationPrincipal UserPrincipal me) {
        deliveryService.complete(id, proof, me);
        return current(id, me);
    }

    @PostMapping("/shipments/{id}/fail")
    public ShipmentInfo fail(@PathVariable Long id, @Valid @RequestBody ReasonRequest request,
                             @AuthenticationPrincipal UserPrincipal me) {
        deliveryService.fail(id, request.reason(), me);
        return current(id, me);
    }

    private ShipmentInfo current(Long id, UserPrincipal me) {
        return ShipmentInfo.of(shipmentService.getAccessible(id, me));
    }
}
