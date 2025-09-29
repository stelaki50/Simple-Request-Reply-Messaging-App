import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Server implements Runnable{

        private ServerSocket server = null;
        private HashMap <Integer, Account> users; //HashMap that holds pairs of integer:AuthToken and Account:account of users
        private boolean done;
        private ExecutorService pool;
        private int port;

        public Server(int port){
            users = new HashMap<>();
            done=false;
            this.port=port;
        }

        @Override //this function will strat running the server
        public void run(){

            try{
                server = new ServerSocket(port); // create a Socket object to communicate with clients 
                pool=Executors.newCachedThreadPool();
            }catch(IOException e){
              closeServerSocket();
            }
            
            try{
                while(!done){
                  
                    Socket client = server.accept();
                    ConnectionHandler handler = new ConnectionHandler(client);
                    pool.execute(handler);                    
                }

            }catch(IOException e){
                closeServerSocket();
            }
            
        }

        //this function closes the server
        public void closeServerSocket(){
            try{
                if(server!=null){
                    server.close();
                }

            }catch(IOException e){
                e.printStackTrace();
               
            }
        }

        class ConnectionHandler implements Runnable{

           
            private Socket client;
            private BufferedReader in;
            private PrintWriter out;
            private String userName;
            private int fn_id;
            private String messageBody;
            private String recipient;
            private int messageId;
            private int authToken;


            public ConnectionHandler(Socket client){
                this.client=client;
            }

            @Override
            public void run() {
                 try {

                    in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                    out = new PrintWriter(client.getOutputStream(),true);
        
                    boolean authTokenExist=false;
                    
                    this.fn_id = Integer.parseInt(in.readLine()); // Read fn_id from client
                    
                    //Checking what operation the client wants to do
                    if(fn_id==1){
                        
                        this.userName = in.readLine(); //Read username
                        int id =createAccount(userName);
                        if(id!=-1){
                            System.out.println("OK");
                            out.println(userName + " connected with id " + id); //Respond back to client
                         
                        }

                    }
                    else{

                        this.authToken=Integer.parseInt(in.readLine());
                        //Check if the authToken belongs to a existing user
                        for(Account user : users.values()){

                            if (authToken==user.getAuthToken()) { 
                                authTokenExist = true;
                                break;
                                
                            }
                        }
                        if(authTokenExist==false){                        
                                out.println("Invalid Auth Token");
                                return;
                        }
                    
                    if(fn_id==2){
                        showUsers();
                        System.out.println("Users shown"); //Respond back to client
                    }
                    else if(fn_id==3){
                        
                        this.messageBody=in.readLine();
                        this.recipient=in.readLine();
                        boolean messageSend = sendMessage(messageBody,recipient,authToken);

                        if(messageSend==false){
                           out.println("The user does not exist.");
                        }
                         else{
                            System.out.println("OK"); //Response on the server console
                            out.println("message sent successfully"); //Response on the client console
                         }

                    }
                    else if(fn_id==4){
                        
                        boolean messages=showMessages(authToken);
                        if(messages){
                            System.out.println("Messages shown");  // Updates the server 
                        }
                        else{
                            System.out.println("Messages did not shown"); // Updates the server 
                        }
                        
                    }
                    else if(fn_id==5){

                        this.messageId = Integer.parseInt(in.readLine());
                        boolean message=showSingleMessage(messageId,authToken);
                        if(message){
                            System.out.println("Single message shown"); 
                        }
                        else{
                            System.out.println("The message did not shown");
                        }
                    }
                    else if (fn_id==6){

                        this.messageId = Integer.parseInt(in.readLine());
                        boolean delete = deleteMessage(messageId,authToken);
                        if(delete){
                            out.println("Message deleted"); 
                        }
                        else{
                            out.println("the message was not deleted"); 
                            
                        }


                    }
                }        
                }
                 catch(IOException e){
                    e.printStackTrace();
                }finally {
                    try {
                        client.close();//Close the client socket after communication
                    }catch (IOException e) {
                        e.printStackTrace();
                    }
                }

            }  
         

            //DeleteMessage (FN_ID: 6)
            public boolean deleteMessage(int messageId ,int authToken){

                Account user = users.get(authToken);
                for (Message message : user.getMessageBox().values() ){
                    if(message.getMessageId()==messageId){
                        user.getMessageBox().remove(messageId);
                        System.out.println("OK");
                        return true;
                    }
                }

                System.out.println("Message does not exist");
                return false;

            }

            //ReadMessage (FN_ID: 5)
            public boolean showSingleMessage(int messageId ,int authToken){

                Account user= users.get(authToken);
                for (Message message : user.getMessageBox().values() ){
                    if(message.getMessageId()==messageId){
                        out.println("(" + message.getSender() + ")" + message.getBody()); 
                        message.setIsRead(true);
                        return true;
                    }
                }

                out.println("Message ID does not exist");
                return false;
                

            }

            //Show Inbox (FN_ID: 4)
            public boolean showMessages(int authToken){

                                
                Account user= users.get(authToken);
                out.println("The messageBox of user : " + user.getUsername());
               if (user == null) {
                   out.println("User not found.");
                    return false;
                }
                               
                 if (user.getMessageBox().isEmpty()) {
                    out.println("No messages to display.");
                    return false;
                }

                for (Message message : user.getMessageBox().values() ){
                    if(message.getIsRead()== false)
                        out.println(message.getMessageId() + ". from: " + message.getSender() + " * ");
                    
                    else
                        out.println(message.getMessageId() + ". from: " + message.getSender() );
                }

                return true;

            }


            //Send Message (FN_ID: 3)
            public boolean sendMessage(String message,String recipient,int authToken){
                //this function sends a message to a spesific recipient

                //check if the user we want to send the message exists
                boolean userExist=false;
                
                    for(Account user : users.values()){
                        if (user.getUsername().equals(recipient)){

                            userExist=true;
                            break;
                            }
                    }

                if(userExist==false){
                        return false;
                    }
                else{

                    for(Account user : users.values()){
                        if (user.getUsername().equals(recipient)){

                            Message messageToSend = new Message(); //creating a new message
                            messageToSend.setIsRead(false); //by default the message has not been read
                            messageToSend.setBody(message);
                            messageToSend.setReceiver(recipient);
                            Account sender = users.get(authToken);
                            messageToSend.setSender(sender.getUsername());
                            user.addMessage(messageToSend);
                            break;
                           
                        }
                    }

                 return true;
                }
            }
            
            //Show Accounts (FN_ID: 2)
            public void showUsers(){
                //this functions shows all users of the system
                 int counter=1;
                        
                        if(users.isEmpty()){
                            out.println("No users yet");
                        }
                        else{
                            out.println("The users : ");
                            for(Account user : users.values()){
                                  out.println(counter + ". " + user.getUsername());
                                    counter=counter+1;
                                }
                        }
            }


            //Create Account (FN_ID: 1)
            public int createAccount(String username){
                //this function creates a new user
                if(username!=null){
                    
                    if (!username.matches("[a-zA-Z]+")) {
                        out.println("Invalid Username");
                        
                    }
                    else{
                        //cheking if the user already exists
                        boolean userExist=false;
                        while(userExist==false){
                             for(Account user : users.values()){
                                  if (user.getUsername().equals(username)){

                                    out.println("Sorry, the user already exists");
                                    userExist=true;

                                    }
                            }

                            break;

                        }

                        if(userExist==false){
                            Account user= new Account(); // creating a new user
                            user.setUsername(username); // set the username  
                            int authToken=generateAuthToken();//generate a unique authToken                     
                            user.setAuthToken(authToken); // set the authToken
                            users.put(authToken,user); // add the new user

                            return authToken;

                        }
                    }
                }

                return -1; //the user is null
            }


            public int generateAuthToken(){
                //this function generates a unique authToken for every user
                     
                        int  id = (int) (Math.random()*501); // Generate a random ID between 0 and 500
                        boolean id_exist = false;
                        boolean repeat=true; //repeat if the random authToken already exists
                        int count=0;

                        while(repeat){
                            for (Account user : users.values()) {
                                if (user.getAuthToken() == id) {
                                    id_exist = true; // An existing user has this ID
                                    break;
                                }
                            }

                            if(id_exist==false){
                                repeat=false;
                            }
                            count=count+1;
                            if(count>500){
                                return -1;
                            }

                            
                            
                        }
                   
                    return id;

               }
            
        }
        
        public static void main(String[] args) {
        
            if (args.length != 1) {
             System.out.println("Usage: java Server <port number>");
             return;
            }

            int port = Integer.parseInt(args[0]);
            Server serverInstance = new Server(port);
            Thread serverThread = new Thread(serverInstance);
            serverThread.start();
        }
    
}





        









