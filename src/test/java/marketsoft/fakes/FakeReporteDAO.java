package marketsoft.fakes;

import marketsoft.dao.IReporteDAO;
import marketsoft.model.FilaReporte;
import marketsoft.model.FilaVenta;
import java.util.ArrayList;
import java.util.List;

public class FakeReporteDAO implements IReporteDAO {

    public String desdeRentabilidad, hastaRentabilidad, desdeVentas, hastaVentas;
    public List<FilaReporte> filasReporte = new ArrayList<>();
    public List<FilaVenta> filasVenta = new ArrayList<>();

    @Override
    public List<FilaReporte> rentabilidadPorRango(String desde, String hasta) {
        desdeRentabilidad = desde;
        hastaRentabilidad = hasta;
        return filasReporte;
    }

    @Override
    public List<FilaVenta> ventasConCostoPorRango(String desde, String hasta) {
        desdeVentas = desde;
        hastaVentas = hasta;
        return filasVenta;
    }
}
