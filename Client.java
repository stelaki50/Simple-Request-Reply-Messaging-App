import java.io.*;
import java.net.Socket;

public class Client implements Runnable{

        private Socket socketClient=null;
        private BufferedReader in;
        private PrintWriter out;
        private PrintWriter outRecipient;
        private boolean done;
        private String address;
        private int port;
        private int fn_id;
        private String username;
        private String messageBody;
        private String recipient;
        private int messageId;
        private int authToken;

        
        public Client(String address,int port, int fn_id , String username, int authToken , String recipient , String messageBody ,int messageId ){   

            this.port=port;
            this.address=address;
            this.fn_id=fn_id;
            this.username=username;
            this.authToken=authToken;
            this.recipient=recipient;
            this.messageBody=messageBody;
            this.messageId=messageId;

        }

        @Override
        public void run (){
                       
            try{
                //Conecting with the server
                socketClient = new Socket(address, port);
                //Initialize input/output streams for communication
                out = new PrintWriter(socketClient.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socketClient.getInputStream())); 
                

                //Sends to the server the id to tell what operation to do 
                out.println(fn_id);

                if(fn_id==1){   

                  out.println(username);
                  String serverResponse = in.readLine(); //Read server response
                  System.out.println(serverResponse);
                    
                }
                else{
                    out.println(authToken);
    
                    if(fn_id==2){
                        String line; //The response line of server
                        while ((line = in.readLine()) != null) {
                            if (line.equals("END")) {  //Stop when server says it's done
                                break;
                            }
                            System.out.println(line); //Print the response of the server
                        }
                      
                    }
                    else if(fn_id==3){
                        out.println(messageBody);
                        out.println(recipient);                                             

                        String serverResponse = in.readLine();
                        System.out.println(serverResponse);
                    }
                    else if(fn_id==4){
                        String line; //The response line of server
                        while ((line = in.readLine()) != null) {
                            if (line.equals("END")) {  //Stop when server says it's done
                                break;
                            }
                            System.out.println(line); //Print the response of the server
                        }
                    }
                    else if(fn_id==5){
                        out.println(messageId);
                        String serverResponse = in.readLine();
                        System.out.println(serverResponse);

                    }
                    else if(fn_id==6){
                        out.println(messageId);
                        String serverResponse = in.readLine();
                        System.out.println(serverResponse);

                    }
                    
                }
              

               
            }catch(IOException e)
            {
                e.printStackTrace();

            } finally {
                try {
                    socketClient.close(); //Close the socket after communication
                }catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    
    public static void main(String[] args) {
         
        String ip = args[0];
        int port = Integer.parseInt(args[1]);
        int fn_id = Integer.parseInt(args[2]);
        String userName=null;
        String recipient = null;
        String messageBody = null;
        int messageId = -1;
        int authToken =-1;
        if(fn_id==1){
            
             if (args.length != 4) {
                System.out.println("Usage: java Client <ip> <port number> <FN_ID> <username>");
                return;
            }

            userName= args[3];

            Client clientInstance = new Client(ip,port, fn_id ,userName, -1, null, null, -1);
            Thread clientThread = new Thread(clientInstance);
            clientThread.start();
        }
        else if(fn_id==2){
        
            if (args.length != 4) {
                System.out.println("Usage: java Client <ip> <port number> <FN_ID> <authToken>");
                return;
            }

            authToken =  Integer.parseInt(args[3]);

            Client clientInstance = new Client(ip,port, fn_id ,null, authToken, null, null, -1);
            Thread clientThread = new Thread(clientInstance);
            clientThread.start();
        }
        else if(fn_id==3){

            if (args.length != 6) {
                System.out.println("Usage: java Client <ip> <port number> <FN_ID> <authToken> <recipient> <message_body>");
                return;
            }

            authToken = Integer.parseInt(args[3]);
            recipient = args[4];
            messageBody = args[5];

            Client clientInstance = new Client(ip,port, fn_id ,null, authToken, recipient , messageBody,-1);
            Thread clientThread = new Thread(clientInstance);
            clientThread.start();
        }
        else if(fn_id==4){
            
            if (args.length != 4) {
                System.out.println("Usage: java Client <ip> <port number> <FN_ID> <authToken>");
                return;
            }

            authToken =  Integer.parseInt(args[3]);

            Client clientInstance = new Client(ip,port, fn_id ,null, authToken, null, null, -1);
            Thread clientThread = new Thread(clientInstance);
            clientThread.start();

        }
        else if(fn_id==5){
         
            if (args.length != 5) {
                System.out.println("Usage: java Client <ip> <port number> <FN_ID> <authToken> <message_id>");
                return;
            }

            authToken = Integer.parseInt(args[3]);
            messageId = Integer.parseInt(args[4]);

            Client clientInstance = new Client(ip,port, fn_id ,null, authToken, null , null,messageId);
            Thread clientThread = new Thread(clientInstance);
            clientThread.start();

        }
        else if (fn_id==6){
           
            if (args.length != 5) {
                System.out.println("Usage: java Client <ip> <port number> <FN_ID> <authToken> <message_id>");
                return;
            }

            authToken = Integer.parseInt(args[3]);
            messageId = Integer.parseInt(args[4]);

            Client clientInstance = new Client(ip,port, fn_id ,null, authToken, null , null,messageId);
            Thread clientThread = new Thread(clientInstance);
            clientThread.start();
        }
        else{
            System.out.println("Wrong FN id");
        }   
    }
} 