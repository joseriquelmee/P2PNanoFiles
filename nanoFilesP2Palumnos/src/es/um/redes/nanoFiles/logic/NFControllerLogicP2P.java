package es.um.redes.nanoFiles.logic;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Random;

import es.um.redes.nanoFiles.application.NanoFiles;
import es.um.redes.nanoFiles.tcp.client.NFConnector;
import es.um.redes.nanoFiles.tcp.server.NFServer;
import es.um.redes.nanoFiles.tcp.server.NFServerSimple;





public class NFControllerLogicP2P {
	

	NFServer nfserver = null;
	NFControllerLogicDir controllerDir = null;


	protected NFControllerLogicP2P() {
	}
	
	protected NFControllerLogicP2P(NFControllerLogicDir _controllerDir) {
		controllerDir = _controllerDir;
	}

	/**
	 * Método para arrancar un servidor de ficheros en primer plano.
	 * 
	 */
	protected void foregroundServeFiles() {
		
		NFServerSimple serverSimple = null;
		int i = 0;
		
		boolean ok = false;
		while(!ok) {
			try {
				serverSimple = new NFServerSimple(i);
				ok = true;
			} catch (IOException e) {
				System.err.println("Error al crear el servidor. Puerto ocupado, creando servidor en el siguiente puerto disponible...");
				i++;
			}
		}
		
		while(true){
			try {
				serverSimple.run();
			}catch (IOException e) {
				System.err.println("Error al lanzar el servidor. NFControllerP2P");
			}
		}

	}

	/**
	 * Método para ejecutar un servidor de ficheros en segundo plano. Debe arrancar
	 * el servidor en un nuevo hilo creado a tal efecto.
	 * 
	 * @return Verdadero si se ha arrancado en un nuevo hilo con el servidor de
	 *         ficheros, y está a la escucha en un puerto, falso en caso contrario.
	 * 
	 */
	protected boolean backgroundServeFiles() {
		
		if(nfserver != null) {
			System.err.println("Ya se ha creado un servidor en segundo plano.");
			return false;
		}
		boolean ok = false;
		int i = 0;
		while(!ok) {
			try {
				nfserver = new NFServer(i);
				ok = true;
			} catch (IOException e) {
				System.err.println("Error al crear el servidor. Puerto ocupado, creando servidor en el siguiente puerto disponible...");
				i++;
			}
		}
		nfserver.startServer();
		if(nfserver.getPort() > 0) {
			System.out.println("Puerto de escucha del Servidor: "+nfserver.getPort());;
			return true;
		}
		else
			return false;
		
	}

	/**
	 * Método para descargar un fichero del peer servidor de ficheros
	 * 
	 * @param fserverAddr    La dirección del servidor al que se conectará
	 * @param targetFileHash El hash del fichero a descargar
	 * @param localFileName  El nombre con el que se guardará el fichero descargado
	 */
	protected boolean downloadFileFromSingleServer(InetSocketAddress fserverAddr, String targetFileHash,
			String localFileName) {
		boolean result = false;
		if (fserverAddr == null) {
			System.err.println("* Cannot start download - No server address provided");
			return false;
		}
		
		boolean existe = Arrays.stream(NanoFiles.db.getFiles())
						 .anyMatch(x -> x.equals(localFileName));
		if(existe)
			System.out.println("No se puede realizar la descarga, el fichero ya existe. NFCONP2P");
		else {
		
			NFConnector conexion = null;
			try {
				conexion = new NFConnector(fserverAddr);
				File file = new File(localFileName);
				if(conexion.downloadFile(targetFileHash, file))
					result = true;
			} catch (IOException e) {
				System.err.println("Error IO NFControllerLogicP2P");
			}
		}
		
		



		return result;
	}

	/**
	 * Método para descargar un fichero del peer servidor de ficheros
	 * 
	 * @param serverAddressList La lista de direcciones de los servidores a los que
	 *                          se conectará
	 * @param targetFileHash    Hash completo del fichero a descargar
	 * @param localFileName     Nombre con el que se guardará el fichero descargado
	 */
	public boolean downloadFileFromMultipleServers(LinkedList<InetSocketAddress> serverAddressList,
			String targetFileHash, String localFileName) {
		boolean downloaded = false;

		if (serverAddressList == null) {
			System.err.println("* Cannot start download - No list of server addresses provided");
			return false;
		}
		/*
		 * TODO: Crear un objeto NFConnector para establecer la conexión con cada
		 * servidor de ficheros, y usarlo para descargar un trozo (chunk) del fichero
		 * mediante su método "downloadFileChunk". Se debe comprobar previamente si ya
		 * existe un fichero con el mismo nombre en esta máquina, en cuyo caso se
		 * informa y no se realiza la descarga. Si todo va bien, imprimir mensaje
		 * informando de que se ha completado la descarga.
		 */
		/*
		 * TODO: Las excepciones que puedan lanzarse deben ser capturadas y tratadas en
		 * este método. Si se produce una excepción de entrada/salida (error del que no
		 * es posible recuperarse), se debe informar sin abortar el programa
		 */



		return downloaded;
	}

	/**
	 * Método para obtener el puerto de escucha de nuestro servidor de ficheros en
	 * segundo plano
	 * 
	 * @return El puerto en el que escucha el servidor, o 0 en caso de error.
	 */
	public int getServerPort() {
		/*
		 * TODO: Devolver el puerto de escucha de nuestro servidor de ficheros en
		 * segundo plano
		 */


		return nfserver.getPort();
	}

	/**
	 * Método para detener nuestro servidor de ficheros en segundo plano
	 * 
	 */
	public void stopBackgroundFileServer() {
		/*
		 * TODO: Enviar señal para detener nuestro servidor de ficheros en segundo plano
		 */
		
		nfserver.stopServer();
		nfserver = null;
	}

}
