package es.um.redes.nanoFiles.tcp.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

import es.um.redes.nanoFiles.application.NanoFiles;

/**
 * Servidor que se ejecuta en un hilo propio. Creará objetos
 * {@link NFServerThread} cada vez que se conecte un cliente.
 */
public class NFServer implements Runnable {
	
	
	private ServerSocket serverSocket = null;
	private boolean stopServer = false;
	private static final int SERVERSOCKET_ACCEPT_TIMEOUT_MILISECS = 1000;
	private static final int PORT = 6969; 

	public NFServer() throws IOException {
		
		InetSocketAddress serverSocketAdress = new InetSocketAddress(PORT);
		serverSocket = new ServerSocket();
		serverSocket.bind(serverSocketAdress);
	}
	
	public NFServer(int i) throws IOException {
		
		InetSocketAddress serverSocketAdress = new InetSocketAddress(PORT+i);
		serverSocket = new ServerSocket();
		serverSocket.bind(serverSocketAdress);
	}
	
	
	public int getPort() {
		return serverSocket.getLocalPort();
	}
	
	/**
	 * Método que crea un socket servidor y ejecuta el hilo principal del servidor,
	 * esperando conexiones de clientes.
	 * 
	 * @see java.lang.Runnable#run()
	 */
	public void run() {
		
	
		while(!stopServer) {
			Socket socket = null;
			try {
				socket = serverSocket.accept();
			}catch (IOException e) {
			}
			
			if(!stopServer) {
				NFServerThread st = new NFServerThread(socket);
				st.start();
			}
		}


	}
	/**
	 * TODO: Añadir métodos a esta clase para: 1) Arrancar el servidor en un hilo
	 * nuevo que se ejecutará en segundo plano 2) Detener el servidor (stopserver)
	 * 3) Obtener el puerto de escucha del servidor etc.
	 */

	
	public void startServer() {
		new Thread(this).start();
	}
	public void stopServer() {
		stopServer = true;
		try {
		serverSocket.close();
		}catch (IOException e) {}
	}

}
