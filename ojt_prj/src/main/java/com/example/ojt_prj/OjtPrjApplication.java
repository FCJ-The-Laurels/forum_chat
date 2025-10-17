package com.example.ojt_prj;

import com.example.ojt_prj.security.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

// We no longer need @EnableDiscoveryClient as we are not using Eureka anymore.
@SpringBootApplication
@EnableMongoAuditing
@Import(SecurityConfig.class) // Force Spring to load our security configuration
public class OjtPrjApplication {

	public static void main(String[] args) {
		SpringApplication.run(OjtPrjApplication.class, args);
	}

}
