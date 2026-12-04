package cl.duoc.pulsogym.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "planes")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "Máximo 60 caracteres")
    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    @Size(max = 255, message = "Máximo 255 caracteres")
    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @PositiveOrZero(message = "El precio no puede ser negativo")
    @Column(name = "precio_mensual", nullable = false)
    private Integer precioMensual;

    @NotNull(message = "La duración es obligatoria")
    @Min(value = 1, message = "La duración mínima es 1 mes")
    @Column(name = "duracion_meses", nullable = false)
    private Integer duracionMeses;

    @NotNull(message = "Indique si incluye clases grupales")
    @Column(name = "incluye_clases", nullable = false)
    private Boolean incluyeClases;

    public Plan() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getPrecioMensual() {
        return precioMensual;
    }

    public void setPrecioMensual(Integer precioMensual) {
        this.precioMensual = precioMensual;
    }

    public Integer getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(Integer duracionMeses) {
        this.duracionMeses = duracionMeses;
    }

    public Boolean getIncluyeClases() {
        return incluyeClases;
    }

    public void setIncluyeClases(Boolean incluyeClases) {
        this.incluyeClases = incluyeClases;
    }
}
