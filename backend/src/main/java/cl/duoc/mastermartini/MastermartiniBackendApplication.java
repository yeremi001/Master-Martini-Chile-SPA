package cl.duoc.mastermartini;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio REST de Master Martini Academia (contenidos: recetas, videos y cursos). */
@SpringBootApplication
public class MastermartiniBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MastermartiniBackendApplication.class, args);
    }
}
