package pt.ul.fc.css.lusoteca.business.handlers;

import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;

/** Caso de uso E: adicionar um novo exemplar de um título a um clube. */
@Component
public class AdicionarExemplarHandler {

  private final ClubeRepository clubeRepository;
  private final TituloRepository tituloRepository;
  private final ExemplarRepository exemplarRepository;

  public AdicionarExemplarHandler(
      ClubeRepository clubeRepository,
      TituloRepository tituloRepository,
      ExemplarRepository exemplarRepository) {
    this.clubeRepository = clubeRepository;
    this.tituloRepository = tituloRepository;
    this.exemplarRepository = exemplarRepository;
  }

  public Exemplar adicionar(Long clubeId, Long tituloId, String codigoBarras) {
    Clube clube =
        clubeRepository
            .findById(clubeId)
            .orElseThrow(() -> new NotFoundException("Não existe clube com id " + clubeId));
    Titulo titulo =
        tituloRepository
            .findById(tituloId)
            .orElseThrow(() -> new NotFoundException("Não existe título com id " + tituloId));
    // O código de barras identifica o exemplar, por isso não pode haver dois iguais.
    if (exemplarRepository.existsByCodigoBarras(codigoBarras)) {
      throw new BusinessRuleException(
          "Já existe um exemplar com o código de barras '" + codigoBarras + "'");
    }
    return exemplarRepository.save(clube.adicionarExemplar(codigoBarras, titulo));
  }
}
