package edu.curtin.oose2024s1.assignment2.state;

import edu.curtin.oose2024s1.assignment2.context.*;
//State for DropOff
public class DropOffState implements BikeShopState {
    private String email;

    public DropOffState(String email) {
        this.email = email;
    }

    @Override
    public void handleAction(BikeShopContext context) {
        if (context.getBikeCount() < 100) {
            context.setServicedBikes(context.getServicedBikes() + 1);
            long currentTime = System.currentTimeMillis();
            context.addDropOff(email, currentTime);
            context.notifyObservers(new Notification<>("Bike dropped off for servicing by " + email + "\n"));
        } else {
            context.notifyObservers(new Notification<>("||FAILURE||: Not enough space for servicing \n"));
            context.incrementFailures();  // Increment failure count
        }
    }
}
