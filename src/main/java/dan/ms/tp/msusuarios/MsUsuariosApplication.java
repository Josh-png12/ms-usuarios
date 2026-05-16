package dan.ms.tp.msusuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
* Main entry point for the Users microservice (ms-users).
* Starts the Spring Boot application and configures all necessary components.
*
* Default port: 8080
* Swagger documentation: /swagger-ui/index.html (if enabled)
*
* Author: Joshua Navarro
*/
@SpringBootApplication
public class MsUsuariosApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsUsuariosApplication.class, args);
	}

}
