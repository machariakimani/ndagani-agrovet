package com.ndaganiagrovet.pos.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

/**
 * Remote interface for the Chuka town Head-Office synchronization service.
 */
public interface HeadOfficeService extends Remote {

    /**
     * Retrieves pending product price updates from head office.
     *
     * @return list of immutable PriceUpdate objects
     * @throws RemoteException if an RMI communication error occurs
     */
    List<PriceUpdate> getPriceUpdates() throws RemoteException;

    /**
     * Submits a shop's daily sales total to head office.
     *
     * @param branchCode identifier for the branch (e.g., "NDAGANI-01")
     * @param date       the sales date
     * @param total      total sales revenue in KES
     * @throws RemoteException if an RMI communication error occurs
     */
    void submitDailyTotal(String branchCode, LocalDate date, double total) throws RemoteException;
}
