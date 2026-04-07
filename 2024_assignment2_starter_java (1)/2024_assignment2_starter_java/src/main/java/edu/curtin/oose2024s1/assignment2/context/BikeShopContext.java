package edu.curtin.oose2024s1.assignment2.context;

import java.util.*;
import java.util.logging.Logger;
import edu.curtin.oose2024s1.assignment2.state.*;

/**
 * BikeShopContext manages the state and operations of the bike shop,
 * including handling different states, notifying observers, and managing
 * bike drop-offs and pickups.
 */
public class BikeShopContext {
    
    private static final Logger logger = Logger.getLogger(BikeShopContext.class.getName());
    protected BikeShopState currentState;

    // Financial and inventory in initial state
    protected int cashBalance = 15000;
    protected int bikeCount = 50;
    protected int servicedBikes = 0;

    // Observers for the observer pattern
    protected List<BikeShopObserver<String>> observers = new ArrayList<>();

    // Map to manage drop-offs and pickups
    protected Map<String, List<Long>> dropOffs = new HashMap<>();
    protected Map<String, Integer> awaitingPickUp = new HashMap<>();
    protected int totalFailures = 0;

    // Constructor initializing the default state
    public BikeShopContext() {
        this.currentState = new DeliveryState();
    }

    // Method to add an observer
    public void addObserver(BikeShopObserver<String> observer) {
        observers.add(observer);
    }

    // Method to remove an observer
    public void removeObserver(BikeShopObserver<String> observer) {
        observers.remove(observer);
    }

    // Method to notify all observers of a change
    public void notifyObservers(Notification<String> notification) {
        for (var observer : observers) {
            observer.update(notification);
        }
    }

    // Method to set the current state of the bike shop
    public void setCurrentState(BikeShopState state) {
        this.currentState = state;
    }

    // Getter and setter for cash balance
    public int getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(int cashBalance) {
        this.cashBalance = cashBalance;
        notifyObservers(new Notification<>("Cash balance updated: " + cashBalance));
    }

    // Getter and setter for bike count
    public int getBikeCount() {
        return bikeCount;
    }

    public void setBikeCount(int bikeCount) {
        this.bikeCount = bikeCount;
        notifyObservers(new Notification<>("Bike count updated: " + bikeCount));
    }

    // Getter and setter for serviced bikes count
    public int getServicedBikes() {
        return servicedBikes;
    }

    public void setServicedBikes(int servicedBikes) {
        this.servicedBikes = servicedBikes;
        notifyObservers(new Notification<>("Serviced bikes updated: " + servicedBikes));
    }

    // Method to increment the failure count
    public void incrementFailures() {
        totalFailures++;
    }

    // Getter for total failures count
    public int getTotalFailures() {
        return totalFailures;
    }

    // Method to handle actions based on the current state
    public void handleAction() {
        currentState.handleAction(this);
    }

    // Method to add a drop-off record
    public void addDropOff(String email, long dropoffTime) {
        List<Long> dropoffTimes = dropOffs.get(email);
        if (dropoffTimes == null) {
            dropoffTimes = new ArrayList<>();
            dropOffs.put(email, dropoffTimes);
        }
        dropoffTimes.add(dropoffTime);
    }

    // Method to remove a drop-off record
    public void removeDropOff(String email, long dropoffTime) {
        List<Long> dropoffTimes = dropOffs.get(email);
        if (dropoffTimes != null) {
            dropoffTimes.remove(dropoffTime);
            if (dropoffTimes.isEmpty()) {
                dropOffs.remove(email);
            }
        }
    }

    // Method to check the pick-up status of a bike
    public int pickUpStatus(String email, long currentTime) {
        if (!awaitingPickUp.containsKey(email) && !dropOffs.containsKey(email)) {
            return 2; // No bike matching email
        }

        if (awaitingPickUp.containsKey(email)) {
            removeAwaitingPickUp(email);
            return 0; // Bike is ready and matches the email
        }

        if (dropOffs.containsKey(email)) {
            List<Long> dropoffTimes = dropOffs.get(email);
            if (!dropoffTimes.isEmpty() && (currentTime - dropoffTimes.get(0)) >= 2000) {
                removeDropOff(email, dropoffTimes.get(0));
                return 1; // Bike is serviced and ready
            } else {
                return 3; // Email matches, but bike is not yet ready
            }
        }

        // Log warning if an unhandled condition is encountered
        logger.warning(() -> "Unhandled condition in pickUpStatus method for email: " + email);
        return -1; 
    }

    // Method to pick up a bike
    public void pickUp(String email) {
        List<Long> dropoffTimes = dropOffs.get(email);
        if (dropoffTimes != null && !dropoffTimes.isEmpty()) {
            dropoffTimes.remove(0);
        }
    }

    // Method to add a bike awaiting pick-up
    public void addAwaitingPickUp(String email) {
        Integer count = awaitingPickUp.get(email);
        if (count == null) {
            awaitingPickUp.put(email, 1);
        } else {
            awaitingPickUp.put(email, count + 1);
        }
    }

    // Method to remove a bike from the awaiting pick-up list
    public void removeAwaitingPickUp(String email) {
        if (awaitingPickUp.containsKey(email)) {
            awaitingPickUp.put(email, awaitingPickUp.get(email) - 1);
            if (awaitingPickUp.get(email) <= 0) {
                awaitingPickUp.remove(email);
            }
        }
    }

    // Method to get the count of bikes awaiting pick-up
    public int getAwaitingPickUpCount() {
        int count = 0;
        for (Integer value : awaitingPickUp.values()) {
            if (value != null) {
                count += value;
            }
        }
        return count;
    }

    // Method to get the count of serviced bikes
    public int getServicedCount() {
        int count = 0;
        long currentTime = System.currentTimeMillis();
        for (List<Long> dropOffTimes : dropOffs.values()) {
            for (Long dropOffTime : dropOffTimes) {
                if (currentTime - dropOffTime >= 2000) {
                    count++;
                }
            }
        }
        return count;
    }
}
