package org.test.esdp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "freedompay")
@Getter
@Setter
public class FreedomPayProperties {
    private boolean enabled = false;
    private String apiUrl = "https://api.freedompay.kg";
    private String merchantId = "";
    private String secretKey = "";
    private boolean testingMode = false;
}