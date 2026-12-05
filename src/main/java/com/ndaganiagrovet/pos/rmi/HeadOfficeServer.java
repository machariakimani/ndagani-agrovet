package com.ndaganiagrovet.pos.rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Standalone RMI server program that registers {@link HeadOfficeService} on port 1099.
 */
public class HeadOfficeServer {

    public static final int RMI_PORT = 1099;
    public static final String SERVICE_NAME = "HeadOfficeService";

    public static void main(String[] args) {
        try {
            HeadOfficeService service = new HeadOfficeServiceImpl();
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVICE_NAME, service);
            System.out.println("HeadOfficeServer started on RMI port " + RMI_PORT
                    + " (bound as '" + SERVICE_NAME + "').");
        } catch (RemoteException e) {
            System.err.println("Failed to start HeadOfficeServer: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
