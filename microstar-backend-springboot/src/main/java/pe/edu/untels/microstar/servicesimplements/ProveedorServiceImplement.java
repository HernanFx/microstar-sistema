package pe.edu.untels.microstar.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.untels.microstar.dtos.ConsultaRucDTO;
import pe.edu.untels.microstar.entities.Proveedor;
import pe.edu.untels.microstar.exceptions.BusinessRuleException;
import pe.edu.untels.microstar.integrations.ConsultaRucClient;
import pe.edu.untels.microstar.repositories.IProveedorRepository;
import pe.edu.untels.microstar.servicesinterfaces.IProveedorService;

import java.util.List;

@Service
public class ProveedorServiceImplement implements IProveedorService {

    private final IProveedorRepository pR;
    private final ConsultaRucClient consultaRucClient;

    public ProveedorServiceImplement(IProveedorRepository pR, ConsultaRucClient consultaRucClient) {
        this.pR = pR;
        this.consultaRucClient = consultaRucClient;
    }

    @Override
    public List<Proveedor> list() {
        return pR.findAllByOrderByRazonSocialAsc();
    }

    // HU-21: el RUC no se puede repetir
    @Override
    public Proveedor insert(Proveedor proveedor) {
        if (pR.existsByRuc(proveedor.getRuc())) {
            throw new BusinessRuleException("Ya existe un proveedor con el RUC " + proveedor.getRuc());
        }
        return pR.save(proveedor);
    }

    // HU-22
    @Override
    public ConsultaRucDTO consultarRuc(String ruc) {
        if (ruc == null || !ruc.matches("\\d{11}")) {
            return new ConsultaRucDTO(false, ruc, null, "El RUC debe tener 11 dígitos.");
        }
        return consultaRucClient.consultar(ruc);
    }
}
