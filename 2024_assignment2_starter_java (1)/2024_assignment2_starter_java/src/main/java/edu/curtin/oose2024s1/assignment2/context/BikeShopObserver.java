package edu.curtin.oose2024s1.assignment2.context;
import java.util.*;

//Observer interface
public interface BikeShopObserver<T> {
    void update(Notification<T> notification);
}
