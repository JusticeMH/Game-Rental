package edu.tridenttech.cpt237.holmes.gameygame.model;

import java.text.DecimalFormat;

/**
 * game details handling
 *
 * @author Justice Holmes
 */

public class Game {
    private String title;
    private Format format;
    private int copiesAvailable;

    public Game(String title, Format format, int copies){
        this.title = title;
        this.format = format;
        this.copiesAvailable = copies;
    }

    public String getTitle(){
        return title;
    }

    public Format getFormat(){
        return format;
    }

    public int getCopiesAvailable(){
        return copiesAvailable;
    }

    public boolean isAvailable(){
        return copiesAvailable > 0;
    }

    public void decrementCopies(int n){
        if(n<0) return;
        copiesAvailable = Math.max(0,copiesAvailable-n);
    }

    public void incrementCopies(int n){
        if(n<0) return;
        copiesAvailable += n;
    }

    public String toDisplayString(){
        DecimalFormat df = new DecimalFormat("0.00");
        return title + " " + format.displayName() + " " + df.format(Store.PRICE_PER_NIGHT);
    }

    @Override
    public String toString(){
        return toDisplayString();
    }
}
