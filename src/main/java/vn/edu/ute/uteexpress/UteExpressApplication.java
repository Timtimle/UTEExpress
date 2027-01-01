package vn.edu.ute.uteexpress;

import vn.edu.ute.uteexpress.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class UteExpressApplication extends SpringBootServletInitializer {

    /** Dùng khi triển khai file WAR lên Tomcat bên ngoài. */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(UteExpressApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(UteExpressApplication.class, args);
    }
}
