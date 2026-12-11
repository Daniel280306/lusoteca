package pt.ul.fc.css.lusoteca.dataaccess;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.lusoteca.business.entity.PedidoPontoeiro;

@Repository
public interface PedidoPontoeiroRepository extends JpaRepository<PedidoPontoeiro, Long> {

  /**
   * Os pedidos que ainda não chegaram ao Pontoeiro, pela ordem em que foram criados: assim o
   * registo de um sócio vai sempre antes dos seus pontos (decisão 15).
   */
  List<PedidoPontoeiro> findByEnviadoFalseOrderByIdAsc();
}
