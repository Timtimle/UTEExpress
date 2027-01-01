package vn.edu.ute.uteexpress.dto;

/** Doanh thu cước của một bưu cục trong kỳ. */
public class BranchStat {

    private final String name;
    private final long count;
    private final long revenue;

    public BranchStat(String name, long count, long revenue) {
        this.name = name;
        this.count = count;
        this.revenue = revenue;
    }

    public String getName() {
        return name;
    }

    public long getCount() {
        return count;
    }

    public long getRevenue() {
        return revenue;
    }
}
