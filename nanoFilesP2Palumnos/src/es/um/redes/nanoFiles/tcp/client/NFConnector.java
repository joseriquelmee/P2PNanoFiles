package es.um.redes.nanoFiles.tcp.client;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.sql.ClientInfoStatus;

import es.um.redes.nanoFiles.application.NanoFiles;
import es.um.redes.nanoFiles.tcp.message.PeerMessage;
import es.um.redes.nanoFiles.tcp.message.PeerMessageOps;
import es.um.redes.nanoFiles.util.FileDigest;

//Esta clase proporciona la funcionalidad necesaria para intercambiar mensajes entre el cliente y el servidor
public class NFConnector {
	private Socket socket;
	private InetSocketAddress serverAddr;
	private DataOutputStream dos;
	private DataInputStream dis;



	public NFConnector(InetSocketAddress fserverAddr) throws UnknownHostException, IOException {
		serverAddr = fserverAddr;
	
		socket = new Socket(fserverAddr.getAddress(), fserverAddr.getPort());
		
		dos = new DataOutputStream(socket.getOutputStream());
		dis = new DataInputStream(socket.getInputStream());


	}

	/**
	 * Método para descargar un fichero a través del socket mediante el que estamos
	 * conectados con un peer servidor.
	 * 
	 * @param targetFileHashSubstr Subcadena del hash del fichero a descargar
	 * @param file                 El objeto File que referencia el nuevo fichero
	 *                             creado en el cual se escribirán los datos
	 *                             descargados del servidor
	 * @return Verdadero si la descarga se completa con éxito, falso en caso
	 *         contrario.
	 * @throws IOException Si se produce algún error al leer/escribir del socket.
	 */
	
	public boolean downloadFile(String targetFileHashSubstr, File file) throws IOException {
		boolean downloaded = false;
		PeerMessage mensajeRecibido = null;
	
	
		PeerMessage mensaje = new PeerMessage(PeerMessageOps.OPCODE_DOWNLOAD, targetFileHashSubstr);
	    mensaje.writeMessageToOutputStream(dos);
	    
	   
	    	
		    mensajeRecibido = PeerMessage.readMessageFromInputStream(dis);
		    switch (mensajeRecibido.getOpcode()) {
	        case PeerMessageOps.OPCODE_FILE_FOUND:
	        	int size = mensajeRecibido.getParam1();
	        	PeerMessage outbound = new PeerMessage(PeerMessageOps.OPCODE_SIZE,0,size);
	        	outbound.writeMessageToOutputStream(dos);
	            break;
	 
	        case PeerMessageOps.OPCODE_FILE_NOT_FOUND:
	            // Procesar mensaje de fichero no encontrado
	        	System.out.println("No se ha podido encontrar el fichero. ");
	            break;

	        case PeerMessageOps.OPCODE_DATA:
	            // Procesar mensaje de datos de descarga
	        	System.out.println("La descarga ha sido un éxito. ");
	        	FileOutputStream fos = new FileOutputStream(file.getCanonicalPath().replace("/"+file.getName(), "")+"/"+NanoFiles.sharedDirname+file.getName());
	        	fos.write(mensajeRecibido.getBytes());
	        	fos.close();
	            break;
	        default:
	            // Manejar mensaje desconocido o inválido
	            break;
	    }

	  
		    if(mensajeRecibido.getOpcode() == PeerMessageOps.OPCODE_FILE_NOT_FOUND)
		    	downloaded = false;
		    else if(FileDigest.computeFileChecksumString(file.getCanonicalPath().replace("/"+file.getName(), "")+"/"+NanoFiles.sharedDirname+file.getName()).equals(mensajeRecibido.getString()))
		    	downloaded = true;
	    


		return downloaded;
	}





	public InetSocketAddress getServerAddr() {
		return serverAddr;
	}

}
