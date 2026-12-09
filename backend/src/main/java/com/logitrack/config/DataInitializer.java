package com.logitrack.config;

import com.logitrack.model.*;
import com.logitrack.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository; private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository; private final InventarioRepository inventarioRepository;
    private final PasswordEncoder passwordEncoder;
    @Value("${app.admin.nombre}") private String adminNombre;
    @Value("${app.admin.apellido}") private String adminApellido;
    @Value("${app.admin.correo}") private String adminCorreo;
    @Value("${app.admin.password}") private String adminPassword;
    @Value("${app.seed-demo-data:true}") private boolean seedDemoData;
    public DataInitializer(UsuarioRepository u, BodegaRepository b, ProductoRepository p, InventarioRepository i, PasswordEncoder e) {
        this.usuarioRepository=u; this.bodegaRepository=b; this.productoRepository=p; this.inventarioRepository=i; this.passwordEncoder=e;
    }
    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByCorreo(adminCorreo.toLowerCase())) {
            Usuario admin = new Usuario(); admin.setNombre(adminNombre); admin.setApellido(adminApellido); admin.setDireccion("Sede principal");
            admin.setCorreo(adminCorreo.toLowerCase()); admin.setPassword(passwordEncoder.encode(adminPassword)); admin.setRol(Rol.ADMIN); admin.setEstado(EstadoUsuario.ACTIVO);
            usuarioRepository.save(admin);
        }
        if (!seedDemoData || bodegaRepository.count() > 0) return;
        Bodega bogota = bodega("Bodega Bogotá", "Bogotá D.C.", "Laura Gómez", "1200");
        Bodega medellin = bodega("Bodega Medellín", "Medellín, Antioquia", "Carlos Ruiz", "900");
        Bodega cali = bodega("Bodega Cali", "Cali, Valle del Cauca", "María Torres", "750");
        List<Bodega> bodegas = bodegaRepository.saveAll(List.of(bogota, medellin, cali));
        crearProducto("Portátil empresarial", "Tecnología", "4200000", 18, bodegas.get(0), 8, bodegas.get(1), 6, bodegas.get(2), 4);
        crearProducto("Monitor 24 pulgadas", "Tecnología", "680000", 7, bodegas.get(0), 3, bodegas.get(1), 2, bodegas.get(2), 2);
        crearProducto("Teclado inalámbrico", "Accesorios", "95000", 35, bodegas.get(0), 15, bodegas.get(1), 12, bodegas.get(2), 8);
        crearProducto("Mouse óptico", "Accesorios", "48000", 52, bodegas.get(0), 20, bodegas.get(1), 18, bodegas.get(2), 14);
        crearProducto("Silla ergonómica", "Mobiliario", "780000", 12, bodegas.get(0), 5, bodegas.get(1), 4, bodegas.get(2), 3);
        crearProducto("Disco SSD 1 TB", "Almacenamiento", "310000", 9, bodegas.get(0), 4, bodegas.get(1), 3, bodegas.get(2), 2);
    }
    private Bodega bodega(String nombre, String ubicacion, String encargado, String capacidad) {
        Bodega b = new Bodega(); b.setNombre(nombre); b.setUbicacion(ubicacion); b.setEncargado(encargado); b.setCapacidad(new BigDecimal(capacidad)); return b;
    }
    private void crearProducto(String nombre, String categoria, String precio, int stock, Bodega b1, int q1, Bodega b2, int q2, Bodega b3, int q3) {
        Producto p = new Producto(); p.setNombre(nombre); p.setCategoria(categoria); p.setPrecio(new BigDecimal(precio)); p.setStock(stock); p = productoRepository.save(p);
        guardarInventario(p, b1, q1); guardarInventario(p, b2, q2); guardarInventario(p, b3, q3);
    }
    private void guardarInventario(Producto p, Bodega b, int cantidad) { Inventario i = new Inventario(); i.setProducto(p); i.setBodega(b); i.setCantidad(cantidad); inventarioRepository.save(i); }
}
