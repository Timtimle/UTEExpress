package vn.edu.ute.uteexpress;

import vn.edu.ute.uteexpress.dto.ShipmentFilter;
import vn.edu.ute.uteexpress.repository.ShipmentRepository;
import vn.edu.ute.uteexpress.repository.ShipmentSpecs;
import vn.edu.ute.uteexpress.service.CashService;
import vn.edu.ute.uteexpress.service.ShipmentService;
import vn.edu.ute.uteexpress.service.StatsService;
import vn.edu.ute.uteexpress.service.TripService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Khởi động toàn bộ ứng dụng với H2 và dữ liệu mẫu, rồi thử các truy vấn thống kê và lớp bảo mật. */
@SpringBootTest(properties = "app.upload-dir=target/test-uploads")
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class ApplicationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ShipmentRepository shipmentRepository;
    @Autowired
    private ShipmentService shipmentService;
    @Autowired
    private StatsService stats;
    @Autowired
    private TripService tripService;
    @Autowired
    private CashService cashService;

    @Test
    void demoDataAndStatisticsWork() {
        long total = shipmentRepository.count();
        assertTrue(total > 0);
        assertEquals(total, stats.statusCounts().get("ALL"));
        assertEquals(30, stats.daily(30).size());
        assertEquals(14, stats.dailyForBranch(14, 1L).size());
        assertFalse(stats.topBranches(30, 5).isEmpty());
        assertFalse(tripService.readyToTransfer(1L).isEmpty());
        assertFalse(cashService.heldInBranch(1L).isEmpty());
    }

    @Test
    void searchMatchesReceiverName() {
        ShipmentFilter filter = new ShipmentFilter();
        filter.setKeyword("tuấn");
        shipmentService.search(ShipmentSpecs.relatedTo(1L), filter, 0, 50).getContent()
                .forEach(s -> assertTrue(s.getReceiverName().contains("Tuấn")));
    }

    @Test
    void guestsAreSentToLogin() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/customer")).andExpect(redirectedUrl("/login?next=%2Fcustomer"));
        mvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginSetsHttpOnlyJwtCookie() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", "khach1").param("password", "123456"))
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(cookie().exists("UTE_TOKEN"))
                .andExpect(cookie().httpOnly("UTE_TOKEN", true));
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/login").param("username", "khach1").param("password", "123456"))
                .andExpect(status().isForbidden());
    }
}
