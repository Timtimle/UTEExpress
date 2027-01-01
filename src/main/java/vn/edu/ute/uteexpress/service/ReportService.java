package vn.edu.ute.uteexpress.service;

import vn.edu.ute.uteexpress.entity.Shipment;
import vn.edu.ute.uteexpress.util.ViewUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/** Xuất danh sách vận đơn ra CSV mở được bằng Excel. */
@Service
public class ReportService {

    private static final String HEADER = "Mã vận đơn,Ngày tạo,Người gửi,Người nhận,SĐT nhận,Tỉnh gửi,Tỉnh nhận,"
            + "Gói dịch vụ,Khối lượng (g),Tổng cước,COD,Tình trạng COD,Trạng thái\r\n";

    public String shipmentsCsv(List<Shipment> shipments) {
        StringBuilder csv = new StringBuilder("\uFEFF").append(HEADER);
        for (Shipment s : shipments) {
            csv.append(String.join(",",
                    cell(s.getTrackingCode()), cell(ViewUtils.dt(s.getCreatedAt())),
                    cell(s.getSenderName()), cell(s.getReceiverName()), cell(s.getReceiverPhone()),
                    cell(s.getSenderProvince().getName()), cell(s.getReceiverProvince().getName()),
                    cell(s.getServicePackage().getName()), String.valueOf(s.getWeight()),
                    String.valueOf(s.getTotalFee()), String.valueOf(s.getCodAmount()),
                    cell(s.getCodStatus().getLabel()), cell(s.getStatus().getLabel()))).append("\r\n");
        }
        return csv.toString();
    }

    /** Bọc ngoặc kép; thêm dấu nháy đơn trước ký tự mà Excel hiểu là công thức. */
    static String cell(String value) {
        if (value == null) {
            return "";
        }
        String safe = !value.isEmpty() && "=+-@".indexOf(value.charAt(0)) >= 0 ? "'" + value : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
