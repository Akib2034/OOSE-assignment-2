package edu.curtin.oose2024s1.assignment2;

import java.io.*;
import java.util.logging.*;

import edu.curtin.oose2024s1.assignment2.context.*;
import edu.curtin.oose2024s1.assignment2.messages.*;

/**
 * BikeShopSimulation is the main of the program where the main simuation us run.
 */
public class BikeShopSimulation {
    // Constants defining simulation parameters
    private static final int SIMULATION_SPEED = 1000;            // 1 second in real time equals 1 day in simulation
    private static final int EMPLOYEE_PAYMENT_INTERVAL = 7;      // Employee is paid every 7 days
    private static final int EMPLOYEE_SALARY = 1000;             // Employee's salary is $1000

    
    private static final Logger logger = Logger.getLogger(BikeShopSimulation.class.getName());

    
    private final BikeShopContext context;      // Context representing the state of the bike shop
    private final BikeShopRecordKeeper record;  // Record keeper for recording daily statistics
    private final BikeShopInput input;          // Input handler for processing user input

    /**
     * Constructor to initialize the simulation with the given context, record keeper, and input handler.
     */
    public BikeShopSimulation(BikeShopContext context, BikeShopRecordKeeper record, BikeShopInput input) {
        this.context = context;
        this.record = record;
        this.input = input;

        // Add the record keeper as an observer 
        context.addObserver(record);
    }

    /**
     * It runs the simulation, manages the days, employee payments,
     * processes messages, and records daily statistics.
     */
    public void runSimulation() {
        long lastTime = System.currentTimeMillis();
        int daysElapsed = 0;
        int totalMessages = 0;
        int totalFailures = 0;

        try {
            // Main loop
            while (System.in.available() == 0) {
                long currentTime = System.currentTimeMillis();

                // Check if a day has elapsed based on simulation speed
                if (currentTime - lastTime >= SIMULATION_SPEED) {
                    lastTime = currentTime;
                    daysElapsed++;

                    // Print daily statistics
                    record.printDailyStats(daysElapsed, context);

                    // Pay employee every 7 days
                    if (daysElapsed % EMPLOYEE_PAYMENT_INTERVAL == 0) {
                        context.setCashBalance(context.getCashBalance() - EMPLOYEE_SALARY);
                        record.update(new Notification<>("\nEmployee paid $" + EMPLOYEE_SALARY + ". \nNew cash balance: " + context.getCashBalance()));
                    }

                    // Process incoming message
                    String message = input.nextMessage();
                    if (message != null) {
                        totalMessages++;
                        boolean success = MessageHandler.handleIncomingMessage(context, record, message);
                        if (!success) {
                            totalFailures++;
                        }
                    }
                }

                // Sleep for 1 second 
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new AssertionError(e);
                }
            }
        } catch (IOException e) {
            
            logger.severe(() -> "Error reading user input");
        }

        // Print summary of total messages and failures
        record.printSummary(totalMessages, totalFailures, context);
    }

    /**
     * Main method to initialize and start the bike shop simulation.
     */
    public static void main(String[] args) {
        // Initialize the components of the simulation
        BikeShopContext context = new BikeShopContext();
        BikeShopRecordKeeper record = new BikeShopRecordKeeper("sim_results.txt");
        BikeShopInput input = new BikeShopInput();

        // Create and start the simulation
        BikeShopSimulation simulation = new BikeShopSimulation(context, record, input);
        simulation.runSimulation();
    }
}
