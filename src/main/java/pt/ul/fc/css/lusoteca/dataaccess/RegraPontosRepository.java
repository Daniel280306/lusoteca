package pt.ul.fc.css.lusoteca.dataaccess;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.RegraPontos;

@Repository
public interface RegraPontosRepository extends JpaRepository<RegraPontos, Long> {

  /** A regra de um evento; vazio se o evento não dá pontos. */
  Optional<RegraPontos> findByEvento(String evento);
}
