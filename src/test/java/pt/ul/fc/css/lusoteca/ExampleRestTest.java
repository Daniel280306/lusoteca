package pt.ul.fc.css.lusoteca;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ExampleRestTest {

  @Autowired private MockMvc mvc;

  @Test
  void aplicacaoResponde() throws Exception {
    mvc.perform(get("/api/exemplos")).andExpect(status().isOk());
  }

  @Test
  void criarDevolveODtoCriado() throws Exception {
    mvc.perform(
            post("/api/exemplos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"descricao\": \"um exemplo\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.descricao").value("um exemplo"));
  }

  @Test
  void pedidoQueFalhaAValidacaoDoDtoDa400() throws Exception {
    mvc.perform(
            post("/api/exemplos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"descricao\": \"\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void regraDeNegocioVioladaDa409() throws Exception {
    mvc.perform(
            post("/api/exemplos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"descricao\": \"exemplo repetido\"}"))
        .andExpect(status().isCreated());

    mvc.perform(
            post("/api/exemplos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"descricao\": \"exemplo repetido\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void idInexistenteDa404() throws Exception {
    mvc.perform(get("/api/exemplos/999999")).andExpect(status().isNotFound());
  }
}
