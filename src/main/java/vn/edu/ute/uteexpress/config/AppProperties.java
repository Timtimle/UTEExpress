package vn.edu.ute.uteexpress.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Các thiết lập riêng của ứng dụng, khai báo dưới khóa "app" trong application.yml. */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String baseUrl = "http://localhost:8080";
    private String uploadDir = "uploads";
    private boolean seedDemo = true;
    private String mailFrom = "no-reply@uteexpress.vn";
    private final Jwt jwt = new Jwt();
    private final Otp otp = new Otp();
    private final Fee fee = new Fee();

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public boolean isSeedDemo() {
        return seedDemo;
    }

    public void setSeedDemo(boolean seedDemo) {
        this.seedDemo = seedDemo;
    }

    public String getMailFrom() {
        return mailFrom;
    }

    public void setMailFrom(String mailFrom) {
        this.mailFrom = mailFrom;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public Otp getOtp() {
        return otp;
    }

    public Fee getFee() {
        return fee;
    }

    public static class Jwt {
        /** Khóa ký HS256, tối thiểu 32 ký tự. */
        private String secret;
        private long expirationMinutes = 480;
        private String cookieName = "UTE_TOKEN";
        /** Đặt true khi chạy HTTPS. */
        private boolean cookieSecure;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMinutes() {
            return expirationMinutes;
        }

        public void setExpirationMinutes(long expirationMinutes) {
            this.expirationMinutes = expirationMinutes;
        }

        public String getCookieName() {
            return cookieName;
        }

        public void setCookieName(String cookieName) {
            this.cookieName = cookieName;
        }

        public boolean isCookieSecure() {
            return cookieSecure;
        }

        public void setCookieSecure(boolean cookieSecure) {
            this.cookieSecure = cookieSecure;
        }
    }

    public static class Otp {
        private int ttlMinutes = 5;
        private int maxAttempts = 5;
        private int resendSeconds = 60;

        public int getTtlMinutes() {
            return ttlMinutes;
        }

        public void setTtlMinutes(int ttlMinutes) {
            this.ttlMinutes = ttlMinutes;
        }

        public int getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public int getResendSeconds() {
            return resendSeconds;
        }

        public void setResendSeconds(int resendSeconds) {
            this.resendSeconds = resendSeconds;
        }
    }

    /** Tỷ lệ phụ phí, tính theo phần nghìn để tránh số thực. */
    public static class Fee {
        /** Hệ số quy đổi thể tích: dài x rộng x cao (cm) / 5 = gram. */
        private int volumetricDivisor = 5;
        private long freeCodUpTo = 1_000_000;
        private int codPerMille = 8;
        private long freeInsuranceUpTo = 1_000_000;
        private int insurancePerMille = 5;
        private int maxDeliveryAttempts = 3;

        public int getVolumetricDivisor() {
            return volumetricDivisor;
        }

        public void setVolumetricDivisor(int volumetricDivisor) {
            this.volumetricDivisor = volumetricDivisor;
        }

        public long getFreeCodUpTo() {
            return freeCodUpTo;
        }

        public void setFreeCodUpTo(long freeCodUpTo) {
            this.freeCodUpTo = freeCodUpTo;
        }

        public int getCodPerMille() {
            return codPerMille;
        }

        public void setCodPerMille(int codPerMille) {
            this.codPerMille = codPerMille;
        }

        public long getFreeInsuranceUpTo() {
            return freeInsuranceUpTo;
        }

        public void setFreeInsuranceUpTo(long freeInsuranceUpTo) {
            this.freeInsuranceUpTo = freeInsuranceUpTo;
        }

        public int getInsurancePerMille() {
            return insurancePerMille;
        }

        public void setInsurancePerMille(int insurancePerMille) {
            this.insurancePerMille = insurancePerMille;
        }

        public int getMaxDeliveryAttempts() {
            return maxDeliveryAttempts;
        }

        public void setMaxDeliveryAttempts(int maxDeliveryAttempts) {
            this.maxDeliveryAttempts = maxDeliveryAttempts;
        }
    }
}
