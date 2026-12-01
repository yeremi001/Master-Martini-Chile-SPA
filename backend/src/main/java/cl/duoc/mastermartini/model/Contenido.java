package cl.duoc.mastermartini.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Contenido del catálogo (receta, video técnico o curso).
 * Los valores de {@code tipo} y {@code categoria} usan los mismos nombres que los enums de la app Android.
 */
@Entity
@Table(name = "contenidos")
public class Contenido {

    @Id
    private Long id;

    private String titulo;

    @Column(length = 2000)
    private String descripcion;

    /** RECETA, VIDEO o CURSO. */
    private String tipo;

    /** Nombre del enum Categoria de la app (ej: CHOCOLATERIA). */
    private String categoria;

    private String duracion;
    private String nivel;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "contenido_aprenderas", joinColumns = @JoinColumn(name = "contenido_id"))
    @Column(name = "punto")
    private List<String> aprenderas = new ArrayList<>();

    private String urlVideo;

    public Contenido() {
    }

    public Contenido(Long id, String titulo, String descripcion, String tipo, String categoria,
                     String duracion, String nivel, List<String> aprenderas, String urlVideo) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.categoria = categoria;
        this.duracion = duracion;
        this.nivel = nivel;
        this.aprenderas = aprenderas == null ? new ArrayList<>() : new ArrayList<>(aprenderas);
        this.urlVideo = urlVideo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    public List<String> getAprenderas() { return aprenderas; }
    public void setAprenderas(List<String> aprenderas) {
        this.aprenderas = aprenderas == null ? new ArrayList<>() : new ArrayList<>(aprenderas);
    }

    public String getUrlVideo() { return urlVideo; }
    public void setUrlVideo(String urlVideo) { this.urlVideo = urlVideo; }
}
