package net.landry.sharemebackend;

import net.landry.sharemebackend.auth.configs.JwtProps;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({JwtProps.class})
public class ShareMeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShareMeBackendApplication.class, args);
    }

}
