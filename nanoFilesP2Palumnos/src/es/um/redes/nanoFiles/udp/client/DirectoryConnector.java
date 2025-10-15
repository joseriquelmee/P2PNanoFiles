package es.um.redes.nanoFiles.udp.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.Arrays;

import es.um.redes.nanoFiles.udp.message.DirMessage;
import es.um.redes.nanoFiles.udp.message.DirMessageOps;
import es.um.redes.nanoFiles.util.FileInfo;

/**
 * Cliente con métodos de consulta y actualización específicos del directorio
 */
public class DirectoryConnector {
	/**
	 * Puerto en el que atienden los servidores de directorio
	 */
	private static final int DIRECTORY_PORT = 6868;
	/**
	 * Tiempo máximo en milisegundos que se esperará a recibir una respuesta por el
	 * socket antes de que se deba lanzar una excepción SocketTimeoutException para
	 * recuperar el control
	 */
	private static final int TIMEOUT = 1000;
	/**
	 * Número de intentos máximos para obtener del directorio una respuesta a una
	 * solicitud enviada. Cada vez que expira el timeout sin recibir respuesta se
	 * cuenta como un intento.
	 */
	private static final int MAX_NUMBER_OF_ATTEMPTS = 5;

	/**
	 * Valor inválido de la clave de sesión, antes de ser obtenida del directorio al
	 * loguearse
	 */
	public static final int INVALID_SESSION_KEY = -1;

	/**
	 * Socket UDP usado para la comunicación con el directorio
	 */
	private DatagramSocket socket;
	/**
	 * Dirección de socket del directorio (IP:puertoUDP)
	 */
	private InetSocketAddress directoryAddress;
	private int sessionKey = INVALID_SESSION_KEY; ; 
			//
	private boolean successfulResponseStatus;
	private String errorDescription;

	public DirectoryConnector(String address) throws IOException {
		
		   directoryAddress = new InetSocketAddress(InetAddress.getByName(address), DIRECTORY_PORT);
		
		
			socket = new DatagramSocket(); 

	}

	/**
	 * Método para enviar y recibir datagramas al/del directorio
	 * 
	 * @param requestData los datos a enviar al directorio (mensaje de solicitud)
	 * @return los datos recibidos del directorio (mensaje de respuesta)
	 * @throws IOException 
	 */
	private byte[] sendAndReceiveDatagrams(byte[] requestData) throws IOException {
		byte responseData[] = new byte[DirMessage.PACKET_MAX_SIZE];
		byte response[] = null;
		if (directoryAddress == null) {
			System.err.println("DirectoryConnector.sendAndReceiveDatagrams: UDP server destination address is null!");
			System.err.println(
					"DirectoryConnector.sendAndReceiveDatagrams: make sure constructor initializes field \"directoryAddress\"");
			System.exit(-1);

		}
		if (socket == null) {
			System.err.println("DirectoryConnector.sendAndReceiveDatagrams: UDP socket is null!");
			System.err.println(
					"DirectoryConnector.sendAndReceiveDatagrams: make sure constructor initializes field \"socket\"");
			System.exit(-1);
		}
		
		
			DatagramPacket paqueteMandar = new DatagramPacket(requestData, requestData.length, directoryAddress);
			DatagramPacket paqueteRecibir = new DatagramPacket(responseData, responseData.length);
			socket.send(paqueteMandar);
		
			int i = 0;
			boolean condicion = false;
			while(i < MAX_NUMBER_OF_ATTEMPTS && !condicion) {
				
					
				try {
					socket.receive(paqueteRecibir);
					response = Arrays.copyOf(paqueteRecibir.getData(), paqueteRecibir.getLength());
					condicion = true;
				}
				catch (SocketTimeoutException e) {
					i++;
					socket.send(paqueteMandar);
					continue;
				}
			}
			
		
		


		if (response != null && response.length == responseData.length) {
			System.err.println("Your response is as large as the datagram reception buffer!!\n"
					+ "You must extract from the buffer only the bytes that belong to the datagram!");
		}
		return response;
	}

	/**
	 * Método para probar la comunicación con el directorio mediante el envío y
	 * recepción de mensajes sin formatear ("en crudo")
	 * 
	 * @return verdadero si se ha enviado un datagrama y recibido una respuesta
	 * @throws IOException 
	 */
	
	public boolean testSendAndReceive() throws IOException {
		
	
		 
		String mensaje = "login";
		byte[] requestData = mensaje.getBytes();
		byte[] response = sendAndReceiveDatagrams(requestData);		
		boolean success = false;
		if (response != null && response.length > 0 ) {
			String mensajeRespuesta = new String(response);
			if (mensajeRespuesta.equals("loginok")) {
					success = true;
			}
		}
		return success;
	}

	public InetSocketAddress getDirectoryAddress() {
		return directoryAddress;
	}

	public int getSessionKey() {
		return sessionKey;
	}

	/**
	 * Método para "iniciar sesión" en el directorio, comprobar que está operativo y
	 * obtener la clave de sesión asociada a este usuario.
	 * 
	 * @param nickname El nickname del usuario a registrar
	 * @return La clave de sesión asignada al usuario que acaba de loguearse, o -1
	 *         en caso de error
	 */
	public boolean logIntoDirectory(String nickname) {
		assert (sessionKey == INVALID_SESSION_KEY);
		boolean success = false;
		
		DirMessage mensaje = new DirMessage(DirMessageOps.OPERATION_LOGIN);
		mensaje.setNickname(nickname);

		String mensajeEnviar = mensaje.toString();
		byte[] sendData = mensajeEnviar.getBytes();
		byte[] response = null;
		try {
			response = sendAndReceiveDatagrams(sendData);
		} catch (IOException e) {
			System.err.println("Error Directory conector.");
		}
		String respuesta = new String(response);
		DirMessage mensajeRespuesta = DirMessage.fromString(respuesta);
		String aux1 = mensajeRespuesta.getOperation();
		String aux2 = mensajeRespuesta.getSessionKey();
		if(aux1.equals(DirMessageOps.OPERATION_LOGIN_OK)&& !aux2.equals(DirMessageOps.INVALID_SESSION_KEY)) {
			success = true;
			this.sessionKey = Integer.parseInt(aux2);
		}
		return success;
	}

	/**
	 * Método para obtener la lista de "nicknames" registrados en el directorio.
	 * Opcionalmente, la respuesta puede indicar para cada nickname si dicho peer
	 * está sirviendo ficheros en este instante.
	 * 
	 * @return La lista de nombres de usuario registrados, o null si el directorio
	 *         no pudo satisfacer nuestra solicitud
	 */
	public String[] getUserList() {
		DirMessage mensaje = new DirMessage(DirMessageOps.OPERATION_GET_USERS);
		
		String mensajeEnviar = mensaje.toString();
		byte[] sendData = mensajeEnviar.getBytes();
		byte[] response = null;
		try {
			response = sendAndReceiveDatagrams(sendData);
		} catch (IOException e) {
			System.err.println("Error Directory conector.");
		}
		
		String respuesta = new String(response);
		DirMessage mensajeRespuesta = DirMessage.fromString(respuesta);
		String [] userList = mensajeRespuesta.getUserList();
		return userList;
	}

	/**
	 * Método para "cerrar sesión" en el directorio
	 * 
	 * @return Verdadero si el directorio eliminó a este usuario exitosamente
	 */
	public boolean logoutFromDirectory() {
		DirMessage mensaje = new DirMessage(DirMessageOps.OPERATION_LOGOUT, ""+this.sessionKey);

		String mensajeEnviar = mensaje.toString();
		byte[] sendData = mensajeEnviar.getBytes();
		byte[] response = null;
		try {
			response = sendAndReceiveDatagrams(sendData);
		} catch (IOException e) {
			System.err.println("Error Directory conector.");
		}

		String respuesta = new String(response);
		DirMessage mensajeRespuesta = DirMessage.fromString(respuesta);
		boolean success = false;
		String aux1 = mensajeRespuesta.getOperation();
		if(aux1.equals(DirMessageOps.OPERATION_LOGOUT_OK)) {
			success = true;
		}
		return success;


	}

	/**
	 * Método para dar de alta como servidor de ficheros en el puerto indicado a
	 * este peer.
	 * 
	 * @param serverPort El puerto TCP en el que este peer sirve ficheros a otros
	 * @return Verdadero si el directorio acepta que este peer se convierta en
	 *         servidor.
	 */
	public boolean registerServerPort(int serverPort) {
		DirMessage mensaje = new DirMessage(DirMessageOps.OPERATION_SERVER_REGISTER,this.sessionKey, serverPort );
		String mensajeEnviar = mensaje.toString();
		byte[] sendData = mensajeEnviar.getBytes();		
		byte[] response = null;
		try {
			response = sendAndReceiveDatagrams(sendData);
		} catch (IOException e) {
			System.err.println("Error Directory conector.");
		}
		String respuesta = new String(response);
		DirMessage mensajeRespuesta = DirMessage.fromString(respuesta);
		boolean success = false;
		String aux1 = mensajeRespuesta.getOperation();
		if(aux1.equals(DirMessageOps.OPERATION_SERVER_REGISTER_OK)) {
			success = true;
		}
		return success;
	}

	/**
	 * Método para obtener del directorio la dirección de socket (IP:puerto)
	 * asociada a un determinado nickname.
	 * 
	 * @param nick El nickname del servidor de ficheros por el que se pregunta
	 * @return La dirección de socket del servidor en caso de que haya algún
	 *         servidor dado de alta en el directorio con ese nick, o null en caso
	 *         contrario.
	 */
	public InetSocketAddress lookupServerAddrByUsername(String nick) {
		InetSocketAddress serverAddr = null;
		// TODO: Ver TODOs en logIntoDirectory y seguir esquema similar



		return serverAddr;
	}

	/**
	 * Método para publicar ficheros que este peer servidor de ficheros están
	 * compartiendo.
	 * 
	 * @param files La lista de ficheros que este peer está sirviendo.
	 * @return Verdadero si el directorio tiene registrado a este peer como servidor
	 *         y acepta la lista de ficheros, falso en caso contrario.
	 */
	public boolean publishLocalFiles(FileInfo[] files) {
		boolean success = false;

		// TODO: Ver TODOs en logIntoDirectory y seguir esquema similar



		return success;
	}

	/**
	 * Método para obtener la lista de ficheros que los peers servidores han
	 * publicado al directorio. Para cada fichero se debe obtener un objeto FileInfo
	 * con nombre, tamaño y hash. Opcionalmente, puede incluirse para cada fichero,
	 * su lista de peers servidores que lo están compartiendo.
	 * 
	 * @return Los ficheros publicados al directorio, o null si el directorio no
	 *         pudo satisfacer nuestra solicitud
	 */
	public FileInfo[] getFileList() {
		FileInfo[] filelist = null;
		// TODO: Ver TODOs en logIntoDirectory y seguir esquema similar



		return filelist;
	}

	/**
	 * Método para obtener la lista de nicknames de los peers servidores que tienen
	 * un fichero identificado por su hash. Opcionalmente, puede aceptar también
	 * buscar por una subcadena del hash, en vez de por el hash completo.
	 * 
	 * @return La lista de nicknames de los servidores que han publicado al
	 *         directorio el fichero indicado. Si no hay ningún servidor, devuelve
	 *         una lista vacía.
	 */
	public String[] getServerNicknamesSharingThisFile(String fileHash) {
		String[] nicklist = null;
		// TODO: Ver TODOs en logIntoDirectory y seguir esquema similar



		return nicklist;
	}

	//  METODO COMANDO SERVERSTOP
	
	public boolean unregisterServer(int sessionKey) {
		boolean success = false;
		
		DirMessage mensaje = new DirMessage(DirMessageOps.OPERATION_SERVER_STOP, Integer.toString(sessionKey));
		String mensajeEnviar = mensaje.toString();
		byte[] sendData = mensajeEnviar.getBytes();		
		byte[] response = null;
		try {
			response = sendAndReceiveDatagrams(sendData);
		} catch (IOException e) {
			System.err.println("Error Directory conector.");
		}
		String respuesta = new String(response);
		DirMessage mensajeRespuesta = DirMessage.fromString(respuesta);
		String aux1 = mensajeRespuesta.getOperation();
		if(aux1.equals(DirMessageOps.OPERATION_SERVER_STOP_OK)) {
			success = true;
		}
		
		return success;
	}
	


}
