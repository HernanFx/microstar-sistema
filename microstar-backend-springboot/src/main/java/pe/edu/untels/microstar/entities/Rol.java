package pe.edu.untels.microstar.entities;

import jakarta.persistence.*;

// Tabla roles: ADMINISTRADOR, VENDEDOR o ALMACENERO (punto 4.3.7 del trabajo)
@Entity
@Table(name = "roles")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Short idRol;

    @Column(name = "nombre", nullable = false, unique = true, length = 20)
    private String nombre;

    public Rol() {
    }

    public Rol(String nombre) {
        this.nombre = nombre;
    }

    public Short getIdRol() {
        return idRol;
    }

    public void setIdRol(Short idRol) {
        this.idRol = idRol;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
