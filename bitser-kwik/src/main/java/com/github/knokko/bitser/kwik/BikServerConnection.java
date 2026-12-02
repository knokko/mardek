package com.github.knokko.bitser.kwik;

import com.github.knokko.bitser.connection.BitServerContext;
import tech.kwik.core.QuicConnection;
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

			var dataInput = new DataInputStream(mainStream.getInputStream());
			while (true) {
				int requestedStreamID = dataInput.readInt();
				if (requestedStreamID == -1) continue; // -1 indicates a keep-alive signal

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
						() -> {
							nextStream.resetStream(0L);
							nextStream.abortReading(0L);
						},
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
}
