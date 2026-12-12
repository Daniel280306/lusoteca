package pt.ul.fc.css.lusoteca;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.Funcionario;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.SubscricaoRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Testes do saldo e escalão de um sócio (decisão 18). Nos testes o Pontoeiro está desligado, por
 * isso a resposta tem de dizer que o saldo está indisponível, sem dar erro.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SaldoSocioTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private SubscricaoRepository subscricaoRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;

  @Test
  void comOPontoeiroDesligadoOSaldoFicaIndisponivelSemErro() throws Exception {
    Socio socio = novoSocio();
    Funcionario funcionario = novoFuncionario();

    mvc.perform(
            get("/api/utilizadores/" + socio.getId() + "/pontos")
                .header("X-User", funcionario.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.disponivel").value(false))
        .andExpect(jsonPath("$.saldo").doesNotExist())
        .andExpect(jsonPath("$.escalao").doesNotExist());
  }

  @Test
  void soOsSociosTemPontos() throws Exception {
    Funcionario funcionario = novoFuncionario();

    mvc.perform(
            get("/api/utilizadores/" + funcionario.getId() + "/pontos")
                .header("X-User", funcionario.getId()))
        .andExpect(status().isConflict());
  }

  @Test
  void utilizadorOuAutorQueNaoExistemDao404() throws Exception {
    Socio socio = novoSocio();

    mvc.perform(get("/api/utilizadores/999999/pontos").header("X-User", socio.getId()))
        .andExpect(status().isNotFound());
    mvc.perform(get("/api/utilizadores/" + socio.getId() + "/pontos").header("X-User", 999999))
        .andExpect(status().isNotFound());
  }

  @Test
  void semXUserDa400() throws Exception {
    Socio socio = novoSocio();

    mvc.perform(get("/api/utilizadores/" + socio.getId() + "/pontos"))
        .andExpect(status().isBadRequest());
  }

  private Socio novoSocio() {
    Subscricao base = subscricaoRepository.save(new Subscricao("BASE", 2, 14));
    return utilizadorRepository.save(new Socio("Sócio", unico() + "@exemplo.pt", base));
  }

  private Funcionario novoFuncionario() {
    Clube clube =
        clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
    return utilizadorRepository.save(
        new Funcionario("Funcionário", unico() + "@lusoteca.pt", clube));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
