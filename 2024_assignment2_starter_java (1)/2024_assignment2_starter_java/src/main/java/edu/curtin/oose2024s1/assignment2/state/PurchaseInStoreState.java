package edu.curtin.oose2024s1.assignment2.state;
import edu.curtin.oose2024s1.assignment2.context.*;

//State for PurchaseInStore
public class PurchaseInStoreState implements BikeShopState {
    @Override
    public void handleAction(BikeShopContext context) {
        if (context.getBikeCount() > 0 && context.getServicedBikes() < context.getBikeCount()) {
            context.setBikeCount(context.getBikeCount() - 1);
            context.setCashBalance(context.getCashBalance() + 1000);
            context.notifyObservers(new Notification<>("Bike purchased in store.\n"));
        } else {
            context.notifyObservers(new Notification<>("||FAILURE||: No bikes left for in-store purchase\n"));
            context.incrementFailures();  // Increment failure count
        }
    }
}
