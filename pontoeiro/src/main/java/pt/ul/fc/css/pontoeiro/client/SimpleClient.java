package pt.ul.fc.css.pontoeiro.client;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

// procura componentes em todo o projeto, para encontrar também os controllers da apresentação
@SpringBootApplication(scanBasePackages = "pt.ul.fc.css.pontoeiro")
public class SimpleClient {

  public static void main(String[] args) {
    SpringApplication.run(SimpleClient.class, args);
  }

  @Bean
  public CommandLineRunner demo() {
    return (args) -> {
      // TODO chamar aqui os casos de uso para experimentar o sistema
      // Teste de sanidade
    };
  }
}
