package es.um.redes.nanoFiles.udp.message;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

/**
 * Clase que modela los mensajes del protocolo de comunicación entre pares para
 * implementar el explorador de ficheros remoto (servidor de ficheros). Estos
 * mensajes son intercambiados entre las clases DirectoryServer y
 * DirectoryConnector, y se codifican como texto en formato "campo:valor".
 * 
 * @author rtitos
 *
 */
public class DirMessage {
	public static final int PACKET_MAX_SIZE = 65507; // 65535 - 8 (UDP header) - 20 (IP header)

	private static final char DELIMITER = ':'; // Define el delimitador
	private static final char END_LINE = '\n'; // Define el carácter de fin de línea

	/**
	 * Nombre del campo que define el tipo de mensaje (primera línea)
	 */
	private static final String FIELDNAME_OPERATION = "operation";
	private static final String NICKNAME_OPERATION = "nickname";
	private static final String SESSION_KEY = "sessionkey";
	private static final String USER_OPERATION = "users";
	private static final String NICKNAME_PORT = "nickameandport";



	/*
	 * TODO: Definir de manera simbólica los nombres de todos los campos que pueden
	 * aparecer en los mensajes de este protocolo (formato campo:valor)
	 */
	/**
	 * Tipo del mensaje, de entre los tipos definidos en PeerMessageOps.
	 */
	private String operation = DirMessageOps.OPERATION_INVALID;
	/*
	 * TODO: Crear un atributo correspondiente a cada uno de los campos de los
	 * diferentes mensajes de este protocolo.
	 */
	private String nickname;
	private String sessionKey;
	private String [] userList; 
	private String  nicknameANDport;


	public DirMessage(String op) {
		operation = op;
	}




	/*
	 * TODO: Crear diferentes constructores adecuados para construir mensajes de
	 * diferentes tipos con sus correspondientes argumentos (campos del mensaje)
	 */
	
	public DirMessage(String op, String sessionKey) {
		this(op);
		this.sessionKey = sessionKey;
	}
	
	public DirMessage(String op, String... userList) {
		this.operation = op;
		this.userList = userList;
	}
	public DirMessage(String op, int key, int port) {
		this.operation = op;
		this.nicknameANDport = key +"#"+ port;
	}
	public String getOperation() {
		return operation;
	}
	public String[] getUserList() {
		return userList;
	}
	public String getNicknameANDPORT() {
		return nicknameANDport;
	}
	
	public void setUserList(String...userList) {
		this.userList = userList;
	}
	public void setNickname(String nick) {
		nickname = nick;
	}
	

	public String getNickname() {
		return nickname;
	}
	public String getSessionKey() {
		return sessionKey;
	}
	public void setSessionKey(String sessionKey) {
		this.sessionKey = sessionKey;
	}
	public void setNicknameANDPort(String aux) {
		this.nicknameANDport = aux;
	}


	/**
	 * Método que convierte un mensaje codificado como una cadena de caracteres, a
	 * un objeto de la clase PeerMessage, en el cual los atributos correspondientes
	 * han sido establecidos con el valor de los campos del mensaje.
	 * 
	 * @param message El mensaje recibido por el socket, como cadena de caracteres
	 * @return Un objeto PeerMessage que modela el mensaje recibido (tipo, valores,
	 *         etc.)
	 */
	public static DirMessage fromString(String message) {
		
		String[] lines = message.split(END_LINE + "");
		// Local variables to save data during parsing
		DirMessage m = null;
		for (String line : lines) {
			int idx = line.indexOf(DELIMITER); // Posición del delimitador
			String fieldName = line.substring(0, idx).toLowerCase(); // minúsculas
			String value = line.substring(idx + 1).trim();

			switch (fieldName) {
			case FIELDNAME_OPERATION: {
				assert (m == null);
				m = new DirMessage(value);
				break;
			}
			case NICKNAME_OPERATION:{
				m.setNickname(value);
				break;
			}
			case SESSION_KEY:{
				m.setSessionKey(value);
				break;
			}
			case USER_OPERATION:{
				m.setUserList(value);
				break;
			}
			case NICKNAME_PORT:{
				m.setNicknameANDPort(value);
				break;
			}
				
			default:
				System.err.println("PANIC: DirMessage.fromString - message with unknown field name " + fieldName);
				System.err.println("Message was:\n" + message);
				System.exit(-1);
			}
		}




		return m;
	}

	/**
	 * Método que devuelve una cadena de caracteres con la codificación del mensaje
	 * según el formato campo:valor, a partir del tipo y los valores almacenados en
	 * los atributos.
	 * 
	 * @return La cadena de caracteres con el mensaje a enviar por el socket.
	 */
	public String toString() {

		StringBuffer sb = new StringBuffer();
		sb.append(FIELDNAME_OPERATION + DELIMITER + operation + END_LINE); // Construimos el campo
		
		if(nickname != null) {
			String field2 = NICKNAME_OPERATION;
			String value2 = this.nickname;
			sb.append(field2+DELIMITER+value2+END_LINE); //Construimos el campo
		}
		if(sessionKey != null) {
			String field2 = SESSION_KEY;
			String value2 = this.sessionKey;
			sb.append(field2+DELIMITER+value2+END_LINE); //Construimos el campo
		}
		//no está entrando aquí, creo que en el login no se está creando la lista
		if (userList != null) {
			String field2 = USER_OPERATION;
			String value2 = new String();
			for (String cadena : this.userList){
				value2 = value2 + cadena  +","; 
			}
			value2 = value2.substring(0, value2.length() - 1);
			sb.append(field2+DELIMITER+value2+END_LINE); //Construimos el campo
		}
		if(nicknameANDport != null) {
			String field2 = NICKNAME_PORT;
			String value2 = this.nicknameANDport;
			sb.append(field2+DELIMITER+value2+END_LINE); //Construimos el campo
		}
		
		sb.append(END_LINE); // Marcamos el final del mensaje
		return sb.toString();
	}
}
