package vn.edu.ute.uteexpress.dto;

import vn.edu.ute.uteexpress.entity.User;

/** Tổng tiền gom theo người: shipper đang giữ, hoặc khách sẽ được trả COD. */
public class PersonAmount {

    private final User person;
    private long count;
    private long amount;

    public PersonAmount(User person, long count, long amount) {
        this.person = person;
        this.count = count;
        this.amount = amount;
    }

    public void add(long value) {
        count++;
        amount += value;
    }

    public User getPerson() {
        return person;
    }

    public long getCount() {
        return count;
    }

    public long getAmount() {
        return amount;
    }
}
