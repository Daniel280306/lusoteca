package pt.ul.fc.css.lusoteca.business.dto;

import pt.ul.fc.css.lusoteca.business.entity.ExampleEntity;

public record ExampleResponseDto(Long id, String descricao) {

  public static ExampleResponseDto from(ExampleEntity exemplo) {
    return new ExampleResponseDto(exemplo.getId(), exemplo.getDescricao());
  }
}
