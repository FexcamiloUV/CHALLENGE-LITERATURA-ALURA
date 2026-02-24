package com.aluracursos.literalura.principal;

import com.aluracursos.literalura.model.*;
import com.aluracursos.literalura.repository.AutorRepository;
import com.aluracursos.literalura.repository.LibroRepository;
import com.aluracursos.literalura.service.ConsumoAPI;
import com.aluracursos.literalura.service.ConvierteDatos;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/?search=";
    private final Scanner scanner = new Scanner(System.in);

    private final ConsumoAPI consumoAPI;
    private final ConvierteDatos convierteDatos;
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    public Principal(ConsumoAPI consumoAPI, ConvierteDatos convierteDatos,
                     LibroRepository libroRepository, AutorRepository autorRepository) {
        this.consumoAPI = consumoAPI;
        this.convierteDatos = convierteDatos;
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        int opcion = -1;
        while (opcion != 0) {
            String menu = """
                    ╔══════════════════════════════════╗
                    ║        LITERALURA - MENÚ         ║
                    ╠══════════════════════════════════╣
                    ║ 1 - Buscar libro por título      ║
                    ║ 2 - Listar libros registrados    ║
                    ║ 3 - Listar autores registrados   ║
                    ║ 4 - Autores vivos en cierto año  ║
                    ║ 5 - Libros por idioma            ║
                    ║ 6 - Top 10 libros más descargados║
                    ║ 0 - Salir                        ║
                    ╚══════════════════════════════════╝
                    Elige una opción:""";
            System.out.println(menu);

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Opción inválida.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> top10LibrosMasDescargados();
                case 0 -> System.out.println("👋 ¡Hasta luego!");
                default -> System.out.println("⚠ Opción no válida.");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.println("Escribe el título del libro:");
        String titulo = scanner.nextLine();

        Optional<Libro> libroExistente = libroRepository.findByTituloContainingIgnoreCase(titulo);
        if (libroExistente.isPresent()) {
            System.out.println("📚 Libro encontrado en la base de datos:");
            System.out.println(libroExistente.get());
            return;
        }

        String json = consumoAPI.obtenerDatos(URL_BASE + titulo.replace(" ", "+"));
        DatosRespuestaAPI respuesta = convierteDatos.obtenerDatos(json, DatosRespuestaAPI.class);

        if (respuesta.resultados().isEmpty()) {
            System.out.println("❌ Libro no encontrado.");
            return;
        }

        DatosLibro datosLibro = respuesta.resultados().get(0);
        Libro libro = new Libro(datosLibro);

        if (datosLibro.autores() != null && !datosLibro.autores().isEmpty()) {
            DatosAutor datosAutor = datosLibro.autores().get(0);
            Autor autor = autorRepository.findByNombreContainingIgnoreCase(datosAutor.nombre())
                    .orElseGet(() -> autorRepository.save(new Autor(datosAutor)));
            libro.setAutor(autor);
        }

        libroRepository.save(libro);
        System.out.println("✅ Libro guardado:\n" + libro);
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("📭 No hay libros registrados aún.");
            return;
        }
        libros.forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("📭 No hay autores registrados aún.");
            return;
        }
        autores.forEach(System.out::println);
    }

    private void listarAutoresVivosEnAnio() {
        System.out.println("Ingresa el año:");
        try {
            int anio = Integer.parseInt(scanner.nextLine());
            List<Autor> autores = autorRepository.findAutoresVivosEnAnio(anio);
            if (autores.isEmpty()) {
                System.out.println("❌ No se encontraron autores vivos en " + anio);
            } else {
                autores.forEach(System.out::println);
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠ Año inválido.");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
                Idiomas disponibles:
                  es - Español
                  en - Inglés
                  fr - Francés
                  pt - Portugués
                Ingresa el código del idioma:""");
        String idioma = scanner.nextLine().trim().toLowerCase();
        List<Libro> libros = libroRepository.findByIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("❌ No hay libros registrados en ese idioma.");
        } else {
            libros.forEach(System.out::println);
        }
    }

    private void top10LibrosMasDescargados() {
        List<Libro> top10 = libroRepository.findTop10ByOrderByNumeroDescargasDesc(
                PageRequest.of(0, 10));
        System.out.println("🏆 TOP 10 LIBROS MÁS DESCARGADOS:");
        top10.forEach(System.out::println);
    }
}