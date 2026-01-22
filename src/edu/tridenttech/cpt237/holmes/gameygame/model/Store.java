package edu.tridenttech.cpt237.holmes.gameygame.model;

import java.io.*;
import java.util.*;

/**
 * the collection of inventory and handles inventory or rental interactions
 *
 * @author Justice Holmes
 */

public class Store {
    private List<Game> games = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();
    public static final double PRICE_PER_NIGHT = 2.0;

    public void loadInventory(String filename) throws InventoryException{
        File file = new File(filename);
        if(!file.exists()){
            throw new InventoryException("Inventory file not found: "+filename);
        }
        try(BufferedReader reader = new BufferedReader(new FileReader(file))){
            String line;
            int lineNum = 0;
            while((line = reader.readLine())!=null){
                lineNum++;
                if(line.trim().isEmpty()) continue;
                String[] parts = line.split(",",3);
                if(parts.length<3){
                    throw new InventoryException("Too few fields on line "+lineNum);
                }
                int copies;
                int formatId;
                try{
                    copies = Integer.parseInt(parts[0].trim());
                    formatId = Integer.parseInt(parts[1].trim());
                }catch(NumberFormatException e){
                    throw new InventoryException("Non-integer value on line "+lineNum);
                }
                if(copies<1) throw new InventoryException("Copies less than one on line "+lineNum);
                Format format = Format.fromId(formatId);
                if(format==null) throw new InventoryException("Unknown format id on line "+lineNum);
                String title = parts[2].trim();
                Game existing = findGame(title,format);
                if(existing!=null){
                    existing.incrementCopies(copies);
                }else{
                    games.add(new Game(title,format,copies));
                }
            }
        }catch(IOException e){
            throw new InventoryException("Error reading inventory: "+e.getMessage());
        }
        games.sort(Comparator.comparing(Game::getTitle,String.CASE_INSENSITIVE_ORDER));
    }

    private Game findGame(String title,Format format){
        for(Game g: games){
            if(g.getTitle().equalsIgnoreCase(title)&&g.getFormat()==format) return g;
        }
        return null;
    }

    public List<Game> getGames(Format filter){
        List<Game> result = new ArrayList<>();
        for(Game g: games){
            if(filter==null||g.getFormat()==filter) result.add(g);
        }
        result.sort(Comparator.comparing(Game::getTitle,String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    public Transaction createTransaction(List<Game> selected){
        Transaction tx = new Transaction();
        for(Game g:selected){
            tx.addItem(new TransactionItem(g.getTitle(),g.getFormat()));
        }
        return tx;
    }

    public void acceptTransaction(Transaction tx){
        for(TransactionItem item:tx.getItems()){
            Game g = findGame(item.getTitle(),item.getFormat());
            if(g!=null) g.decrementCopies(1);
        }
        transactions.add(tx);
    }

    public List<Transaction> getTransactions(){
        return new ArrayList<>(transactions);
    }

    public Map<Format,Integer> getDailyCountsByFormat(){
        Map<Format,Integer> map = new HashMap<>();
        for(Format f: Format.values()) map.put(f,0);
        for(Transaction t: transactions){
            for(TransactionItem item: t.getItems()){
                Format f = item.getFormat();
                map.put(f,map.getOrDefault(f,0)+1);
            }
        }
        return map;
    }

    public double getDailyTotalSales(){
        double total=0;
        for(Transaction t:transactions) total+=t.getTotal();
        return total;
    }
}