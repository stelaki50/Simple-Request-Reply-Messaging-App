
public class Message {

    private static int counter = 0; // gives values to unique messageID every time a message is created

    private boolean isRead;  // Indicates whether the message already has be read
    private String sender; // The sender of the message
    private String receiver; // The recipient of the message
    private String body; // The text of the message
    private int messageId; // Unique ID for each message
 
    public Message(){
        isRead=false;
        this.sender=null;
        this.receiver=null;
        this.body=null;
        this.messageId = ++counter;
    }

    public Message(String sender , String receiver ,String body, int messageId){
        isRead=false;
        this.sender=sender;
        this.receiver=receiver;
        this.body=body;
        this.messageId = ++counter;

    }

    //Setters
    public void setIsRead(boolean isRead){ this.isRead = isRead; }

    public void setSender(String sender){ this.sender = sender; }

    public void setReceiver(String receiver){ this.receiver = receiver; }

    public void setBody(String body){ this.body = body; }


    //Getters

    public String getSender() {return sender; }

    public String getReceiver(){return receiver; }
 
    public String getBody(){return body; }

    public boolean getIsRead(){return isRead; }

    public int getMessageId(){return messageId;}


}