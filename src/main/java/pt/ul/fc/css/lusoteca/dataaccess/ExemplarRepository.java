package pt.ul.fc.css.lusoteca.dataaccess;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;

@Repository
public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

  /** O primeiro exemplar (pelo id) deste título, neste clube e neste estado, se houver. */
  Optional<Exemplar> findFirstByTituloAndClubeAndEstadoOrderByIdAsc(
      Titulo titulo, Clube clube, EstadoExemplar estado);

  boolean existsByCodigoBarras(String codigoBarras);
}
