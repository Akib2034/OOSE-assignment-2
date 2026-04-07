package edu.curtin.oose2024s1.assignment2;
import java.io.*;
import java.util.logging.*;

import edu.curtin.oose2024s1.assignment2.context.*;
import edu.curtin.oose2024s1.assignment2.messages.*;

// Observer class that keeps records of notifications and daily statistics
public class BikeShopRecordKeeper implements BikeShopObserver<String> {
    // Logger instance
    private static final Logger LOGGER = Logger.getLogger(BikeShopRecordKeeper.class.getName());

    private PrintWriter writer;
    protected int totalFailures = 0;

    public BikeShopRecordKeeper(String filename) {
        try {
            writer = new PrintWriter(new BufferedWriter(new FileWriter(filename, true)));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error initializing record keeper", e);
            throw new IllegalStateException("Cannot initialize record keeper", e);
        }
    }

    @Override
    public void update(Notification<String> notification) {
        String message = notification.getMessage();
        System.out.println(message);
        writer.println(message);
        writer.flush();
    }

    // Method to print daily statistics
    public void printDailyStats(int daysElapsed, BikeShopContext context) {
        String stats = "=====Day " + daysElapsed + "=====\nCash balance = $" + context.getCashBalance() +
                       "\nBikes available = " + context.getBikeCount() +
                       "\nBikes being serviced = " + context.getServicedBikes() +
                       "\nOnline purchased bikes awaiting pickup = " + context.getAwaitingPickUpCount() +
                       "\nServiced bikes awaiting pickup = " + context.getServicedCount();
                        update(new Notification<>(stats));
    }
    // Method to print a summary of total messages and failures
    public void printSummary(int totalMessages, int totalFailures, BikeShopContext context) {
        String summary = "\nTotal messages: " + totalMessages + "\nTotal failures: " + (totalFailures + context.getTotalFailures());
        update(new Notification<>(summary));
        closeWriter();
    }

    public void incrementFailures() {
        totalFailures++;
    }

    private void closeWriter() {
        if (writer != null) {
            writer.close();
        }
    }
}

