package edu.curtin.oose2024s1.assignment2.messages;
import java.util.logging.*;
import edu.curtin.oose2024s1.assignment2.state.*;
import edu.curtin.oose2024s1.assignment2.context.*;
import edu.curtin.oose2024s1.assignment2.BikeShopRecordKeeper;

/**
 * The MessageHandler class is responsible for handling incoming messages,
 * parsing them, creating corresponding states, and executing actions on the bike shop context.
 */

public class MessageHandler {
    private static final Logger logger= Logger.getLogger(MessageHandler.class.getName());
    public static boolean handleIncomingMessage(BikeShopContext context, BikeShopRecordKeeper record, String message) {
        // Split the message into parts
        String[] parts = message.split(" ");
        String action = parts[0];
        String email = parts.length > 1 ? parts[1] : "";
        boolean success = true;

        try {
            BikeShopState state = StateFactory.createState(action, email);
            context.setCurrentState(state);
            context.handleAction();
            record.update(new Notification<>("Action executed: " + action + "\n"));
        } catch (IllegalArgumentException e) {
            success = false;
            record.update(new Notification<>("Invalid message: " + message + " FAILURE: " + e.getMessage()));
            logger.warning(()->"Invalid message: " + message + " FAILURE: " + e.getMessage());
        }

        return success;
    }
}
