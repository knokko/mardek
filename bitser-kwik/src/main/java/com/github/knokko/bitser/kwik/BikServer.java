package com.github.knokko.bitser.kwik;

import com.github.knokko.bitser.connection.*;
import com.github.knokko.bitser.io.BitOutputStream;
import tech.kwik.core.QuicConnection;
import tech.kwik.core.server.ServerConnectionConfig;
import tech.kwik.core.server.ServerConnector;

import java.io.DataOutputStream;
import java.io.IOException;
import java.security.cert.CertificateException;
import java.util.List;

public class BikServer {

	private static void respondToClient(
			Object connectionHandle, int responseID, ConnectionHelper.BitWriter writeResponse
	) {
		var responseThread = new Thread(() -> {
			var connection = (QuicConnection) connectionHandle;

			try {
				var stream = connection.createStream(false);
				var rawOutput = stream.getOutputStream();
				var dataOutput = new DataOutputStream(rawOutput);
				dataOutput.writeInt(responseID);
				var output = new BitOutputStream(rawOutput);
				writeResponse.write(output);
				output.flush();
			} catch (Throwable failed) {
				System.err.println("Failed to send response to client: " + failed.getMessage());
			}
		});
		responseThread.setName("BikServer.respondToClient");
		responseThread.start();
	}

	public static <T> void run(
			BikServerProtocol bikProtocol, String protocolName,
			T rootStruct, List<BitStructConnectionView> rootViews, BitServerOperationRegistry operationRegistry
	) throws CertificateException, IOException {
		var configBuilder = ServerConnectionConfig.builder()
				.maxTotalPeerInitiatedBidirectionalStreams(0)
				.maxTotalPeerInitiatedUnidirectionalStreams(0)
				.maxOpenPeerInitiatedBidirectionalStreams(0)
				.maxOpenPeerInitiatedUnidirectionalStreams(0);

		bikProtocol.configureConfig(configBuilder);
		var config = configBuilder.build();

		var connectorBuilder = ServerConnector.builder().withConfiguration(config);

		bikProtocol.configureConnector(connectorBuilder);

		var bitServer = new BitServer<>(rootStruct, rootViews, operationRegistry, BikServer::respondToClient);

		try (var connector = connectorBuilder.build()) {
			connector.registerApplicationProtocol(
					protocolName, new BikServerConnectionFactory(bikProtocol, bitServer.context)
			);
			bitServer.start();
			connector.start();
			bikProtocol.waitUntilServerShouldStop(bitServer.context);
		} finally {
			bitServer.stop();
		}
	}
}
