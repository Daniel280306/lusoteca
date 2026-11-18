package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

/** Um clube da rede LusoTeca, com a sua morada, coordenadas geográficas e horário. */
@Entity
public class Clube {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nome;

  private String morada;

  private double latitude;

  private double longitude;

  private String horario;

  /** Os exemplares que pertencem a este clube (o dono da relação é o {@code Exemplar}). */
  @OneToMany(mappedBy = "clube")
  private List<Exemplar> exemplares = new ArrayList<>();

  /** O JPA precisa de um construtor sem argumentos. */
  protected Clube() {}

  public Clube(String nome, String morada, double latitude, double longitude, String horario) {
    this.nome = nome;
    this.morada = morada;
    this.latitude = latitude;
    this.longitude = longitude;
    this.horario = horario;
  }

  public Long getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public String getMorada() {
    return morada;
  }

  public double getLatitude() {
    return latitude;
  }

  public double getLongitude() {
    return longitude;
  }

  public String getHorario() {
    return horario;
  }

  public List<Exemplar> getExemplares() {
    return exemplares;
  }

  /** Cria um exemplar novo de um título neste clube. O exemplar começa disponível. */
  public Exemplar adicionarExemplar(String codigoBarras, Titulo titulo) {
    Exemplar exemplar = new Exemplar(codigoBarras, titulo, this);
    exemplares.add(exemplar);
    return exemplar;
  }
}
