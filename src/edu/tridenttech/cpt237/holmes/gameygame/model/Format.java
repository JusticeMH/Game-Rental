package edu.tridenttech.cpt237.holmes.gameygame.model;

/**
 * properly figured out enums representing game formats and titles within their respective category
 *
 * @author Justice Holmes
 */

public enum Format {
    NINTENDO(1,"Nintendo"), PS4(2,"PS4"), XBOX(3,"XBOX");

    private int id;
    private String name;

    Format(int id,String name){
        this.id = id;
        this.name = name;
    }

    public int getId(){
        return id;
    }

    public String displayName(){
        return name;
    }

    public static Format fromId(int id){
        for(Format f: values()){
            if(f.id==id){
                return f;
            }
        }
        return null;
    }
}