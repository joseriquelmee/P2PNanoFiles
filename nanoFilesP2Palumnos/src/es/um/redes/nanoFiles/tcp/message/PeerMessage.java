package es.um.redes.nanoFiles.tcp.message;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;

import es.um.redes.nanoFiles.util.FileInfo;

public class PeerMessage {


	


	
		private byte opcode;
		private int param1 = -1;
		private int param2 = -1;
		private String string = new String(); //  HASH
		byte[] bytes;
		
		//constructores
	public PeerMessage() {
		opcode = PeerMessageOps.OPCODE_INVALID_CODE;
	}

	//Control
	public PeerMessage(byte opc) {
		opcode = opc;
	}
	
	//Dos Parametros
	public PeerMessage(byte operation, int entero1, int entero2) {
	opcode = operation;
	param1 = entero1;
	param2 = entero2;
	}
	public PeerMessage(byte operation, int tamaño, byte[] bytes, String hash, int tamHash) {
		opcode = operation;
		this.param1 = tamaño;
		this.bytes = bytes;
		this.string = hash;
		this.param2 = tamHash;
		}
	
	//Un Parametros
		public PeerMessage(byte operation, int entero1) {
		opcode = operation;
		param1 = entero1;
		}

	// longitud-valor
	public PeerMessage(byte operation, String cadena) {
		opcode = operation;
		param1 = cadena.length();
		string = cadena;
	}
	
	public PeerMessage(byte operation, int param1, String hash) {
		this.opcode = operation;
		this.param1 = param1;
		this.string = hash;
	}
	
	public byte getOpcode() {
		return opcode;
	}

	//sanity check
    public int getParam1() {
        if (param1 == -1) {
            throw new IllegalStateException("no se ha  establecido el primer parámetro.");
        }
        return param1;
    }
    
    public int getParam2() {
        if (param2 == -1) {
            throw new IllegalStateException("no se ha  establecido el segundo parámetro.");
        }
        return param2;
    }
    

	public String getString() {
		if (string.isEmpty()) {
            throw new IllegalStateException("no se ha  establecido cadena.");
        }
		return string;
	}
	public byte[] getBytes() {
		return bytes;
	}
	
	protected void setOpcode(byte opcode) {
		this.opcode = opcode;
	}

	protected void setParam1(int param1) {
		if (param1 == -1) {
            throw new IllegalStateException("no se ha  establecido el primer parámetro.");
        }
		this.param1 = param1;
	}

	protected void setParam2(int param2) {
		if (param2 == -1) {
            throw new IllegalStateException("no se ha  establecido el segundo parámetro.");
        }
		this.param2 = param2;
	}
	
	protected void setString(String string) {
		if (string.isEmpty()) {
            throw new IllegalStateException("no se ha  establecido cadena.");
        }
		this.string = string;
	}

	

	/**
	 * Método de clase para parsear los campos de un mensaje y construir el objeto
	 * DirMessage que contiene los datos del mensaje recibido
	 * 
	 * @param data El array de bytes recibido
	 * @return Un objeto de esta clase cuyos atributos contienen los datos del
	 *         mensaje recibido.
	 * @throws IOException
	 */
	public static PeerMessage readMessageFromInputStream(DataInputStream dis) throws IOException {
		
		
		PeerMessage message = new PeerMessage();
		byte opcode = dis.readByte();
		int entero1;
		int entero2;
		String string;
		switch (opcode) {
			case PeerMessageOps.OPCODE_INVALID_CODE:
				message = new PeerMessage(opcode);
				break;
			
			case PeerMessageOps.OPCODE_DOWNLOAD:
				entero1 = dis.readInt();
				byte[] hash = new byte[entero1];
				dis.readFully(hash);
				string = new String(hash);
				message = new PeerMessage(opcode,string);
				
				break;
				
			case PeerMessageOps.OPCODE_FILE_NOT_FOUND:
				message = new PeerMessage(opcode);
				break;
			
			case PeerMessageOps.OPCODE_SIZE:
				entero1 = dis.readInt(); // inicio
				entero2 = dis.readInt(); // final
				message = new PeerMessage(opcode, entero1, entero2);
				
				break;
			case PeerMessageOps.OPCODE_DATA:
				// LEER HASH
				int tamHas = dis.readInt();
				byte[] byteshash = new byte[tamHas];
				dis.read(byteshash);
				String auxHash = new String(byteshash);
				entero1 = dis.readInt(); //tamaño archivo
				byte[] data = new byte[entero1];
				dis.readFully(data);
				message = new PeerMessage(opcode,entero1,data,auxHash, tamHas);
				
				break;

			
		default:
			System.err.println("PeerMessage.readMessageFromInputStream doesn't know how to parse this message opcode: "
					+ PeerMessageOps.opcodeToOperation(opcode));
			System.exit(-1);
		}
		return message;
	}
	

	public void writeMessageToOutputStream(DataOutputStream dos) throws IOException {
		
		dos.writeByte(opcode);
		switch (opcode) {
		case PeerMessageOps.OPCODE_DOWNLOAD:
			dos.writeInt(param1);
			byte[] hash = new byte[param1];
			//string = new String(hash);
			hash = string.getBytes() ; 
			dos.write(hash);
			
			break;
		case PeerMessageOps.OPCODE_SIZE:
			dos.writeInt(param1);
			dos.writeInt(param2);
			break;
			
		case PeerMessageOps.OPCODE_DATA: 
			dos.writeInt(param2); // TAMAÑO HASH
			hash = string.getBytes();
			dos.write(hash);
			dos.writeInt(param1);
			byte[] data = new byte[param1];
			dos.write(bytes);
			break;
		case PeerMessageOps.OPCODE_INVALID_CODE:
			dos.writeByte(opcode);
			break;
		case PeerMessageOps.OPCODE_FILE_NOT_FOUND:
			dos.writeByte(opcode);
			break;
			
			
		default:
			System.err.println("PeerMessage.writeMessageToOutputStream found unexpected message opcode " + opcode + "("
					+ PeerMessageOps.opcodeToOperation(opcode) + ")");
		}
	}

}
