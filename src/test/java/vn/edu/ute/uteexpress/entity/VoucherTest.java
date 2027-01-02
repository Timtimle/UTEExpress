
package vn.edu.ute.uteexpress.entity;

import vn.edu.ute.uteexpress.enums.DiscountType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoucherTest {

    private static Voucher voucher(DiscountType type, long value, long max, long minFee) {
        Voucher v = new Voucher();
        v.setDiscountType(type);
        v.setDiscountValue(value);
        v.setMaxDiscount(max);
        v.setMinFee(minFee);
        v.setQuantity(1);
        v.setStartDate(LocalDate.of(2026, 12, 1));
        v.setEndDate(LocalDate.of(2026, 12, 31));
        return v;
    }

    @Test
    void percentDiscountIsCapped() {
        Voucher v = voucher(DiscountType.PERCENT, 20, 15_000, 0);
        assertEquals(10_000, v.discountFor(50_000));
        assertEquals(15_000, v.discountFor(200_000));
    }

    @Test
    void discountNeverExceedsFee() {
        assertEquals(8_000,
                voucher(DiscountType.AMOUNT, 10_000, 0, 0)
                        .discountFor(8_000));
    }

    @Test
    void feeBelowMinimumGetsNothing() {
        assertEquals(0,
                voucher(DiscountType.AMOUNT, 10_000, 0, 30_000)
                        .discountFor(29_999));
    }

    @Test
    void usableOnlyWithinDatesAndQuantity() {
        Voucher v = voucher(DiscountType.AMOUNT, 10_000, 0, 0);

        assertTrue(v.isUsable(LocalDate.of(2026, 12, 31)));
        assertFalse(v.isUsable(LocalDate.of(2027, 1, 1)));

        v.setUsedCount(1);
        assertFalse(v.isUsable(LocalDate.of(2026, 12, 31)));
    }

    // Test 1: Voucher chưa tới ngày bắt đầu thì không sử dụng được
    @Test
    void notUsableBeforeStartDate() {
        Voucher v = voucher(DiscountType.AMOUNT, 10_000, 0, 0);

        assertFalse(v.isUsable(LocalDate.of(2026, 11, 30)));
    }

    // Test 2: Voucher bị tắt thì không sử dụng được
    @Test
    void inactiveVoucherIsNotUsable() {
        Voucher v = voucher(DiscountType.AMOUNT, 10_000, 0, 0);
        v.setActive(false);

        assertFalse(v.isUsable(LocalDate.of(2026, 12, 15)));
    }
}
