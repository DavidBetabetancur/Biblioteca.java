import java.util.*;
import java.time.*;


class Libro {
    private String titulo;
    private String autor;
    private String codigo;
    private boolean disponible;

    public Libro(String titulo, String autor, String codigo) {
        this.titulo = titulo;
        this.autor = autor;
        this.codigo = codigo;
        this.disponible = true;
    }

    public String getCodigo() { return codigo; }
    public boolean isDisponible() { return disponible; }
    public void marcarPrestado() { disponible = false; }
    public void marcarDisponible() { disponible = true; }

    public void mostrarDatos() {
        System.out.println("[" + codigo + "] " + titulo + " - " + autor + " | Disponible: " + disponible);
    }
}


class Usuario {
    private String nombre;
    private String idUsuario;
    private List<Libro> librosPrestados;

    public Usuario(String nombre, String idUsuario) {
        this.nombre = nombre;
        this.idUsuario = idUsuario;
        this.librosPrestados = new ArrayList<>();
    }

    public String getIdUsuario() { return idUsuario; }
    public List<Libro> getLibrosPrestados() { return librosPrestados; }

    public void mostrarDatos() {
        System.out.println("Usuario: " + nombre + " (ID: " + idUsuario + ")");
        System.out.println("Libros prestados: " + librosPrestados.size());
    }

    public boolean agregarPrestamo(Libro libro) {
        if (librosPrestados.size() < 3) {
            librosPrestados.add(libro);
            return true;
        }
        return false;
    }

    public void devolverLibro(Libro libro) {
        librosPrestados.remove(libro);
    }
}


class Prestamo {
    Usuario usuario;
    Libro libro;
    LocalDate fechaInicio;
    LocalDate fechaLimite;

    public Prestamo(Usuario usuario, Libro libro) {
        this.usuario = usuario;
        this.libro = libro;
        this.fechaInicio = LocalDate.now();
        this.fechaLimite = fechaInicio.plusDays(7); // 7 días de préstamo
    }

    public void mostrarPrestamo() {
        System.out.println("Libro: " + libro.getCodigo() + " | Usuario: " + usuario.getIdUsuario() +
                " | Inicio: " + fechaInicio + " | Límite: " + fechaLimite);
    }
}


class Biblioteca {
    private List<Libro> libros;
    private List<Usuario> usuarios;
    private List<Prestamo> prestamos;

    public Biblioteca() {
        libros = new ArrayList<>();
        usuarios = new ArrayList<>();
        prestamos = new ArrayList<>();
    }

    public void registrarLibro(String titulo, String autor, String codigo) {
        libros.add(new Libro(titulo, autor, codigo));
        System.out.println("Libro registrado.");
    }

    public void registrarUsuario(String nombre, String idUsuario) {
        usuarios.add(new Usuario(nombre, idUsuario));
        System.out.println("Usuario registrado.");
    }

    public void prestarLibro(String codigoLibro, String idUsuario) {
        Libro libro = buscarLibro(codigoLibro);
        Usuario usuario = buscarUsuario(idUsuario);

        if (libro != null && usuario != null) {
            if (libro.isDisponible() && usuario.agregarPrestamo(libro)) {
                libro.marcarPrestado();
                Prestamo prestamo = new Prestamo(usuario, libro);
                prestamos.add(prestamo);
                System.out.println("Préstamo realizado correctamente.");
            } else {
                System.out.println("No se pudo prestar el libro (no disponible o límite alcanzado).");
            }
        } else {
            System.out.println("Libro o usuario no encontrado.");
        }
    }

    public void devolverLibro(String codigoLibro, String idUsuario) {
        Libro libro = buscarLibro(codigoLibro);
        Usuario usuario = buscarUsuario(idUsuario);

        if (libro != null && usuario != null) {
            Prestamo prestamo = buscarPrestamo(usuario, libro);
            if (prestamo != null) {
                LocalDate hoy = LocalDate.now();
                if (hoy.isAfter(prestamo.fechaLimite)) {
                    long diasRetraso = Duration.between(prestamo.fechaLimite.atStartOfDay(), hoy.atStartOfDay()).toDays();
                    long multa = diasRetraso * 500;
                    System.out.println("El libro tiene retraso de " + diasRetraso + " días. Multa: $" + multa);
                } else {
                    System.out.println("Devolución sin multa.");
                }
                usuario.devolverLibro(libro);
                libro.marcarDisponible();
                prestamos.remove(prestamo);
            } else {
                System.out.println("No se encontró un préstamo activo para este libro.");
            }
        } else {
            System.out.println("Libro o usuario no encontrado.");
        }
    }

    public void mostrarLibrosDisponibles() {
        System.out.println("\n--- Libros Disponibles ---");
        for (Libro l : libros) {
            if (l.isDisponible()) l.mostrarDatos();
        }
    }

    public void mostrarUsuarios() {
        System.out.println("\n--- Usuarios Registrados ---");
        for (Usuario u : usuarios) u.mostrarDatos();
    }

    public void mostrarHistorialPrestamos() {
        System.out.println("\n--- Historial de Préstamos ---");
        for (Prestamo p : prestamos) p.mostrarPrestamo();
    }

    private Libro buscarLibro(String codigo) {
        for (Libro l : libros) if (l.getCodigo().equals(codigo)) return l;
        return null;
    }

    private Usuario buscarUsuario(String idUsuario) {
        for (Usuario u : usuarios) if (u.getIdUsuario().equals(idUsuario)) return u;
        return null;
    }

    private Prestamo buscarPrestamo(Usuario usuario, Libro libro) {
        for (Prestamo p : prestamos) {
            if (p.usuario.equals(usuario) && p.libro.equals(libro)) return p;
        }
        return null;
    }
}


public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Biblioteca biblioteca = new Biblioteca();
        int opcion;

        do {
            System.out.println("\n===== Menú Biblioteca =====");
            System.out.println("1. Registrar libro");
            System.out.println("2. Registrar usuario");
            System.out.println("3. Prestar libro");
            System.out.println("4. Devolver libro");
            System.out.println("5. Mostrar libros disponibles");
            System.out.println("6. Mostrar usuarios");
            System.out.println("7. Mostrar historial de préstamos");
            System.out.println("0. Salir");
            System.out.print("Elija una opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    System.out.print("Título: "); String titulo = sc.nextLine();
                    System.out.print("Autor: "); String autor = sc.nextLine();
                    System.out.print("Código: "); String codigo = sc.nextLine();
                    biblioteca.registrarLibro(titulo, autor, codigo);
                    break;
                case 2:
                    System.out.print("Nombre: "); String nombre = sc.nextLine();
                    System.out.print("ID Usuario: "); String idUsuario = sc.nextLine();
                    biblioteca.registrarUsuario(nombre, idUsuario);
                    break;
                case 3:
                    System.out.print("Código libro: "); String codPrestamo = sc.nextLine();
                    System.out.print("ID Usuario: "); String idPrestamo = sc.nextLine();
                    biblioteca.prestarLibro(codPrestamo, idPrestamo);
                    break;
                case 4:
                    System.out.print("Código libro: "); String codDev = sc.nextLine();
                    System.out.print("ID Usuario: "); String idDev = sc.nextLine();
                    biblioteca.devolverLibro(codDev, idDev);
                    break;
                case 5:
                    biblioteca.mostrarLibrosDisponibles();
                    break;
                case 6:
                    biblioteca.mostrarUsuarios();
                    break;
                case 7:
                    biblioteca.mostrarHistorialPrestamos();
                    break;
                case 0:
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        } while (opcion != 0);

        sc.close();
    }
}
