package pt.ul.fc.css.lusoteca.business.handlers;

import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.ExampleEntity;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.dataaccess.ExampleRepository;

/* Uma classe por caso de uso: e aqui que ficam as regras de negocio. */
@Component
public class CriarExemploHandler {

  private final ExampleRepository repository;

  public CriarExemploHandler(ExampleRepository repository) {
    this.repository = repository;
  }

  public ExampleEntity criar(String descricao) {
    // As regras do caso de uso sao verificadas antes de alterar o estado do sistema.
    if (repository.existsByDescricao(descricao)) {
      throw new BusinessRuleException("Ja existe um exemplo com a descricao '" + descricao + "'");
    }
    return repository.save(new ExampleEntity(descricao));
  }
}
