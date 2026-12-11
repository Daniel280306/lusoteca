package pt.ul.fc.css.lusoteca.config;

import java.time.Duration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * O {@link RestTemplate} usado para falar com o Pontoeiro, como no exemplo de microserviços das
 * aulas. Tem tempos limite curtos: se o Pontoeiro estiver desligado ou não responder, o pedido
 * falha depressa e fica pendente, em vez de prender o sócio à espera (decisão 15).
 */
@Configuration
public class RestTemplateConfig {

  @Bean
  public RestTemplate restTemplate(RestTemplateBuilder builder) {
    return builder.connectTimeout(Duration.ofSeconds(2)).readTimeout(Duration.ofSeconds(3)).build();
  }
}
