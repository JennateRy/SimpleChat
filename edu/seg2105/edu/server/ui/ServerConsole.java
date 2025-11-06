// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

package edu.seg2105.edu;

import java.util.Scanner;
import edu.seg2105.edu.server.backend.EchoServer;
import edu.seg2105.client.common.ChatIF;

/**
 * This class implements server-side console input, similar to ClientConsole.
 * Commands are prefixed with '#', normal messages are sent to all clients.
 */
public class ServerConsole implements ChatIF 
{
  Scanner fromConsole;
  EchoServer server;
  
  public ServerConsole(EchoServer server)
  {
    this.server = server;
    fromConsole = new Scanner(System.in);
  }
  
  public void accept()
  {
    while(true)
    {
      String message = fromConsole.nextLine();
      if(message.startsWith("#"))
      {
        handleCommand(message);
      }
      else
      {
        server.sendToAllClients("SERVER MSG> " + message);
        display("SERVER MSG> " + message);
      }
    }
  }
  
  public void handleCommand(String command)
  {
    try
    {
      if(command.equalsIgnoreCase("#quit"))
      {
        server.close();
        System.exit(0);
      }
      else if(command.equalsIgnoreCase("#stop"))
      {
        server.stopListening();
      }
      else if(command.equalsIgnoreCase("#close"))
      {
        server.stopListening();
        server.close();
      }
      else if(command.startsWith("#setport "))
      {
        int port = Integer.parseInt(command.substring(9).trim());
        if(!server.isListening()) server.setPort(port);
        else display("Server must be closed to set port.");
      }
      else if(command.equalsIgnoreCase("#start"))
      {
        if(!server.isListening()) server.listen();
        else display("Server is already listening.");
      }
      else if(command.equalsIgnoreCase("#getport"))
      {
        display("Port: " + server.getPort());
      }
      else
      {
        display("Unknown command: " + command);
      }
    }
    catch(Exception e)
    {
      display("Error handling command: " + e.getMessage());
    }
  }
  
  @Override
  public void display(String message)
  {
    System.out.println(message);
  }
}
