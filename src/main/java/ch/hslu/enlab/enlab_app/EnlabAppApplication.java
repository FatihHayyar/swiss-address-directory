package ch.hslu.enlab.enlab_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EnlabAppApplication {
	public static void main(String[] args) {
		SpringApplication.run(EnlabAppApplication.class, args);
	}
}