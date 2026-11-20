package pt.ul.fc.css.lusoteca.dataaccess;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Restauro;

@Repository
public interface RestauroRepository extends JpaRepository<Restauro, Long> {

  /** O restauro em curso de um exemplar: o que ainda não tem data de fim. */
  Optional<Restauro> findByExemplarAndDataFimIsNull(Exemplar exemplar);
}
