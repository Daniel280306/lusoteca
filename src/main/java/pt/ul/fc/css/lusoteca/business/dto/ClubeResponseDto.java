package pt.ul.fc.css.lusoteca.business.dto;

import pt.ul.fc.css.lusoteca.business.entity.Clube;

public record ClubeResponseDto(
    Long id, String nome, String morada, double latitude, double longitude, String horario) {

  public static ClubeResponseDto from(Clube clube) {
    return new ClubeResponseDto(
        clube.getId(),
        clube.getNome(),
        clube.getMorada(),
        clube.getLatitude(),
        clube.getLongitude(),
        clube.getHorario());
  }
}
