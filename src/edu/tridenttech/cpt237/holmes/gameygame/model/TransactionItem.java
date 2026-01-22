package edu.tridenttech.cpt237.holmes.gameygame.model;

import java.text.DecimalFormat;

/**
 * individual item within a transaction 
 *
 * @author Justice Holmes
 */

public class TransactionItem {
    private String title;
    private Format format;

    public TransactionItem(String title, Format format){
        this.title = title;
        this.format = format;
    }

    public String getTitle(){
        return title;
    }

    public Format getFormat(){
        return format;
    }

    public String toReceiptLine(){
        DecimalFormat df = new DecimalFormat("0.00");
        return title + " " + format.displayName() + " " + df.format(Store.PRICE_PER_NIGHT);
    }
}