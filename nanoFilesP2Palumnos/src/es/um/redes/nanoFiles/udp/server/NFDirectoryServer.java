package es.um.redes.nanoFiles.udp.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Random;

import es.um.redes.nanoFiles.application.NanoFiles;
import es.um.redes.nanoFiles.udp.client.DirectoryConnector;
import es.um.redes.nanoFiles.udp.message.DirMessage;
import es.um.redes.nanoFiles.udp.message.DirMessageOps;
import es.um.redes.nanoFiles.util.FileInfo;

public class NFDirectoryServer {
	/**
	 * Número de puerto UDP en el que escucha el directorio
	 */
	public static final int DIRECTORY_PORT = 6868;

	/**
	 * Socket de comunicación UDP con el cliente UDP (DirectoryConnector)
	 */
	private DatagramSocket socket = null;
	/**
	 * Estructura para guardar los nicks de usuarios registrados, y clave de sesión
	 * 
	 */
	private HashMap<String, Integer> nicks;
	/**
	 * Estructura para guardar las claves de sesión y sus nicks de usuario asociados
	 * 
	 */
	private HashMap<Integer, String> sessionKeys; 
	
	
	private HashMap<Integer,Integer> sessionkeypuerto;
	private HashMap<Integer,Integer> puertosessionkey;




	/**
	 * Generador de claves de sesión aleatorias (sessionKeys)
	 */
	Random random = new Random();
	/**
	 * Probabilidad de descartar un mensaje recibido en el directorio (para simular
	 * enlace no confiable y testear el código de retransmisión)
	 */
	private double messageDiscardProbability;
	private String lastLog;
	
	public String getLastLog() {
		return lastLog;
	}

	public NFDirectoryServer(double corruptionProbability) throws SocketException {
		/*
		 * Guardar la probabilidad de pérdida de datagramas (simular enlace no
		 * confiable)
		 */
		messageDiscardProbability = corruptionProbability;
		
		socket = new DatagramSocket(DIRECTORY_PORT);
		
		nicks = new HashMap<>();
        sessionKeys = new HashMap<>();
        sessionkeypuerto = new HashMap<Integer, Integer>();
        puertosessionkey = new HashMap<Integer, Integer>();


		if (NanoFiles.testMode) {
			if (socket == null || nicks == null || sessionKeys == null) {
				System.err.println("[testMode] NFDirectoryServer: code not yet fully functional.\n"
						+ "Check that all TODOs in its constructor and 'run' methods have been correctly addressed!");
				System.exit(-1);
			}
		}
	}

	public void run() throws IOException {
		byte[] receptionBuffer = null;
		InetSocketAddress clientAddr = null;
		int dataLength = -1;
		

		receptionBuffer = new byte [DirMessage.PACKET_MAX_SIZE]; // 
		DatagramPacket pckt = new DatagramPacket(receptionBuffer, receptionBuffer.length);


		System.out.println("Directory starting...");

		while (true) { // Bucle principal del servidor de directorio

			// Recibimos a través del socket un datagrama
			Arrays.fill(receptionBuffer, (byte) 0);
			pckt.setData(receptionBuffer);
			socket.receive(pckt);
			// Establecemos dataLength con longitud del datagrama
			// recibido
			dataLength = pckt.getLength();
			// Establecemos 'clientAddr' con la dirección del cliente,
			// obtenida del
			// datagrama recibido
			clientAddr = (InetSocketAddress)pckt.getSocketAddress();




			if (NanoFiles.testMode) {
				if (receptionBuffer == null || clientAddr == null || dataLength < 0) {
					System.err.println("NFDirectoryServer.run: code not yet fully functional.\n"
							+ "Check that all TODOs have been correctly addressed!");
					System.exit(-1);
				}
			}
			System.out.println("Directory received datagram from " + clientAddr + " of size " + dataLength + " bytes");

			// Analizamos la solicitud y la procesamos
			if (dataLength > 0) {
				String messageFromClient = null;
				/*
				 * Construir una cadena a partir de los datos recibidos en
				 * el buffer de recepción
				 */

				String mensaje = new String(receptionBuffer, 0, pckt.getLength());
				

				if (NanoFiles.testMode) { // En modo de prueba (mensajes en "crudo", boletín UDP)
					System.out.println("[testMode] Contents interpreted as " + dataLength + "-byte String: \""
							+ messageFromClient + "\"");

					if(mensaje.equals("login")) {
						String aux = "loginok";
						byte[] resp = aux.getBytes();
						// Construir un mensaje
						InetSocketAddress cliente = (InetSocketAddress) pckt.getSocketAddress();
						pckt = new DatagramPacket(resp, resp.length, cliente);
						socket.send(pckt);
						
					}
					else
						System.out.println("ERROR...");

				} else { // Servidor funcionando en modo producción (mensajes bien formados)

					double rand = Math.random();
					if (rand < messageDiscardProbability) {
						System.err.println("Directory DISCARDED datagram from " + clientAddr);
						continue;
					}

					/*
					 * Construir String partir de los datos recibidos en el datagrama. A
					 * continuación, imprimir por pantalla dicha cadena a modo de depuración.
					 * Después, usar la cadena para construir un objeto DirMessage que contenga en
					 * sus atributos los valores del mensaje (fromString).
					 */
					// La variable mensaje tiene el string del datagrama
					
					DirMessage dir = DirMessage.fromString(mensaje);
					
					DirMessage sendDirMenssage = buildResponseFromRequest(dir, clientAddr);
					
					/*
					 * Convertir en string el objeto DirMessage con el mensaje de respuesta a
					 * enviar, extraer los bytes en que se codifica el string (getBytes), y
					 * finalmente enviarlos en un datagrama
					 */

					String aux = sendDirMenssage.toString();
					byte[] bytes = aux.getBytes();
					InetSocketAddress cliente = (InetSocketAddress) pckt.getSocketAddress();
					pckt = new DatagramPacket(bytes, bytes.length, cliente);
					socket.send(pckt);
					System.out.println("Enviando paquete NFDIrecttory server run");

				}
			} else {
				System.err.println("Directory ignores EMPTY datagram from " + clientAddr);
			}

		}
	}

	private DirMessage buildResponseFromRequest(DirMessage msg, InetSocketAddress clientAddr) {
		
		String operation = msg.getOperation();
		DirMessage response = null;
		switch (operation) {
		case DirMessageOps.OPERATION_LOGIN: {
			String username = msg.getNickname();		
				if(nicks.containsKey(username)) {
					DirMessage respuestaError = new DirMessage(DirMessageOps.OPERATION_LOGIN_FAILED, DirMessageOps.INVALID_SESSION_KEY);
					System.out.println("Error NFdirectory server buildResponse");
					response = respuestaError;
					} else {
						DirMessage respuestaOk = new DirMessage(DirMessageOps.OPERATION_LOGIN_OK, ""+random.nextInt(1000));
						respuestaOk.setNickname(username);
						nicks.put(respuestaOk.getNickname(),Integer.parseInt(respuestaOk.getSessionKey()));
						sessionKeys.put(Integer.parseInt(respuestaOk.getSessionKey()),respuestaOk.getNickname());
						response = respuestaOk;
						System.out.println("NFDirectoryServer build "+response.getOperation()+" "+response.getSessionKey() );
					
					}
			break;
		}
		
		case DirMessageOps.OPERATION_GET_USERS:{
			
			
			if (nicks.size() == 0) response = new DirMessage(DirMessageOps.OPERATION_USER_LIST_FAILED);
			else {
				int i = 0;
				String userList[] = new String[nicks.size()];
				for(String s : nicks.keySet()) {
					if(sessionkeypuerto.containsKey(nicks.get(s)))
						s = s+"#"+sessionkeypuerto.get(nicks.get(s));
					else
						s = s+"#0";
					userList[i] = s;
					i++;
				}
				response = new DirMessage(DirMessageOps.OPERATION_USER_LIST_OK, userList);
				System.out.println("NFDirectoryServer build "+response.getOperation());

			}
			break;
		}
		
		case DirMessageOps.OPERATION_LOGOUT:{
			String nick = sessionKeys.get(Integer.parseInt(msg.getSessionKey()));
			sessionKeys.remove(Integer.parseInt(msg.getSessionKey()));
			nicks.remove(nick);
			response = new DirMessage(DirMessageOps.OPERATION_LOGOUT_OK,msg.getSessionKey());
			System.out.println("NFDirectoryServer build "+response.getOperation()+"usuario:  "+nick );
			break;
		}
		case DirMessageOps.OPERATION_SERVER_REGISTER:{
			String mensaje = msg.getNicknameANDPORT();
			String [] aux = mensaje.split("#");
			System.out.println("Registrando servidor "+aux[0]+" en el puerto "+aux[1]);
			if(sessionkeypuerto.containsKey(Integer.parseInt(aux[0]))){
				response = new DirMessage(DirMessageOps.OPERATION_SERVER_REGISTER_FAILED);
			}
			else {		
			sessionkeypuerto.put(Integer.parseInt(aux[0]), Integer.parseInt(aux[1]));
			puertosessionkey.put(Integer.parseInt(aux[1]), Integer.parseInt(aux[0]));
			response = new DirMessage(DirMessageOps.OPERATION_SERVER_REGISTER_OK);
			}
			break;
		}
		case DirMessageOps.OPERATION_SERVER_STOP:{
			String sk = msg.getSessionKey();
			if(sessionkeypuerto.containsKey(Integer.parseInt(sk))) {
				int puerto = sessionkeypuerto.get(Integer.parseInt(sk));
				sessionkeypuerto.remove(Integer.parseInt(sk));
				puertosessionkey.remove(puerto);
				response = new DirMessage(DirMessageOps.OPERATION_SERVER_STOP_OK);
				System.out.println("NFDirectoryServer build "+response.getOperation()+" en el puerto "+puerto );

			} else
				response = new DirMessage(DirMessageOps.OPERATION_SERVER_STOP_FAILED);
			break;
		}
		default:
			System.out.println("Unexpected message operation: \"" + operation + "\"");
			break;
		}
		return response;

		}
	}

