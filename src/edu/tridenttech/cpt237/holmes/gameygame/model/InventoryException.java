package edu.tridenttech.cpt237.holmes.gameygame.model;

/**
 * exception handling for an out of stock game yay an A maybe
 *
 * @author Justice Holmes
 */

public class InventoryException extends Exception {
	private static final long serialVersionUID = 1L;
	
    InventoryException(String message){
        super(message);
    }
}
