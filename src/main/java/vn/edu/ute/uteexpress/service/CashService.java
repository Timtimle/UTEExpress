package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.dto.PersonAmount;
import vn.edu.ute.uteexpress.entity.CashCollection;
import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.entity.User;
import vn.edu.ute.uteexpress.enums.CashStatus;
import vn.edu.ute.uteexpress.enums.CashType;
import vn.edu.ute.uteexpress.enums.CodStatus;
import vn.edu.ute.uteexpress.exception.BusinessException;
import vn.edu.ute.uteexpress.repository.CashCollectionRepository;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.UserRepository;
import vn.edu.ute.uteexpress.security.UserPrincipal;
import vn.edu.ute.uteexpress.util.ViewUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dòng tiền mặt: shipper thu của khách, nộp về bưu cục giao, sau đó bưu cục gửi trả COD cho người gửi.
 */
@Service
public class CashService {

    private final CashCollectionRepository cashRepository;
    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public CashService(CashCollectionRepository cashRepository, ShipmentRepository shipmentRepository,
                       UserRepository userRepository, NotificationService notificationService) {
        this.cashRepository = cashRepository;
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // ----- Shipper -----

    @Transactional(readOnly = true)
    public List<CashCollection> heldBy(Long shipperId) {
        return cashRepository.findByShipperIdAndStatusOrderByIdAsc(shipperId, CashStatus.HELD);
    }

    @Transactional(readOnly = true)
    public Page<CashCollection> submittedBy(Long shipperId, int page, int size) {
        return cashRepository.findByShipperIdAndStatusOrderBySubmittedAtDesc(shipperId, CashStatus.SUBMITTED,
                PageRequest.of(Math.max(page, 0), size));
    }

    @Transactional(readOnly = true)
    public long totalHeld(Long shipperId) {
        return cashRepository.sumHeld(shipperId);
    }

    // ----- Bưu cục -----

    @Transactional(readOnly = true)
    public List<PersonAmount> heldInBranch(Long branchId) {
        List<PersonAmount> result = new ArrayList<>();
        for (Object[] row : cashRepository.sumHeldByShipper(branchId)) {
            User shipper = userRepository.findById((Long) row[0]).orElseThrow();
            result.add(new PersonAmount(shipper, (Long) row[1], (Long) row[2]));
        }
        return result;
    }

    /** Xác nhận shipper đã nộp toàn bộ tiền đang giữ. */
    @Transactional
    public long receiveFrom(Long shipperId, UserPrincipal principal) {
        User manager = userRepository.findById(principal.getId()).orElseThrow();
        List<CashCollection> held = cashRepository.findByShipperIdAndBranchIdAndStatus(
                shipperId, principal.getBranchId(), CashStatus.HELD);
        if (held.isEmpty()) {
            throw new BusinessException("Nhân viên này không còn giữ khoản tiền nào");
        }
        long total = 0;
        LocalDateTime now = LocalDateTime.now();
        for (CashCollection cash : held) {
            cash.setStatus(CashStatus.SUBMITTED);
            cash.setSubmittedAt(now);
            cash.setReceivedBy(manager);
            total += cash.getAmount();
            if (cash.getType() == CashType.COD) {
                cash.getShipment().setCodStatus(CodStatus.SUBMITTED);
            }
        }
        notificationService.send(held.get(0).getShipper(), "Bưu cục đã nhận tiền",
                "Đã nhận đủ " + ViewUtils.money(total) + " cho " + held.size() + " khoản", "/shipper/cash");
        return total;
    }

    /** COD đã về bưu cục và cần trả cho khách gửi hàng tại đây, gom theo khách. */
    @Transactional(readOnly = true)
    public Collection<PersonAmount> codPayables(Long branchId) {
        Map<Long, PersonAmount> bySender = new LinkedHashMap<>();
        for (Shipment s : shipmentRepository.findByOriginBranchIdAndCodStatusOrderBySenderIdAscIdAsc(branchId, CodStatus.SUBMITTED)) {
            bySender.computeIfAbsent(s.getSender().getId(), id -> new PersonAmount(s.getSender(), 0, 0))
                    .add(s.getCodAmount());
        }
        return bySender.values();
    }

    @Transactional
    public long payCod(Long senderId, UserPrincipal principal) {
        List<Shipment> shipments = shipmentRepository.findByOriginBranchIdAndSenderIdAndCodStatus(
                principal.getBranchId(), senderId, CodStatus.SUBMITTED);
        if (shipments.isEmpty()) {
            throw new BusinessException("Không còn khoản COD nào cần trả cho khách này");
        }
        long total = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Shipment s : shipments) {
            s.setCodStatus(CodStatus.PAID);
            s.setCodPaidAt(now);
            total += s.getCodAmount();
        }
        notificationService.send(shipments.get(0).getSender(), "Đã trả tiền thu hộ",
                "Bưu cục đã trả " + ViewUtils.money(total) + " cho " + shipments.size() + " vận đơn", "/customer/cod");
        return total;
    }

    // ----- Khách hàng -----

    /** COD đã thu của người nhận nhưng chưa về tay người gửi. */
    @Transactional(readOnly = true)
    public long codOnTheWay(Long senderId) {
        return shipmentRepository.sumCodForSender(senderId, EnumSet.of(CodStatus.COLLECTED, CodStatus.SUBMITTED));
    }

    @Transactional(readOnly = true)
    public long codWaiting(Long senderId) {
        return shipmentRepository.sumCodForSender(senderId, EnumSet.of(CodStatus.WAITING));
    }

    @Transactional(readOnly = true)
    public long codPaid(Long senderId) {
        return shipmentRepository.sumCodForSender(senderId, EnumSet.of(CodStatus.PAID));
    }
}
