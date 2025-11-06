// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

package edu.seg2105.client.backend;

import ocsf.client.*;
import java.io.*;

import edu.seg2105.client.common.*;

/**
 * This class overrides some of the methods defined in the abstract
 * superclass in order to give more functionality to the client.
 *
 * @author Dr Timothy C. Lethbridge
 * @author Dr Robert Laganière
 * @author François Bélanger
 */
public class ChatClient extends AbstractClient
{
  //Instance variables **********************************************
  
  /**
   * The interface type variable.  It allows the implementation of 
   * the display method in the client.
   */
  ChatIF clientUI; 

  /**
   * The login ID for this client
   */
  String loginID;
  
  //Constructors ****************************************************
  
  /**
   * Constructs an instance of the chat client.
   *
   * @param loginID The login ID of the client
   * @param host The server to connect to.
   * @param port The port number to connect on.
   * @param clientUI The interface type variable.
   */
  public ChatClient(String loginID, String host, int port, ChatIF clientUI) 
    throws IOException 
  {
    super(host, port); //Call the superclass constructor
    this.clientUI = clientUI;
    this.loginID = loginID;
    openConnection();
    // Send login command to server
    sendToServer("#login " + loginID);
  }

  
  //Instance methods ************************************************
    
  /**
   * This method handles all data that comes in from the server.
   *
   * @param msg The message from the server.
   */
  public void handleMessageFromServer(Object msg) 
  {
    clientUI.display(msg.toString());
  }

  /**
   * This method handles all data coming from the UI            
   *
   * @param message The message from the UI.    
   */
  public void handleMessageFromClientUI(String message)
  {
    try
    {
      if(message.startsWith("#"))
      {
        handleCommand(message);
      }
      else
      {
        sendToServer(message);
      }
    }
    catch(IOException e)
    {
      clientUI.display
        ("Could not send message to server.  Terminating client.");
      quit();
    }
  }

  /**
   * ADDED FOR EXERCISE:
   * Called when the server closes the connection normally.
   */
  @Override
  protected void connectionClosed() {
    clientUI.display("Connection closed.");
    quit();
  }

  /**
   * ADDED FOR EXERCISE:
   * Called if the server disconnects unexpectedly (e.g., crashes).
   */
  @Override
  protected void connectionException(Exception exception) {
    clientUI.display("The server connection has been lost.");
    quit();
  }

  /**
   * Handles client-side commands starting with '#'
   */
  private void handleCommand(String command)
  {
    if(command.equalsIgnoreCase("#quit"))
    {
      quit();
    }
    else if(command.equalsIgnoreCase("#logoff"))
    {
      try { closeConnection(); } catch(IOException e){}
    }
    else if(command.startsWith("#sethost "))
    {
      if(isConnected())
      {
        clientUI.display("Cannot set host while connected.");
      }
      else
      {
        String host = command.substring(9).trim();
        setHost(host);
      }
    }
    else if(command.startsWith("#setport "))
    {
      if(isConnected())
      {
        clientUI.display("Cannot set port while connected.");
      }
      else
      {
        int port = Integer.parseInt(command.substring(9).trim());
        setPort(port);
      }
    }
    else if(command.equalsIgnoreCase("#login"))
    {
      if(isConnected())
      {
        clientUI.display("Already connected to server.");
      }
      else
      {
        try { openConnection(); sendToServer("#login " + loginID);} 
        catch(IOException e) {clientUI.display("Cannot connect to server.");}
      }
    }
    else if(command.equalsIgnoreCase("#gethost"))
    {
      clientUI.display("Host: " + getHost());
    }
    else if(command.equalsIgnoreCase("#getport"))
    {
      clientUI.display("Port: " + getPort());
    }
    else
    {
      clientUI.display("Unknown command: " + command);
    }
  }

  /**
   * This method terminates the client.
   */
  public void quit()
  {
    try
    {
      closeConnection();
    }
    catch(IOException e) {}
    System.exit(0);
  }
}
//End of ChatClient class
