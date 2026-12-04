package cadastro.jogadores;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class JogadoresApplication {

	public static void main(String[] args) {
		SpringApplication.run(JogadoresApplication.class, args);
	}

}
