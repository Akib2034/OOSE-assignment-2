package edu.curtin.oose2024s1.assignment2.messages;

import java.util.logging.Logger;
import edu.curtin.oose2024s1.assignment2.state.*;
/* 
This Factory is is used to create instances of BikeShopStates based on different actions
 
*/
public class StateFactory {
    private static final Logger logger = Logger.getLogger(StateFactory.class.getName());

    public static BikeShopState createState(String action, String email) {
        switch (action) {
            case "DELIVERY":
                return new DeliveryState();
            case "DROP-OFF":
                return new DropOffState(email);
            case "PURCHASE-ONLINE":
                return new PurchaseOnlineState(email);
            case "PURCHASE-IN-STORE":
                return new PurchaseInStoreState();
            case "PICK-UP":
                return new PickUpState(email);
            default:
                logger.severe(() -> "Invalid action: " + action);
                throw new IllegalArgumentException("Invalid action: " + action);
        }
    }
}
