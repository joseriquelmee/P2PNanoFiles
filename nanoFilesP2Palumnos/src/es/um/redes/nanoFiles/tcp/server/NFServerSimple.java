package es.um.redes.nanoFiles.tcp.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class NFServerSimple {

	private static final int SERVERSOCKET_ACCEPT_TIMEOUT_MILISECS = 1000;
	private static final String STOP_SERVER_COMMAND = "fgstop";
	public static final int PORT = 10000;
	private ServerSocket serverSocket = null;

	public NFServerSimple(int i) throws IOException {
		
		InetSocketAddress direc = new InetSocketAddress(PORT+i);
		
		serverSocket = new ServerSocket();
		serverSocket.bind(direc);


	}
	
	
	public NFServerSimple() throws IOException {
		
		InetSocketAddress direc = new InetSocketAddress(PORT);
		
		serverSocket = new ServerSocket();
		serverSocket.bind(direc);


	}

	/**
	 * Método para ejecutar el servidor de ficheros en primer plano. Sólo es capaz
	 * de atender una conexión de un cliente. Una vez se lanza, ya no es posible
	 * interactuar con la aplicación a menos que se implemente la funcionalidad de
	 * detectar el comando STOP_SERVER_COMMAND (opcional)
	 * 
	 */
	public void run() throws IOException {
		
		if(serverSocket == null || !serverSocket.isBound())
			throw new IOException("El servidor no está creado o ligado");
		
		
		Socket socket = null;
		boolean stop = false;
		while(!stop) {
			try {
				socket = serverSocket.accept();
			}catch (IOException e) {
				throw new IOException("Error de escucha");
			}
			
			NFServerComm.serveFilesToClient(socket);
		}


		System.out.println("NFServerSimple stopped. Returning to the nanoFiles shell...");
	}
}
