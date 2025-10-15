package es.um.redes.nanoFiles.tcp.server;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.Socket;
import java.nio.file.Files;

import es.um.redes.nanoFiles.application.NanoFiles;
import es.um.redes.nanoFiles.tcp.message.PeerMessage;
import es.um.redes.nanoFiles.tcp.message.PeerMessageOps;
import es.um.redes.nanoFiles.util.FileInfo;

public class NFServerComm {

	public static void serveFilesToClient(Socket socket) {
		
		String hash = null;
		
		try {
			DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
			DataInputStream dis = new DataInputStream(socket.getInputStream());
			
				
				PeerMessage mensaje = PeerMessage.readMessageFromInputStream(dis);
				PeerMessage outbound = new PeerMessage() ;
				 switch (mensaje.getOpcode()) {
				 			
		            case PeerMessageOps.OPCODE_DOWNLOAD:
		                // Procesar mensaje de descarga
			        	String subhash = mensaje.getString();
			        	FileInfo[] archivos = FileInfo.lookupHashSubstring(NanoFiles.db.getFiles(), subhash);
			        	
			    		if(archivos.length == 1) {
			    			String path = NanoFiles.db.lookupFilePath(archivos[0].fileHash);
			    			File file = new File(path);
			    			byte[] bytes = Files.readAllBytes(file.toPath());
			    			//
			    			//
			    			outbound = new PeerMessage(PeerMessageOps.OPCODE_DATA,(int) archivos[0].fileSize, bytes, archivos[0].fileHash, archivos[0].fileHash.length());
			    		}
			    		else outbound = new PeerMessage(PeerMessageOps.OPCODE_FILE_NOT_FOUND);
			        	outbound.writeMessageToOutputStream(dos);
		                break;
		            
		            case PeerMessageOps.OPCODE_SIZE:
		                // Procesar mensaje de tamaño
		            	//DEL HASH RECIBIDO ANTERIORMENTE LEER DE ORIGEN A FINAL Y PASARLO EN UN DATA
		            	int desp1 = mensaje.getParam1();
		            	int desp2 = mensaje.getParam2();
		            	String ruta = NanoFiles.db.lookupFilePath(hash);
		            	String datos = null;
		            	
		            	 RandomAccessFile archivo = new RandomAccessFile(ruta, "r");
		            	 archivo.seek(desp1);
		            	 byte[] bytes = new byte[desp2-desp1+1];
		            	 archivo.readFully(bytes);
		            	 archivo.close();
		            			
		            	datos = new String(bytes);
		            	
		            	outbound = new PeerMessage(PeerMessageOps.OPCODE_DATA,datos);
		            	outbound.writeMessageToOutputStream(dos);
		            	
		                break;
		            default:
		            	socket.close();
		                break;
		        }
					} catch (IOException e) {
			e.printStackTrace();
		}
		
		
		
		
		



	}




}
