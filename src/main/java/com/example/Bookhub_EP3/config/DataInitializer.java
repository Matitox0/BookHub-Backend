package com.example.Bookhub_EP3.config;

import com.example.Bookhub_EP3.model.Categoria;
import com.example.Bookhub_EP3.model.Comuna;
import com.example.Bookhub_EP3.model.Editorial;
import com.example.Bookhub_EP3.model.Estado;
import com.example.Bookhub_EP3.model.Imagen;
import com.example.Bookhub_EP3.model.Libro;
import com.example.Bookhub_EP3.model.MetodoPago;
import com.example.Bookhub_EP3.model.Region;
import com.example.Bookhub_EP3.model.Rol;
import com.example.Bookhub_EP3.model.Usuario;
import com.example.Bookhub_EP3.repository.CategoriaRepository;
import com.example.Bookhub_EP3.repository.ComunaRepository;
import com.example.Bookhub_EP3.repository.EditorialRepository;
import com.example.Bookhub_EP3.repository.EstadoRepository;
import com.example.Bookhub_EP3.repository.LibroRepository;
import com.example.Bookhub_EP3.repository.MetodoPagoRepository;
import com.example.Bookhub_EP3.repository.RegionRepository;
import com.example.Bookhub_EP3.repository.RolRepository;
import com.example.Bookhub_EP3.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstadoRepository estadoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final CategoriaRepository categoriaRepository;
    private final EditorialRepository editorialRepository;
    private final LibroRepository libroRepository;
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
    private final PasswordEncoder passwordEncoder;

    // Es obligatoria para evitar cuentas demo con contraseñas conocidas.
    @org.springframework.beans.factory.annotation.Value("${app.seed.password:}")
    private String seedPassword;

    @Override
    public void run(String... args) {
        Rol rolCliente = crearRolSiNoExiste("cliente");
        Rol rolVendedor = crearRolSiNoExiste("vendedor");
        Rol rolAdmin = crearRolSiNoExiste("admin");

        for (String nombreEstado : List.of("Pendiente", "Pagado", "Enviado", "Entregado", "Cancelado")) {
            if (estadoRepository.findByNombre(nombreEstado).isEmpty()) {
                estadoRepository.save(Estado.builder().nombre(nombreEstado).build());
            }
        }

        for (String nombrePago : List.of("Tarjeta de Crédito", "Tarjeta de Débito", "Transferencia Bancaria")) {
            if (metodoPagoRepository.findByNombre(nombrePago).isEmpty()) {
                metodoPagoRepository.save(MetodoPago.builder().nombre(nombrePago).build());
            }
        }

        if (seedPassword != null && !seedPassword.isBlank()) {
            crearUsuarioSiNoExiste("Admin BookHub", "admin@bookhub.cl", seedPassword, rolAdmin);
            crearUsuarioSiNoExiste("Vendedor BookHub", "vendedor@bookhub.cl", seedPassword, rolVendedor);
            crearUsuarioSiNoExiste("Cliente BookHub", "cliente@bookhub.cl", seedPassword, rolCliente);
        } else {
            log.warn("SEED_PASSWORD no está configurada; se omite la creación de cuentas demo.");
        }

        // Datos de demostración para que el catálogo y el checkout funcionen
        // desde el primer arranque, incluso con una base de datos vacía.
        sembrarCatalogos();
        sembrarLibrosDemo();
    }

    private Rol crearRolSiNoExiste(String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(Rol.builder().nombre(nombre).build()));
    }

    private void crearUsuarioSiNoExiste(String nombre, String email, String clavePlana, Rol rol) {
        if (!usuarioRepository.existsByEmail(email)) {
            usuarioRepository.save(Usuario.builder()
                    .nombre(nombre)
                    .email(email)
                    .clave(passwordEncoder.encode(clavePlana))
                    .rol(rol)
                    .build());
        }
    }

    private void sembrarCatalogos() {
        for (String nombre : List.of("Ficción", "Fantasía", "Infantil", "Clásico", "Romance", "Ciencia Ficción", "Drama", "Terror")) {
            crearCategoriaSiNoExiste(nombre);
        }

        for (String nombre : List.of("Editorial BookHub", "Planeta", "Penguin Random House")) {
            crearEditorialSiNoExiste(nombre);
        }

        Region regionMetropolitana = crearRegionSiNoExiste("Región Metropolitana");
        for (String nombre : List.of("Santiago", "Cerrillos", "Maipú", "Providencia", "Las Condes", "Ñuñoa")) {
            crearComunaSiNoExiste(nombre, regionMetropolitana);
        }

        Region regionValparaiso = crearRegionSiNoExiste("Región de Valparaíso");
        for (String nombre : List.of("Valparaíso", "Viña del Mar", "Quilpué", "Villa Alemana")) {
            crearComunaSiNoExiste(nombre, regionValparaiso);
        }
    }

    private Categoria crearCategoriaSiNoExiste(String nombre) {
        return categoriaRepository.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> categoriaRepository.save(Categoria.builder().nombre(nombre).build()));
    }

    private Editorial crearEditorialSiNoExiste(String nombre) {
        return editorialRepository.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> editorialRepository.save(Editorial.builder().nombre(nombre).build()));
    }

    private Region crearRegionSiNoExiste(String nombre) {
        return regionRepository.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> regionRepository.save(Region.builder().nombre(nombre).build()));
    }

    private void crearComunaSiNoExiste(String nombre, Region region) {
        if (comunaRepository.findByNombreIgnoreCaseAndRegionIdRegion(nombre, region.getIdRegion()).isEmpty()) {
            comunaRepository.save(Comuna.builder().nombre(nombre).region(region).build());
        }
    }

    private void sembrarLibrosDemo() {
        Editorial editorial = crearEditorialSiNoExiste("Editorial BookHub");

        crearLibroDemo(editorial, "La Metamorfosis", "Franz Kafka", 5000, 10, 0, "Ficción",
                "El viajante de comercio Gregorio Samsa despierta una mañana convertido en un monstruoso insecto. A través de su progresivo rechazo familiar, la obra retrata la alienación, la culpa y la deshumanización en la sociedad moderna.",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTrGGgASkJD7uvRzDSqZ2xfWdiaWrLHPSXO6M-JrnI-jw&s=10");

        crearLibroDemo(editorial, "El Señor de los Anillos", "J.R.R. Tolkien", 16000, 8, 15, "Fantasía",
                "El hobbit Frodo Bolsón emprende un peligroso viaje por la Tierra Media para destruir el Anillo Único en el Monte del Destino antes de que el Señor Oscuro Sauron lo recupere y someta al mundo.",
                "https://covers.openlibrary.org/b/isbn/9788445071403-L.jpg");

        crearLibroDemo(editorial, "El Principito", "Antoine de Saint-Exupéry", 6000, 12, 0, "Infantil",
                "Un aviador varado en el desierto del Sahara conoce a un pequeño príncipe proveniente de un asteroide. Bajo la apariencia de un cuento infantil, ofrece una reflexión poética sobre la amistad, el amor y la mirada adulta.",
                "https://covers.openlibrary.org/b/isbn/9788498381498-L.jpg");

        crearLibroDemo(editorial, "Don Quijote de la Mancha", "Miguel de Cervantes", 12000, 6, 10, "Clásico",
                "Alonso Quijano enloquece tras leer novelas de caballerías y sale a recorrer España como caballero andante junto a su escudero Sancho Panza, protagonizando aventuras que contrastan el idealismo con la cruda realidad.",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSW7xOLHSO6ZSY4EQ2qCW3efRjJRsdKIwQOWeaUCOzpnQ&s=10");

        crearLibroDemo(editorial, "Cien años de soledad", "Gabriel García Márquez", 9000, 9, 0, "Ficción",
                "Crónica de siete generaciones de la familia Buendía en el mítico pueblo de Macondo. Obra cumbre del realismo mágico que entrelaza lo cotidiano con lo prodigioso para retratar la historia y el destino de América Latina.",
                "https://covers.openlibrary.org/b/isbn/9788491050292-L.jpg");

        crearLibroDemo(editorial, "1984", "George Orwell", 6000, 15, 20, "Ciencia Ficción",
                "En una Oceanía totalitaria vigilada constantemente por el Gran Hermano, Winston Smith trabaja reescribiendo la historia para el Partido hasta que decide rebelarse en secreto mediante el pensamiento libre y un amor prohibido.",
                "https://covers.openlibrary.org/b/isbn/9780451524935-L.jpg");

        crearLibroDemo(editorial, "Orgullo y prejuicio", "Jane Austen", 8000, 7, 0, "Romance",
                "En la Inglaterra rural de principios del siglo XIX, la ingeniosa Elizabeth Bennet y el reservado señor Darcy deben superar sus propios juicios erróneos y las barreras de clase social para descubrir sus verdaderos sentimientos.",
                "https://covers.openlibrary.org/b/isbn/9780142437230-L.jpg");

        crearLibroDemo(editorial, "Drácula", "Bram Stoker", 8000, 5, 0, "Terror",
                "Narrada mediante cartas y diarios, relata el viaje del abogado Jonathan Harker al castillo del conde Drácula en Transilvania y los esfuerzos de un grupo liderado por Abraham Van Helsing para frenar al vampiro en Londres.",
                "https://covers.openlibrary.org/b/isbn/9780141439846-L.jpg");
    }

    private void crearLibroDemo(Editorial editorial, String titulo, String autor, Integer precio,
                                 Integer stock, Integer descuento, String categoriaNombre,
                                 String detalle, String imagenUrl) {
        if (libroRepository.existsByTituloIgnoreCaseAndAutorIgnoreCase(titulo, autor)) {
            return;
        }

        Categoria categoria = crearCategoriaSiNoExiste(categoriaNombre);

        Libro libro = Libro.builder()
                .titulo(titulo)
                .autor(autor)
                .precio(precio)
                .stock(stock)
                .descuento(descuento)
                .detalle(detalle)
                .editorial(editorial)
                .categorias(new ArrayList<>(List.of(categoria)))
                .build();

        libro.setImagenes(new ArrayList<>(List.of(
                Imagen.builder().url(imagenUrl).libro(libro).build()
        )));

        libroRepository.save(libro);
    }
}
