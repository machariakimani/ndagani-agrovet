package com.ndaganiagrovet.pos.service;

import com.ndaganiagrovet.pos.dao.ProductDAO;
import com.ndaganiagrovet.pos.dao.SaleDAO;
import com.ndaganiagrovet.pos.dao.impl.ProductDAOImpl;
import com.ndaganiagrovet.pos.dao.impl.SaleDAOImpl;
import com.ndaganiagrovet.pos.model.Product;
import com.ndaganiagrovet.pos.rmi.HeadOfficeServer;
import com.ndaganiagrovet.pos.rmi.HeadOfficeService;
import com.ndaganiagrovet.pos.rmi.PriceUpdate;
import java.math.BigDecimal;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates synchronization between the shop database and the Head-Office RMI service.
 */
public class HeadOfficeSyncService {

    private static final String BRANCH_CODE = "NDAGANI-01";

    private final ProductDAO productDAO;
    private final SaleDAO saleDAO;
    private final String host;
    private final int port;

    public HeadOfficeSyncService() {
        this(new ProductDAOImpl(), new SaleDAOImpl(), "localhost", HeadOfficeServer.RMI_PORT);
    }

    public HeadOfficeSyncService(ProductDAO productDAO, SaleDAO saleDAO, String host, int port) {
        this.productDAO = productDAO;
        this.saleDAO = saleDAO;
        this.host = host;
        this.port = port;
    }

    /**
     * Fetches price updates from Head Office, applies them via ProductDAO, and submits today's total.
     *
     * @return a human-readable summary of the synchronization
     * @throws RemoteException   if the RMI server cannot be reached
     * @throws NotBoundException if the HeadOfficeService is not bound in the registry
     * @throws SQLException      if reading or updating the local database fails
     */
    public String synchronize() throws RemoteException, NotBoundException, SQLException {
        Registry registry = LocateRegistry.getRegistry(host, port);
        HeadOfficeService headOffice = (HeadOfficeService) registry.lookup(HeadOfficeServer.SERVICE_NAME);
        return synchronizeWith(headOffice);
    }

    /**
     * Applies price updates and submits today's daily total using an already-resolved
     * {@link HeadOfficeService} reference.
     *
     * @param headOffice the remote or local HeadOfficeService instance
     * @return a human-readable summary of the synchronization
     * @throws RemoteException if an RMI communication error occurs
     * @throws SQLException    if reading or updating the local database fails
     */
    public String synchronizeWith(HeadOfficeService headOffice) throws RemoteException, SQLException {
        List<PriceUpdate> updates = headOffice.getPriceUpdates();
        int appliedCount = 0;
        for (PriceUpdate update : updates) {
            Optional<Product> productOpt = productDAO.findById(update.getProductId());
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                product.setUnitPrice(update.getNewPrice());
                if (productDAO.update(product)) {
                    appliedCount++;
                }
            }
        }

        LocalDate today = LocalDate.now();
        BigDecimal dailyTotal = saleDAO.getDailyTotal(today);
        headOffice.submitDailyTotal(BRANCH_CODE, today, dailyTotal.doubleValue());

        return String.format("Head office sync complete: %d price update(s) applied, daily total KES %,.2f submitted.",
                appliedCount, dailyTotal);
    }
}
