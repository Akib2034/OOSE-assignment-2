package edu.curtin.oose2024s1.assignment2.state;
import edu.curtin.oose2024s1.assignment2.context.*;


//State for Delivery
public class DeliveryState implements BikeShopState {
    @Override
    public void handleAction(BikeShopContext context) {
        if (context.getBikeCount() <= 90) {
            if (context.getCashBalance() >= 10000) {
                context.setBikeCount(context.getBikeCount() + 10);
                context.setCashBalance(context.getCashBalance() - 5000);
                context.notifyObservers(new Notification<>("10 bikes delivered.\n"));
            } else {
                context.notifyObservers(new Notification<>("||FAILURE||: Not enough cash for delivery\n"));
                context.incrementFailures();  // Increment failure count
            }
        } else {
            context.notifyObservers(new Notification<>("||FAILURE||: Not enough space for delivery\n"));
            context.incrementFailures();  // Increment failure count
        }
    }
}
