package edu.curtin.oose2024s1.assignment2.state;
import edu.curtin.oose2024s1.assignment2.context.*;

//State for PurchaseOnline
public class PurchaseOnlineState implements BikeShopState {
    private String email;

    public PurchaseOnlineState(String email) {
        this.email = email;
    }

    @Override
    public void handleAction(BikeShopContext context) {
        if (context.getBikeCount() > 0 && context.getServicedBikes() < context.getBikeCount()) {
            context.setBikeCount(context.getBikeCount() - 1);
            context.setCashBalance(context.getCashBalance() + 1000);
            context.addAwaitingPickUp(email);
            context.notifyObservers(new Notification<>("Bike purchased online by " + email + "\n"));
        } else {
            context.notifyObservers(new Notification<>("||FAILURE||: No bikes left for online purchase\n"));
            context.incrementFailures();  // Increment failure count
        }
    }
}

