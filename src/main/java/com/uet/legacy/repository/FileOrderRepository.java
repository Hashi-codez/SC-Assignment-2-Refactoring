package com.uet.legacy.repository;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

/** Saves each order as one line in a text log file. */
public class FileOrderRepository implements OrderRepository {

    private String filePath;

    public FileOrderRepository(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() { return filePath; }

    public void setFilePath(String filePath) { this.filePath = filePath; }

    @Override
    public void save(String email, double payableAmount, String status) {
        try (FileWriter writer = new FileWriter(filePath, true)) {
            writer.write(LocalDateTime.now() + " | Order for: " + email + " | Payable: PKR "
                    + payableAmount + " | Status: " + status + "\n");
        } catch (IOException e) {
            System.out.println("Failed to write order log: " + e.getMessage());
        }
    }
}
