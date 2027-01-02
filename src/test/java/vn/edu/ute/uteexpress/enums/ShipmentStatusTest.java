package vn.edu.ute.uteexpress.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShipmentStatusTest {

    @Test
    void happyPathIsAllowed() {
        ShipmentStatus[] path = {ShipmentStatus.PENDING, ShipmentStatus.PICKUP_ASSIGNED, ShipmentStatus.PICKED_UP,
                ShipmentStatus.IN_WAREHOUSE, ShipmentStatus.IN_TRANSIT, ShipmentStatus.IN_WAREHOUSE,
                ShipmentStatus.DELIVERY_ASSIGNED, ShipmentStatus.OUT_FOR_DELIVERY, ShipmentStatus.DELIVERED};
        for (int i = 0; i < path.length - 1; i++) {
            assertTrue(path[i].canTransitionTo(path[i + 1]), path[i] + " -> " + path[i + 1]);
        }
    }

    @Test
    void stepsCannotBeSkipped() {
        assertFalse(ShipmentStatus.PENDING.canTransitionTo(ShipmentStatus.DELIVERED));
        assertFalse(ShipmentStatus.PICKED_UP.canTransitionTo(ShipmentStatus.CANCELLED));
        assertFalse(ShipmentStatus.IN_TRANSIT.canTransitionTo(ShipmentStatus.OUT_FOR_DELIVERY));
    }

    @Test
    void finishedStatusesHaveNoNextStep() {
        assertTrue(ShipmentStatus.DELIVERED.isFinished());
        assertTrue(ShipmentStatus.RETURNED.isFinished());
        assertTrue(ShipmentStatus.CANCELLED.isFinished());
        assertFalse(ShipmentStatus.DELIVERY_FAILED.isFinished());
    }
        @Test
    void failedDeliveryCanBeReturned() {
        assertTrue(ShipmentStatus.OUT_FOR_DELIVERY.canTransitionTo(ShipmentStatus.DELIVERY_FAILED));
        assertTrue(ShipmentStatus.DELIVERY_FAILED.canTransitionTo(ShipmentStatus.RETURNING));
        assertTrue(ShipmentStatus.RETURNING.canTransitionTo(ShipmentStatus.RETURNED));
    }

    @Test
    void failedDeliveryCanBeReassigned() {
        assertTrue(ShipmentStatus.DELIVERY_FAILED.canTransitionTo(ShipmentStatus.DELIVERY_ASSIGNED));
    }
}
