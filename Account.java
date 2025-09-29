import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

public class Account {


    private String username; //name of user
    private int authToken; // A unique identification number of the user
    private HashMap<Integer, Message> messageBox = new HashMap<>(); // holds pairs of unique messageId and messages


    public Account() {
        this.username = "";
        this.authToken = 0;
        this.messageBox = new HashMap<>();
    }

    public Account(String username , int authToken , HashMap<Integer, Message> messageBox){
        this.username=username;
        this.authToken=authToken;
        this.messageBox = messageBox;


    }


    //Getters
    public String getUsername() {return username; }

    public int getAuthToken() { return authToken;}

    public HashMap<Integer, Message> getMessageBox() { return messageBox; }

    //Setters
    public void setUsername(String username) {this.username = username;}

    public void setAuthToken(int authToken) {this.authToken = authToken;}

    public void addMessage(Message message) {
        this.messageBox.put(message.getMessageId(), message);
    }
    
}
