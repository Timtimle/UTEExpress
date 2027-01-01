package vn.edu.ute.uteexpress.config;

import vn.edu.ute.uteexpress.service.FileStorageService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableAsync
public class WebMvcConfig implements WebMvcConfigurer {

    private final FileStorageService storage;

    public WebMvcConfig(FileStorageService storage) {
        this.storage = storage;
    }

    /** Chỉ ảnh đại diện được mở công khai. Ảnh xác nhận giao hàng đi qua controller có kiểm tra quyền. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/avatars/**")
                .addResourceLocations(storage.locationOf(FileStorageService.AVATARS));
    }

    /** Luồng riêng để gửi email, tránh bắt người dùng chờ máy chủ SMTP. */
    @Bean
    public ThreadPoolTaskExecutor mailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("mail-");
        return executor;
    }
}
