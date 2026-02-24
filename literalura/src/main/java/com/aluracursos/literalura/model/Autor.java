package com.aluracursos.literalura.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "autores")
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;
    private Integer nacimiento;
    private Integer fallecimiento;

    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Libro> libros = new ArrayList<>();

    public Autor() {}

    public Autor(DatosAutor datosAutor) {
        this.nombre = datosAutor.nombre();
        this.nacimiento = datosAutor.nacimiento();
        this.fallecimiento = datosAutor.fallecimiento();
    }

    public Long getId() { 
        return id; 
    }

    public String getNombre() { 
        return nombre; 
    }

    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public Integer getNacimiento() { 
        return nacimiento; 
    }

    public void setNacimiento(Integer nacimiento) { 
        this.nacimiento = nacimiento; 
    }

    public Integer getFallecimiento() { 
        return fallecimiento; 
    }

    public void setFallecimiento(Integer fallecimiento) { 
        this.fallecimiento = fallecimiento; 
    }

    public List<Libro> getLibros() { 
        return libros; 
    }

    public void setLibros(List<Libro> libros) { 
        this.libros = libros; 
    }

    @Override
    public String toString() {
        return """
                --- Autor ---
                Nombre: %s
                Año de nacimiento: %s
                Año de fallecimiento: %s
                Libros: %s
                """.formatted(
                nombre,
                nacimiento,
                fallecimiento,
                libros.stream().map(Libro::getTitulo).toList()
        );
    }
}