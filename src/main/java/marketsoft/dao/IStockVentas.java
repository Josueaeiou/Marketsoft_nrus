package marketsoft.dao;

import java.sql.Connection;
import java.sql.SQLException;

/** Operaciones de stock que necesita una venta (VentaDAO depende de este contrato, no de ProductoDAO). */
public interface IStockVentas {

    /** Descuenta stock dentro de la transacción de venta ya abierta. */
    void descontarStock(Connection conn, int idProducto, int cantidad) throws SQLException;

    /** Devuelve stock (por ejemplo, al eliminar una venta). */
    boolean aumentarStock(int idProducto, int cantidad);
}
