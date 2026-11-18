package pt.ul.fc.css.lusoteca.dataaccess;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;

@Repository
public interface SubscricaoRepository extends JpaRepository<Subscricao, Long> {}
