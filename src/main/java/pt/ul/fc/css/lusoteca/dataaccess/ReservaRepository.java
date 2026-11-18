package pt.ul.fc.css.lusoteca.dataaccess;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Reserva;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {}
