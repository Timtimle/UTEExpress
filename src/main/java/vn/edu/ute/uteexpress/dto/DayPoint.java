package vn.edu.ute.uteexpress.dto;

/** Số liệu của một ngày trên biểu đồ. */
public class DayPoint {

    private final String label;
    private final long count;
    private final long revenue;

    public DayPoint(String label, long count, long revenue) {
        this.label = label;
        this.count = count;
        this.revenue = revenue;
    }

    public String getLabel() {
        return label;
    }

    public long getCount() {
        return count;
    }

    public long getRevenue() {
        return revenue;
    }
}
