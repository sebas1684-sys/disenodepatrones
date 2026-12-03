package pe.edu.utp.tucanchaya.config;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.ComplejoDeportivo;
import pe.edu.utp.tucanchaya.model.Deporte;
import pe.edu.utp.tucanchaya.model.HorarioAtencion;
import pe.edu.utp.tucanchaya.model.MetodoPago;
import pe.edu.utp.tucanchaya.model.Promocion;
import pe.edu.utp.tucanchaya.model.Rol;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.model.enums.EstadoCancha;
import pe.edu.utp.tucanchaya.repository.CanchaRepository;
import pe.edu.utp.tucanchaya.repository.ComplejoDeportivoRepository;
import pe.edu.utp.tucanchaya.repository.DeporteRepository;
import pe.edu.utp.tucanchaya.repository.HorarioAtencionRepository;
import pe.edu.utp.tucanchaya.repository.MetodoPagoRepository;
import pe.edu.utp.tucanchaya.repository.PromocionRepository;
import pe.edu.utp.tucanchaya.repository.RolRepository;
import pe.edu.utp.tucanchaya.repository.UsuarioRepository;
import pe.edu.utp.tucanchaya.service.DisponibilidadService;

/**
 * Carga datos de ejemplo al iniciar la aplicación (la base H2 es en memoria).
 * Usuarios de prueba: admin@tucanchaya.pe / Admin123 y cliente@tucanchaya.pe / Cliente123.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final int DIAS_DE_DISPONIBILIDAD = 7;

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final DeporteRepository deporteRepository;
    private final ComplejoDeportivoRepository complejoRepository;
    private final CanchaRepository canchaRepository;
    private final HorarioAtencionRepository horarioRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final PromocionRepository promocionRepository;
    private final DisponibilidadService disponibilidadService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                           DeporteRepository deporteRepository, ComplejoDeportivoRepository complejoRepository,
                           CanchaRepository canchaRepository, HorarioAtencionRepository horarioRepository,
                           MetodoPagoRepository metodoPagoRepository, PromocionRepository promocionRepository,
                           DisponibilidadService disponibilidadService, PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.deporteRepository = deporteRepository;
        this.complejoRepository = complejoRepository;
        this.canchaRepository = canchaRepository;
        this.horarioRepository = horarioRepository;
        this.metodoPagoRepository = metodoPagoRepository;
        this.promocionRepository = promocionRepository;
        this.disponibilidadService = disponibilidadService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (rolRepository.count() > 0) {
            return;
        }

        Rol admin = rolRepository.save(new Rol("ADMIN", "Administra complejos, canchas y horarios"));
        Rol cliente = rolRepository.save(new Rol("CLIENTE", "Reserva canchas y califica"));

        crearUsuario("Ana", "Torres", "admin@tucanchaya.pe", "Admin123", "999111222", admin);
        crearUsuario("Luis", "Ramos", "cliente@tucanchaya.pe", "Cliente123", "999333444", cliente);

        Deporte futbol = deporteRepository.save(new Deporte("Fútbol", "Fútbol 7 en grass sintético"));
        Deporte voley = deporteRepository.save(new Deporte("Vóley", "Vóley en losa deportiva"));
        Deporte basquet = deporteRepository.save(new Deporte("Básquet", "Básquet en losa deportiva"));

        ComplejoDeportivo complejo = complejoRepository.save(new ComplejoDeportivo(
                "Complejo Deportivo Los Olivos", "Av. Alfredo Mendiola 1234, Los Olivos, Lima",
                "014567890", "Canchas de grass sintético y losas con iluminación"));

        List<Cancha> canchas = List.of(
                crearCancha("Cancha Fútbol 1", 14, "80.00", complejo, futbol),
                crearCancha("Cancha Fútbol 2", 14, "90.00", complejo, futbol),
                crearCancha("Cancha Vóley A", 12, "50.00", complejo, voley),
                crearCancha("Cancha Básquet", 10, "60.00", complejo, basquet));

        for (Cancha cancha : canchas) {
            for (DayOfWeek dia : DayOfWeek.values()) {
                horarioRepository.save(newHorario(cancha, dia));
            }
        }

        metodoPagoRepository.save(new MetodoPago("Efectivo", "Pago en el complejo", true));
        metodoPagoRepository.save(new MetodoPago("Transferencia", "Transferencia bancaria", true));
        metodoPagoRepository.save(new MetodoPago("Tarjeta", "Pago simulado con tarjeta", true));

        LocalDate hoy = LocalDate.now();
        promocionRepository.save(new Promocion("TUCANCHA10", "10 % de descuento en tu reserva",
                new BigDecimal("10"), hoy.minusDays(1), hoy.plusMonths(6)));

        for (Cancha cancha : canchas) {
            for (int i = 0; i < DIAS_DE_DISPONIBILIDAD; i++) {
                disponibilidadService.generarDisponibilidad(cancha.getId(), hoy.plusDays(i));
            }
        }
    }

    private void crearUsuario(String nombres, String apellidos, String correo, String clave, String telefono, Rol rol) {
        Usuario usuario = new Usuario(nombres, apellidos, correo, passwordEncoder.encode(clave), telefono);
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
    }

    private Cancha crearCancha(String nombre, int capacidad, String precio, ComplejoDeportivo complejo, Deporte deporte) {
        Cancha cancha = new Cancha(nombre, capacidad, new BigDecimal(precio), EstadoCancha.ACTIVA);
        cancha.setComplejo(complejo);
        cancha.setDeporte(deporte);
        return canchaRepository.save(cancha);
    }

    private HorarioAtencion newHorario(Cancha cancha, DayOfWeek dia) {
        HorarioAtencion horario = new HorarioAtencion(dia, LocalTime.of(8, 0), LocalTime.of(22, 0), true);
        horario.setCancha(cancha);
        return horario;
    }
}
