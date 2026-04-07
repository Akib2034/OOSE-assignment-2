package edu.curtin.oose2024s1.assignment2.state;
import java.util.logging.*;
import edu.curtin.oose2024s1.assignment2.context.*;
//State for PickUp
public class PickUpState implements BikeShopState {
    private String email;
    private static final Logger logger = Logger.getLogger(PickUpState.class.getName());

    public PickUpState(String email) {
        this.email = email;
    }

    @Override
    public void handleAction(BikeShopContext context) {
        long currentTime = System.currentTimeMillis();
        int pickupResult = context.pickUpStatus(email, currentTime);

        switch (pickupResult) {
            case 0:
                // Bike purchased online and ready for pickup
                context.removeAwaitingPickUp(email); // Decrement awaiting pickup count
                context.notifyObservers(new Notification<>("Bike purchased online by " + email + " picked up.\n"));
                break;
            case 1:
                // Bike being serviced and ready
                context.setBikeCount(context.getBikeCount() - 1); // Deduct bike count
                context.setServicedBikes(context.getServicedBikes() - 1);
                
                context.setCashBalance(context.getCashBalance() + 100);
                context.notifyObservers(new Notification<>("Bike serviced and picked up by " + email + "\n"));
                break;
            case 2:
                // No bike matching customer email
                context.incrementFailures();  // Increment failure count
                context.notifyObservers(new Notification<>("||FAILURE||: No bike matching customer email " + email + "\n"));
                break;
            case 3:
                // Email matches but bike is not yet ready
                context.incrementFailures();  // Increment failure count
                context.notifyObservers(new Notification<>("||FAILURE||: Bike not ready for pickup by " + email + "\n"));
                break;
            default:
                
                logger.warning(()-> "Unhandled condition in pickupResult: " + pickupResult);
        }
    }
}
