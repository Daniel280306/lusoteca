package pt.ul.fc.css.lusoteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI lusotecaOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("LusoTeca API")
                .version("fase2")
                .description("Rede de clubes de aluguer de jogos, filmes e livros"));
  }
}
