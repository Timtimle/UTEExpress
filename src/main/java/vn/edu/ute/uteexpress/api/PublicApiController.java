package vn.edu.ute.uteexpress.api;

import vn.edu.ute.uteexpress.dto.FeeQuote;
import vn.edu.ute.uteexpress.dto.FeeRequest;
import vn.edu.ute.uteexpress.dto.TrackingView;
import vn.edu.ute.uteexpress.exception.NotFoundException;
import vn.edu.ute.uteexpress.service.AuthService;
import vn.edu.ute.uteexpress.service.CatalogService;
import vn.edu.ute.uteexpress.service.ShippingFeeService;
import vn.edu.ute.uteexpress.service.TrackingService;
import vn.edu.ute.uteexpress.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API không cần đăng nhập, cộng với đăng nhập lấy JWT. */
@RestController
@RequestMapping("/api/v1")
public class PublicApiController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final TrackingService trackingService;
    private final ShippingFeeService feeService;
    private final CatalogService catalog;

    public PublicApiController(AuthService authService, JwtService jwtService, TrackingService trackingService,
                               ShippingFeeService feeService, CatalogService catalog) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.trackingService = trackingService;
        this.feeService = feeService;
        this.catalog = catalog;
    }

    @PostMapping("/auth/login")
    public ApiModels.LoginResponse login(@Valid @RequestBody ApiModels.LoginRequest request) {
        AuthService.LoginResult result = authService.login(request.username(), request.password());
        return new ApiModels.LoginResponse(result.token(), "Bearer", jwtService.getLifetime().toSeconds(),
                ApiModels.UserInfo.of(result.user()));
    }

    @GetMapping("/public/track/{code}")
    public TrackingView track(@PathVariable String code) {
        return trackingService.track(code).orElseThrow(() -> new NotFoundException("Không tìm thấy vận đơn " + code));
    }

    /** Tính cước thử; trang chủ và form tạo đơn gọi API này mỗi khi người dùng đổi thông tin. */
    @PostMapping("/public/fee")
    public FeeQuote fee(@Valid @RequestBody FeeRequest request) {
        return feeService.quote(request);
    }

    @GetMapping("/public/provinces")
    public List<ApiModels.Option> provinces() {
        return catalog.provinces().stream().map(p -> new ApiModels.Option(p.getId(), p.getName())).toList();
    }

    @GetMapping("/public/packages")
    public List<ApiModels.Option> packages() {
        return catalog.activePackages().stream().map(p -> new ApiModels.Option(p.getId(), p.getName())).toList();
    }
}
