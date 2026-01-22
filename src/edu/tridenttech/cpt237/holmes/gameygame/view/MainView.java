package edu.tridenttech.cpt237.holmes.gameygame.view;

import edu.tridenttech.cpt237.holmes.gameygame.model.Transaction;
import edu.tridenttech.cpt237.holmes.gameygame.model.TransactionItem;
import edu.tridenttech.cpt237.holmes.gameygame.model.Store;
import edu.tridenttech.cpt237.holmes.gameygame.model.Game;
import edu.tridenttech.cpt237.holmes.gameygame.model.Format;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.util.*;

/**
 * base window ui creation displaying available games and possible event inputs
 *
 * @author Justice holmes
 */

public class MainView {
    private Store store;
    private BorderPane root = new BorderPane();
    private ObservableList<Game> games = FXCollections.observableArrayList();
    private ObservableList<Game> cart = FXCollections.observableArrayList();

    public MainView(Store store){
        this.store = store;
        initUi();
        loadGames(null);
    }

    public BorderPane getRoot(){
        return root;
    }

    private void initUi(){
        ChoiceBox<String> filter = new ChoiceBox<>();
        filter.getItems().addAll("All",Format.NINTENDO.displayName(),Format.PS4.displayName(),Format.XBOX.displayName());
        filter.setValue("All");

        ListView<Game> gameList = new ListView<>(games);
        gameList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        gameList.setCellFactory(lv->new GameCell());

        ListView<Game> cartList = new ListView<>(cart);
        cartList.setCellFactory(lv->new GameCell());

        Button addButton = new Button("Add to Cart");
        Button removeButton = new Button("Remove from Cart");
        Button checkoutButton = new Button("Checkout");
        Button viewTransactionsButton = new Button("View Transactions");
        Button viewByFormatButton = new Button("Daily by Format");

        addButton.setOnAction(e->{
            List<Game> selected = new ArrayList<>(gameList.getSelectionModel().getSelectedItems());
            for(Game g:selected){
                if(!g.isAvailable()) continue;
                boolean alreadyInCart=false;
                for(Game c:cart){
                    if(c.getTitle().equalsIgnoreCase(g.getTitle())&&c.getFormat()==g.getFormat()){
                        alreadyInCart=true; break;
                    }
                }
                if(!alreadyInCart) cart.add(new Game(g.getTitle(),g.getFormat(),1));
            }
        });

        removeButton.setOnAction(e->{
            List<Game> selected = new ArrayList<>(cartList.getSelectionModel().getSelectedItems());
            cart.removeAll(selected);
        });

        checkoutButton.setOnAction(e->{
            if(cart.isEmpty()){
                Stage none = new Stage();
                none.initModality(Modality.APPLICATION_MODAL);
                TextArea ta = new TextArea("Cart is empty");
                ta.setEditable(false);
                Scene s = new Scene(ta,300,100);
                none.setScene(s);
                none.show();
                return;
            }
            Transaction tx = store.createTransaction(cart);
            Stage receipt = new Stage();
            receipt.initModality(Modality.APPLICATION_MODAL);
            receipt.setTitle("Receipt");
            VBox vb = new VBox(10);
            vb.setPadding(new Insets(10));
            TextArea ta = new TextArea(buildReceipt(tx));
            ta.setEditable(false);
            HBox hb = new HBox(10);
            Button accept = new Button("Accept");
            Button cancel = new Button("Cancel");
            hb.getChildren().addAll(accept,cancel);
            vb.getChildren().addAll(ta,hb);
            Scene s = new Scene(vb,400,400);
            receipt.setScene(s);
            accept.setOnAction(ae->{
                store.acceptTransaction(tx);
                cart.clear();
                loadGames(filter.getValue().equals("All")?null:Format.valueOf(filter.getValue().toUpperCase()));
                receipt.close();
            });
            cancel.setOnAction(ae->receipt.close());
            receipt.show();
        });

        viewTransactionsButton.setOnAction(e->showTransactions());
        viewByFormatButton.setOnAction(e->showDailyByFormat());
        filter.setOnAction(e->loadGames(filter.getValue().equals("All")?null:Format.valueOf(filter.getValue().toUpperCase())));

        VBox left = new VBox(10,new Label("Filter:"),filter,gameList,addButton);
        left.setPadding(new Insets(10));
        VBox right = new VBox(10,new Label("Cart:"),cartList,removeButton,checkoutButton,viewTransactionsButton,viewByFormatButton);
        right.setPadding(new Insets(10));
        root.setLeft(left);
        root.setRight(right);
    }

    private void loadGames(Format filter){
        games.clear();
        games.addAll(store.getGames(filter));
    }

    private String buildReceipt(Transaction tx){
        StringBuilder sb = new StringBuilder();
        DecimalFormat df = new DecimalFormat("0.00");
        for(TransactionItem item:tx.getItems()) sb.append(item.toReceiptLine()).append("\n");
        sb.append("Total ").append(df.format(tx.getTotal())).append("\n");
        return sb.toString();
    }

    private void showTransactions(){
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        VBox vb = new VBox(10);
        vb.setPadding(new Insets(10));
        TextArea ta = new TextArea(buildTransactionsText());
        ta.setEditable(false);
        vb.getChildren().addAll(ta);
        Scene sc = new Scene(vb,500,600);
        s.setScene(sc);
        s.setTitle("Daily Transactions");
        s.show();
    }

    private String buildTransactionsText(){
        StringBuilder sb = new StringBuilder();
        DecimalFormat df = new DecimalFormat("0.00");
        for(Transaction t:store.getTransactions()){
            for(TransactionItem item:t.getItems()) sb.append(item.toReceiptLine()).append("\n");
            sb.append("Total ").append(df.format(t.getTotal())).append("\n\n");
        }
        sb.append("Daily Total ").append(df.format(store.getDailyTotalSales())).append("\n");
        return sb.toString();
    }

    private void showDailyByFormat(){
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        VBox vb = new VBox(10);
        vb.setPadding(new Insets(10));
        TextArea ta = new TextArea(buildDailyByFormatText());
        ta.setEditable(false);
        vb.getChildren().addAll(ta);
        Scene sc = new Scene(vb,500,600);
        s.setScene(sc);
        s.setTitle("Daily by format");
        s.show();
    }
    
    /**
     * rented games sorted by type
     *
     * summarizes game, type(nintendo, xbox, etc) how many and cost
     */

    private String buildDailyByFormatText(){
        StringBuilder sb = new StringBuilder();
        Map<Format,List<String>> map = new HashMap<>();
        for(Format f:Format.values()) map.put(f,new ArrayList<>());
        for(Transaction t:store.getTransactions()){
            for(TransactionItem item:t.getItems()){
                map.get(item.getFormat()).add(item.getTitle());
            }
        }
        for(Format f: Format.values()){
            sb.append(f.displayName()).append(":\n");
            Map<String,Integer> counts = new HashMap<>();
            for(String title:map.get(f)) counts.put(title,counts.getOrDefault(title,0)+1);
            int total=0;
            List<String> titles = new ArrayList<>(counts.keySet());
            Collections.sort(titles,String.CASE_INSENSITIVE_ORDER);
            for(String t: titles){
                int c = counts.get(t);
                sb.append(t).append(" ").append(c).append("\n");
                total+=c;
            }
            sb.append("Total ").append(total).append("\n\n");
        }
        return sb.toString();
    }
}
