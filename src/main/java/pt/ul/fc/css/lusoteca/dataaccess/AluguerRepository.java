package pt.ul.fc.css.lusoteca.dataaccess;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.Socio;

@Repository
public interface AluguerRepository extends JpaRepository<Aluguer, Long> {

  /** Quantos alugueres o sócio tem ativos (ainda não devolvidos). */
  long countBySocioAndDataDevolucaoIsNull(Socio socio);

  /** Todos os alugueres do sócio, ativos e devolvidos, do mais recente para o mais antigo. */
  List<Aluguer> findBySocioOrderByDataLevantamentoDescIdDesc(Socio socio);
}
