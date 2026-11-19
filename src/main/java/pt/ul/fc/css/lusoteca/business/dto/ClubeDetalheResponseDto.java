package pt.ul.fc.css.lusoteca.business.dto;

import java.util.List;
import pt.ul.fc.css.lusoteca.business.entity.Clube;

/** Os detalhes de um clube (caso de uso C): os seus atributos e os exemplares que lhe pertencem. */
public record ClubeDetalheResponseDto(
    Long id,
    String nome,
    String morada,
    double latitude,
    double longitude,
    String horario,
    List<ExemplarResponseDto> exemplares) {

  public static ClubeDetalheResponseDto from(Clube clube) {
    return new ClubeDetalheResponseDto(
        clube.getId(),
        clube.getNome(),
        clube.getMorada(),
        clube.getLatitude(),
        clube.getLongitude(),
        clube.getHorario(),
        clube.getExemplares().stream().map(ExemplarResponseDto::from).toList());
  }
}
