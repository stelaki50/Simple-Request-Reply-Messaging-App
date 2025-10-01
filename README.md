Request-Reply Messaging App

The purpose of this project is to gain familiarity with network programming.Within the framework of this project,i developed a distributed messaging system that uses a simple request-reply protocol.
Clients send a Request to the Server, then the Server responds with a Response, and the connection terminates.The technologies were used are Sockets Sockets–I/O streams–Threads).
In this system, different users will be able to create accounts and send messages to each other, managed by the server. This functionality will be provided by:
a) a server program, capable of handling multiple client requests simultaneously.
b) client programs, each capable of sending requests to the server.

Server Execution : java server <port number>
Client Execution : java client <ip> <port number> <FN_ID> <args>
ip: Server IP address
port number: Port where the server listens
FN_ID: Function identifier
args: Function parameters

Supported Operations:
1. Create Account (FN_ID: 1):
java client <ip> <port number> 1 <username>
Creates an account with the given username.
Returns a unique token used for user authentication in subsequent requests.
Example :
   java client localhost 5000 1 tester  
   1024
The user tester will use token 1024 in future requests.


2. Show Accounts (FN_ID: 2)
java client <ip> <port number> 2 <authToken>
Displays all accounts in the system.

3. Send Message (FN_ID: 3)
java client <ip> <port number> 3 <authToken> <recipient> <message_body>
Sends a message to the specified recipient.

4. Show Inbox (FN_ID: 4)
java client <ip> <port number> 4 <authToken>
Shows the list of all messages in the user’s inbox.

5. Read Message (FN_ID: 5)
java client <ip> <port number> 5 <authToken> <message_id>
Displays the content of the specified message.
Marks the message as read.

6. Delete Message (FN_ID: 6)
java client <ip> <port number> 6 <authToken> <message_id>
Deletes the specified message.

Auth Token Usage:
Since the protocol does not maintain user state per session, the Auth Token ensures:
No user can read another user’s messages.
No user can impersonate another.


