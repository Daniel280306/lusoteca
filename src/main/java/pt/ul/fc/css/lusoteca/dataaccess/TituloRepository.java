package pt.ul.fc.css.lusoteca.dataaccess;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;

@Repository
public interface TituloRepository extends JpaRepository<Titulo, Long> {}
