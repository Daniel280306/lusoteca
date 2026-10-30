package pt.ul.fc.css.lusoteca;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import pt.ul.fc.css.lusoteca.dataaccess.ExampleRepository;

@DataJpaTest
class ExampleRepositoryTest {

  @Autowired private ExampleRepository repository;

  @Test
  void baseDeDadosComecaVazia() {
    assertEquals(0, repository.count());
  }
}
