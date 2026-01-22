package edu.tridenttech.cpt237.holmes.gameygame.view;

import edu.tridenttech.cpt237.holmes.gameygame.model.Game;
import javafx.scene.control.ListCell;

/**
 * view for each mutable game record
 *
 * @author Justice Holmes
 */

public class GameCell extends ListCell<Game> {
    @Override
    protected void updateItem(Game item, boolean empty){
        super.updateItem(item,empty);
        if(empty||item==null){
            setText(null);
        }else{
            setText(item.toDisplayString()+(item.isAvailable()?"":" (unavailable)"));
        }
    }
}
