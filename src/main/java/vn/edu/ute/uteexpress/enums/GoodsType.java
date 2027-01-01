package vn.edu.ute.uteexpress.enums;

/** Loại hàng hóa. */
public enum GoodsType {
    DOCUMENT("Tài liệu, giấy tờ"),
    FASHION("Quần áo, giày dép"),
    ELECTRONICS("Điện tử, linh kiện"),
    COSMETICS("Mỹ phẩm"),
    FOOD("Thực phẩm khô"),
    FRAGILE("Hàng dễ vỡ"),
    OTHER("Hàng khác");

    private final String label;

    GoodsType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
