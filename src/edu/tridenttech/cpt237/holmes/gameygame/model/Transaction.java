package edu.tridenttech.cpt237.holmes.gameygame.model;

import java.util.ArrayList;
import java.util.List;


/**
 * tracks transaction and handles receipt operation
 *
 * @author Justice Holmes
 */

public class Transaction {
    private List<TransactionItem> items = new ArrayList<>();

    public void addItem(TransactionItem item){
        items.add(item);
    }

    public List<TransactionItem> getItems(){
        return new ArrayList<>(items);
    }

    public double getTotal(){
        return items.size() * Store.PRICE_PER_NIGHT;
    }

    public int getCount(){
        return items.size();
    }
}
