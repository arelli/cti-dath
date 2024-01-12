package org.ctidath.app;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({"org.ctidath"})
@EntityScan("org.ctidath")
@Slf4j
public class CtiDathApplication {

	public static void main(String[] args) {
		SpringApplication.run(CtiDathApplication.class, args);
	}


}
