package edu.tridenttech.cpt237.holmes.gameygame.controller;


import edu.tridenttech.cpt237.holmes.gameygame.model.InventoryException;
import edu.tridenttech.cpt237.holmes.gameygame.view.MainView;
import edu.tridenttech.cpt237.holmes.gameygame.model.Store;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * ui data interaction handler with exception stuff
 *
 * @author Justice Holmes
 */

public class GameRentalApp extends Application {

    public static void main(String[] args){
        launch(args);
    }

    @Override
    public void start(Stage primaryStage){
        Store store = new Store();
        try{
            store.loadInventory("game_inventory.txt");
        }catch(InventoryException e){
            Stage err = new Stage();
            err.initOwner(primaryStage);
            err.initModality(Modality.APPLICATION_MODAL);
            TextArea ta = new TextArea(e.getMessage());
            ta.setEditable(false);
            err.setScene(new Scene(ta,500,200));
            err.setTitle("Inventory Error");
            err.show();
            return;
        }
        MainView view = new MainView(store);
        primaryStage.setScene(new Scene(view.getRoot(),900,600));
        primaryStage.setTitle("Game Rental");
        primaryStage.show();
    }
}
