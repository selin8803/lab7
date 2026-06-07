// This file contains material supporting the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com

package il.cshaifasweng.OCSFMediatorExample.server.ocsf;

import java.net.*;
import java.io.*;


public abstract class AbstractConnectionFactory
{
// METHOD DESIGNED TO BE OVERRIDDEN BY CONCRETE SUBCLASSES ---------

  /**
   * Hook method called each time a new client connection must
   * be created. This method should simply call the constructor
   * of the defined subclass of <code> ConnectionToClient </code>
   * and return the created instance.
   *
   * @param group the thread group that contains the connections.
   * @param clientSocket contains the client's socket.
   * @param server a reference to the server that created this instance.
   * @exception IOException if an I/O error occur when creating the connection.
   */
  protected abstract ConnectionToClient createConnection(ThreadGroup group,
                                                         Socket clientSocket, AbstractServer server) throws IOException;
}
