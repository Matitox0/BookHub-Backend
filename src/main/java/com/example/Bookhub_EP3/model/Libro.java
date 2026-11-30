package com.example.Bookhub_EP3.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "libros")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_libros")
    private Integer idLibros;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "editorial_id", nullable = false)
    private Editorial editorial;

    @Column(nullable = false, length = 255)
    private String titulo;

    @Column(nullable = false, length = 255)
    private String autor;

    @Column(nullable = false)
    private Integer precio;

    @Column(nullable = false)
    private Integer stock;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false, length = 500)
    private String detalle;

    // Porcentaje de descuento (0-99). Nullable en BD para no romper filas existentes.
    @Column(columnDefinition = "integer default 0")
    @Builder.Default
    private Integer descuento = 0;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "categoria",
        joinColumns = @JoinColumn(name = "id_libros"),
        inverseJoinColumns = @JoinColumn(name = "categoria_id")
    )
    @Builder.Default
    private List<Categoria> categorias = new ArrayList<>();

    @OneToMany(mappedBy = "libro", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<Imagen> imagenes = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }

    public Integer getDescuento() {
        return descuento == null ? 0 : descuento;
    }

    /** Precio final con el descuento aplicado. */
    @com.fasterxml.jackson.annotation.JsonProperty("precioFinal")
    public Integer getPrecioFinal() {
        return precio * (100 - getDescuento()) / 100;
    }
}
