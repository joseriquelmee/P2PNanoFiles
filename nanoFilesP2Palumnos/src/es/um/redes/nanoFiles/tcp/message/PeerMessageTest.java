package es.um.redes.nanoFiles.tcp.message;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class PeerMessageTest {

	public static void main(String[] args) throws IOException {
		String nombreArchivo = "peermsg.bin";
		DataOutputStream fos = new DataOutputStream(new FileOutputStream(nombreArchivo));

		/*
		 * TODO: Probar a crear diferentes tipos de mensajes (con los opcodes válidos
		 * definidos en PeerMessageOps), estableciendo los atributos adecuados a cada
		 * tipo de mensaje. Luego, escribir el mensaje a un fichero con
		 * writeMessageToOutputStream para comprobar que readMessageFromInputStream
		 * construye un mensaje idéntico al original.
		 */
		PeerMessage msgOut = new PeerMessage();
		msgOut.writeMessageToOutputStream(fos);

		DataInputStream fis = new DataInputStream(new FileInputStream(nombreArchivo));
		PeerMessage msgIn = PeerMessage.readMessageFromInputStream((DataInputStream) fis);
		fis.close();
		
		if (msgOut.getOpcode() != msgIn.getOpcode()) {
			System.err.println("Opcode does not match!");
		}else {
			System.out.println("el opecode invalid está bien ");
		}
				
		DataOutputStream fos1 = new DataOutputStream(new FileOutputStream(nombreArchivo));
		byte opDownload = 1;
		String stringDownload = "1234";
		PeerMessage mensajeDownload= new PeerMessage(opDownload, stringDownload);

		mensajeDownload.writeMessageToOutputStream(fos1);
		fos1.close();
		
		DataInputStream fis1 = new DataInputStream(new FileInputStream(nombreArchivo));
		PeerMessage msgDown = PeerMessage.readMessageFromInputStream((DataInputStream)fis1);
		fis1.close();
		
		if (mensajeDownload.getOpcode() != msgDown.getOpcode()) {
			System.err.println("Opcode does not match!");
		}
		if(mensajeDownload.getOpcode() == msgDown.getOpcode()){
			System.out.println("el opcode download esta bien");
		}
		if(mensajeDownload.getString().equals(msgDown.getString()))
			System.out.println("todo okey download " + msgDown.getString());

		
		DataOutputStream fos2 = new DataOutputStream(new FileOutputStream(nombreArchivo));
		byte opSize = 3;
		int param1 = 0;
		int param2 = 100;
		PeerMessage mensajeSize = new PeerMessage(opSize, param1, param2);
		mensajeSize.writeMessageToOutputStream(fos2);
		fos2.close();
		
		DataInputStream fis2 = new DataInputStream(new FileInputStream(nombreArchivo));
		PeerMessage msgSize = PeerMessage.readMessageFromInputStream((DataInputStream)fis2);
		fis2.close();
		
		if (mensajeSize.getOpcode() != msgSize.getOpcode()) {
			System.err.println("Opcode size does not match!");
		}
		if(mensajeSize.getOpcode() == msgSize.getOpcode()){
			System.out.println("el opcode size esta bien");
		}
		if(mensajeSize.getParam1() == msgSize.getParam1())
			System.out.println("todo bien size1 " + msgSize.getParam1());
	
		if(mensajeSize.getParam2() == msgSize.getParam2()) {
			System.out.println("todo bien size2 " + msgSize.getParam2());
		}
	
		DataOutputStream fos3 = new DataOutputStream(new FileOutputStream(nombreArchivo));
		byte opData = 4;
		String stringData = "5678";
		PeerMessage mensajeData = new PeerMessage(opData, stringData);
		mensajeData.writeMessageToOutputStream(fos3);
		fos3.close();
		
		DataInputStream fis3 = new DataInputStream(new FileInputStream(nombreArchivo));
		PeerMessage msgData = PeerMessage.readMessageFromInputStream((DataInputStream)fis3);
		fis3.close();
		
		if (mensajeData.getOpcode() != msgData.getOpcode()) {
			System.err.println("Opcode data does not match!");
		}
		if(mensajeData.getOpcode() == msgData.getOpcode()){
			System.out.println("el opcode data esta bien");
		}
		if(mensajeData.getString().equals(msgData.getString())){
			System.out.println("todo okey data  " + msgData.getString());
		}
		
		DataOutputStream fos4 = new DataOutputStream(new FileOutputStream(nombreArchivo));
		byte opFileNotFound = 2;
		PeerMessage mensajeFNF = new PeerMessage(opFileNotFound);
		mensajeFNF.writeMessageToOutputStream(fos4);
		fos4.close();
		
		DataInputStream fis4 = new DataInputStream(new FileInputStream(nombreArchivo));
		PeerMessage msgFNF = PeerMessage.readMessageFromInputStream((DataInputStream)fis4);
		fis4.close();
		
		if (mensajeFNF.getOpcode() != msgFNF.getOpcode()) {
			System.out.println("Opcode fileNotFound does not match!");
		}
		else {
			System.out.println("el opecode fnf está bien ");
		}
		
		
		
		
		
		
		
		/*
		 * TODO: Comprobar que coinciden los valores de los atributos relevantes al tipo
		 * de mensaje en ambos mensajes (msgOut y msgIn), empezando por el opcode.
		 */
		
		
		
		

  }
}

