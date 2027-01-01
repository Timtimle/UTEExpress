package vn.edu.ute.uteexpress.security;

import vn.edu.ute.uteexpress.entity.Branch;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Quy tắc duy nhất trả lời câu hỏi: người này có được xem vận đơn này không? */
@Component
public class ShipmentAccess {

    private final ShipmentRepository shipmentRepository;

    public ShipmentAccess(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public boolean canView(UserPrincipal user, Shipment shipment) {
        if (user == null) {
            return false;
        }
        return switch (user.getRole()) {
            case ADMIN -> true;
            case CUSTOMER -> isUser(shipment.getSender(), user);
            case SHIPPER -> isUser(shipment.getPickupShipper(), user) || isUser(shipment.getDeliveryShipper(), user);
            case MANAGER -> isBranch(shipment.getOriginBranch(), user)
                    || isBranch(shipment.getDestinationBranch(), user)
                    || isBranch(shipment.getCurrentBranch(), user);
        };
    }

    @Transactional(readOnly = true)
    public boolean canView(UserPrincipal user, Long shipmentId) {
        return shipmentRepository.findById(shipmentId).map(s -> canView(user, s)).orElse(false);
    }

    private boolean isUser(User candidate, UserPrincipal user) {
        return candidate != null && candidate.getId().equals(user.getId());
    }

    private boolean isBranch(Branch candidate, UserPrincipal user) {
        return candidate != null && candidate.getId().equals(user.getBranchId());
    }
}
