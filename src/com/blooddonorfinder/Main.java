package com.blooddonorfinder;

import com.blooddonorfinder.service.DonorService;
import com.blooddonorfinder.service.RequestService;
import com.blooddonorfinder.ui.LoginFrame;
import com.blooddonorfinder.util.FileManager;
import javax.swing.SwingUtilities;

/**
 * Application entry point for the Blood Donor Finder Swing desktop application.
 */
public class Main {

    public static void main(String[] args) {
        FileManager fileManager = new FileManager();
        DonorService donorService = new DonorService(fileManager);
        RequestService requestService = new RequestService(fileManager);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            donorService.saveToFile();
            requestService.saveToFile();
        }));

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(fileManager, donorService, requestService);
            loginFrame.setVisible(true);
        });
    }
}
