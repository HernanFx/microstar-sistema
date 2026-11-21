package pe.edu.untels.microstar.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.microstar.entities.MovimientoInventario;
import pe.edu.untels.microstar.entities.Producto;
import pe.edu.untels.microstar.entities.Rol;
import pe.edu.untels.microstar.entities.Usuario;
import pe.edu.untels.microstar.repositories.IMovimientoInventarioRepository;
import pe.edu.untels.microstar.repositories.IProductoRepository;
import pe.edu.untels.microstar.repositories.IRolRepository;
import pe.edu.untels.microstar.repositories.IUsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Datos de prueba ficticios: roles, un usuario por rol y productos con su inventario inicial
@Component
public class DataInitializer implements CommandLineRunner {

    private final IRolRepository rolRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IProductoRepository productoRepository;
    private final IMovimientoInventarioRepository movimientoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(IRolRepository rolRepository, IUsuarioRepository usuarioRepository,
                           IProductoRepository productoRepository, IMovimientoInventarioRepository movimientoRepository,
                           PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (rolRepository.count() == 0) {
            rolRepository.save(new Rol("ADMINISTRADOR"));
            rolRepository.save(new Rol("VENDEDOR"));
            rolRepository.save(new Rol("ALMACENERO"));
        }
        if (usuarioRepository.count() == 0) {
            crearUsuario("admin", "Administrador de prueba", "ADMINISTRADOR");
            crearUsuario("vendedor", "Vendedor de prueba", "VENDEDOR");
            crearUsuario("almacenero", "Almacenero de prueba", "ALMACENERO");
        }
        if (productoRepository.count() == 0) {
            Usuario admin = usuarioRepository.findByNombreUsuario("admin").orElseThrow();
            crearProducto("PRD-001", "Laptop de prueba 15 pulgadas", "100.00", 2, 5, admin);
            crearProducto("PRD-002", "Mouse inalámbrico de prueba", "50.00", 3, 10, admin);
            crearProducto("PRD-003", "Teclado de prueba", "80.00", 3, 4, admin);
        }
    }

    private void crearUsuario(String nombre, String nombreCompleto, String rol) {
        Usuario u = new Usuario();
        u.setNombreUsuario(nombre);
        u.setContrasenaHash(passwordEncoder.encode("123456"));
        u.setNombreCompleto(nombreCompleto);
        u.setRol(rolRepository.findByNombre(rol).orElseThrow());
        u.setActivo(true);
        usuarioRepository.save(u);
    }

    // SUP-05: el stock inicial se carga como un movimiento de tipo AJUSTE "inventario inicial"
    private void crearProducto(String codigo, String nombre, String precio, int minimo, int stockInicial, Usuario usuario) {
        Producto p = new Producto(codigo, nombre, new BigDecimal(precio), minimo);
        p.setStock(stockInicial);
        productoRepository.save(p);
        MovimientoInventario m = new MovimientoInventario();
        m.setProducto(p);
        m.setUsuario(usuario);
        m.setTipo("AJUSTE");
        m.setCantidad(stockInicial);
        m.setStockResultante(stockInicial);
        m.setMotivo("inventario inicial");
        m.setFecha(LocalDateTime.now());
        movimientoRepository.save(m);
    }
}
