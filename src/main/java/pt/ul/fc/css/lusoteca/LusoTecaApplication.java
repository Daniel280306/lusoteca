package pt.ul.fc.css.lusoteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // a tarefa periódica que reenvia os pedidos ao Pontoeiro (decisão 15)
public class LusoTecaApplication {

  public static void main(String[] args) {
    SpringApplication.run(LusoTecaApplication.class, args);
  }
}
