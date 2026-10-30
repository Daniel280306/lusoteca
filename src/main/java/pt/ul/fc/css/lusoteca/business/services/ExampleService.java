package pt.ul.fc.css.lusoteca.business.services;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.ExampleRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ExampleResponseDto;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.business.handlers.CriarExemploHandler;
import pt.ul.fc.css.lusoteca.dataaccess.ExampleRepository;

/**
 * Fachada da camada de negocio: delimita a transacao de cada caso de uso, delega as regras no
 * handler respetivo e converte para DTO. Sem regras de negocio proprias.
 */
@Service
public class ExampleService {

  private final CriarExemploHandler criarExemploHandler;
  private final ExampleRepository repository;

  public ExampleService(CriarExemploHandler criarExemploHandler, ExampleRepository repository) {
    this.criarExemploHandler = criarExemploHandler;
    this.repository = repository;
  }

  @Transactional
  public ExampleResponseDto criar(ExampleRequestDto pedido) {
    return ExampleResponseDto.from(criarExemploHandler.criar(pedido.descricao()));
  }

  @Transactional(readOnly = true)
  public List<ExampleResponseDto> listar() {
    return repository.findAll().stream().map(ExampleResponseDto::from).toList();
  }

  @Transactional(readOnly = true)
  public ExampleResponseDto obter(Long id) {
    return repository
        .findById(id)
        .map(ExampleResponseDto::from)
        .orElseThrow(() -> new NotFoundException("Nao existe exemplo com id " + id));
  }
}
