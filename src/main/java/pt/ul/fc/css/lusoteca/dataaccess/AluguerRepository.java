package pt.ul.fc.css.lusoteca.dataaccess;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.Socio;

@Repository
public interface AluguerRepository extends JpaRepository<Aluguer, Long> {

  /** Quantos alugueres o sócio tem ativos (ainda não devolvidos). */
  long countBySocioAndDataDevolucaoIsNull(Socio socio);
}
