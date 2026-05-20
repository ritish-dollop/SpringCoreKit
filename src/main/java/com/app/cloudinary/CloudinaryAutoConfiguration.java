package com.app.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@AutoConfiguration
@ConditionalOnClass(name = "com.cloudinary.Cloudinary")
@ConditionalOnProperty(prefix = "common.cloudinary", name = "cloud-name")
@EnableConfigurationProperties(CloudinaryAutoConfiguration.CloudinaryProperties.class)
public class CloudinaryAutoConfiguration {

    @Data
    @ConfigurationProperties(prefix = "common.cloudinary")
    public static class CloudinaryProperties {
        private String cloudName;
        private String apiKey;
        private String apiSecret;
        private String defaultFolder = "uploads";
    }

    @Bean
    @ConditionalOnMissingBean(Cloudinary.class)
    public Cloudinary cloudinary(CloudinaryProperties p) {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", p.getCloudName(),
                "api_key",    p.getApiKey(),
                "api_secret", p.getApiSecret(),
                "secure",     true));
    }

    @Bean
    @ConditionalOnMissingBean(CloudinaryService.class)
    public CloudinaryService cloudinaryService(Cloudinary cloudinary,
                                               CloudinaryProperties props) {
        return new CloudinaryService(cloudinary, props);
    }

    @Slf4j
    @RequiredArgsConstructor
    public static class CloudinaryService {

        private final Cloudinary cloudinary;
        private final CloudinaryProperties props;

        public Map<?, ?> upload(MultipartFile file) throws IOException {
            return upload(file, props.getDefaultFolder(), null);
        }

        public Map<?, ?> upload(MultipartFile file, String folder,
                                String publicId) throws IOException {
            Map<String, Object> params = ObjectUtils.asMap(
                    "folder", folder, "resource_type", "auto");
            if (publicId != null && !publicId.isBlank())
                params.put("public_id", publicId);
            return cloudinary.uploader().upload(file.getBytes(), params);
        }

        public Map<?, ?> delete(String publicId) throws IOException {
            return cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        }

        public String getSecureUrl(Map<?, ?> result) {
            Object url = result.get("secure_url");
            return url != null ? url.toString() : null;
        }

        public String getPublicId(Map<?, ?> result) {
            Object id = result.get("public_id");
            return id != null ? id.toString() : null;
        }
    }
}