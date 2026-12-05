package com.ndaganiagrovet.pos.rmi;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RMI implementation of {@link HeadOfficeService} running at Chuka town head office.
 */
public class HeadOfficeServiceImpl extends UnicastRemoteObject implements HeadOfficeService {

    private final Map<String, Double> submittedTotals = new ConcurrentHashMap<>();

    public HeadOfficeServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public List<PriceUpdate> getPriceUpdates() throws RemoteException {
        return List.of(
                new PriceUpdate(1, "DAP Fertiliser 50kg", new BigDecimal("3700.00")),
                new PriceUpdate(2, "CAN Fertiliser 50kg", new BigDecimal("3150.00")),
                new PriceUpdate(5, "Hybrid Maize Seeds H614 2kg", new BigDecimal("700.00"))
        );
    }

    @Override
    public void submitDailyTotal(String branchCode, LocalDate date, double total) throws RemoteException {
        String key = branchCode + ":" + date;
        submittedTotals.put(key, total);
        System.out.printf("[HeadOffice] Received daily total for %s on %s: KES %,.2f%n",
                branchCode, date, total);
    }
}
