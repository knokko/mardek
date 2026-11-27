package com.github.knokko.bitser.kwik;

import com.github.knokko.bitser.connection.BitServerContext;
import tech.kwik.core.QuicConnection;
import tech.kwik.core.QuicStream;
import tech.kwik.core.server.ApplicationProtocolConnection;

import java.io.*;

class BikServerConnection implements ApplicationProtocolConnection {

	private final BikServerProtocol bikProtocol;
	private final BitServerContext context;
	private final QuicConnection clientConnection;

	BikServerConnection(
			BikServerProtocol bikProtocol,
			BitServerContext context,
			QuicConnection clientConnection
	) {
		this.bikProtocol = bikProtocol;
		this.context = context;
		this.clientConnection = clientConnection;
	}

	void start() {
		var thread = new Thread(this::run);
		thread.setName("BikServerConnection");
		thread.setDaemon(true);
		thread.start();
	}

	private void run() {
		try {
			var mainStream = clientConnection.createStream(true);

			var account = bikProtocol.runHandshake(clientConnection, mainStream);
			if (account == null) {
				System.err.println("Closed connection because handshake failed");
				clientConnection.close();
				return;
			}

			var keepAliveThread = new Thread(() -> this.runKeepAlive(mainStream));
			keepAliveThread.setName("BikServerConnection.keepAlive");
			keepAliveThread.setDaemon(true);
			keepAliveThread.start();

			var dataInput = new DataInputStream(mainStream.getInputStream());
			while (true) {
				int requestedStreamID = dataInput.readInt();
				long controllerID = dataInput.readLong();
				int viewID = dataInput.readInt();
				var controller = context.controllerMapping().getControllerById(controllerID);

				var nextStream = clientConnection.createStream(controller.shouldBeBidirectional(viewID));
				OutputStream toClient = nextStream.getOutputStream();
				var dataOutput = new DataOutputStream(toClient);
				dataOutput.writeInt(requestedStreamID);
				dataOutput.flush();

				InputStream fromClient = null;
				if (nextStream.isBidirectional()) fromClient = nextStream.getInputStream();
				controller.addClient(
						toClient,
						fromClient,
						() -> nextStream.resetStream(0L),
						clientConnection,
						viewID
				);
			}
		} catch (IOException disconnected) {
			System.out.println("BikServerConnection disconnected: " + disconnected.getMessage());
		} finally {
			clientConnection.close();
		}
	}

	private void runKeepAlive(QuicStream mainStream) {
		try {
			while (true) {
				mainStream.getOutputStream().write(123);
				mainStream.getOutputStream().flush();
				//noinspection BusyWait
				Thread.sleep(10_000L);
			}
		} catch (Throwable died) {
			if (!(died instanceof IOException)) {
				System.err.println("BikServerConnection keep-alive died unexpectedly: " + died.getMessage());
			}
		} finally {
			clientConnection.close();
		}
	}
}
