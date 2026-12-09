package pt.ul.fc.css.lusoteca.dataaccess;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Utilizador;

@Repository
public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {

  /** Lê o utilizador e tranca a sua linha até ao fim da transação (decisão 7). */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<Utilizador> findWithLockById(Long id);

  boolean existsByEmail(String email);

  /** O utilizador com este email, para o login mock (decisão 19). */
  Optional<Utilizador> findByEmail(String email);
}
