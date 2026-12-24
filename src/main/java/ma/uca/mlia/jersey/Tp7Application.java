package ma.uca.mlia.jersey;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.servlet.ServletContainer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

// Le serveur est embarque par Spring Boot, mais les ressources REST sont
// des classes JAX-RS executees par Jersey (et non par DispatcherServlet).
@SpringBootApplication
public class Tp7Application {

    public static void main(String[] args) {
        SpringApplication.run(Tp7Application.class, args);
    }

    @Bean
    public ServletRegistrationBean<ServletContainer> jerseyServlet() {
        ResourceConfig config = new ResourceConfig().packages("ma.uca.mlia.jersey");
        return new ServletRegistrationBean<>(new ServletContainer(config), "/api/*");
    }
}
