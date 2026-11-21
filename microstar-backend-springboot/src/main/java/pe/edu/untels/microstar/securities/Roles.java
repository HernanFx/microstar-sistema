package pe.edu.untels.microstar.securities;

// HU-04: roles del sistema y combinaciones usadas en @PreAuthorize (matriz de permisos del punto 2.3)
public final class Roles {

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String VENDEDOR = "VENDEDOR";
    public static final String ALMACENERO = "ALMACENERO";

    public static final String SOLO_ADMIN = "hasAuthority('ADMINISTRADOR')";
    public static final String ADMIN_ALMACEN = "hasAnyAuthority('ADMINISTRADOR','ALMACENERO')";
    public static final String ADMIN_VENTAS = "hasAnyAuthority('ADMINISTRADOR','VENDEDOR')";
    public static final String TODOS = "hasAnyAuthority('ADMINISTRADOR','VENDEDOR','ALMACENERO')";

    private Roles() {
    }
}
