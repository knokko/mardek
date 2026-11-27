package com.github.knokko.bitser.kwik;

import com.github.knokko.bitser.connection.BitClientStruct;
import com.github.knokko.bitser.connection.BitStructConnectionView;
import tech.kwik.core.QuicClientConnection;
import tech.kwik.core.QuicConnection;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class BikClient {

	public static BitClientStruct connect(
			URI uri, String protocol,
			BitStructConnectionView rootView, int rootViewID,
			BikClientProtocol bikProtocol
	) throws IOException {
		var builder = QuicClientConnection.newBuilder()
				.uri(uri)
				.applicationProtocol(protocol)
				.maxOpenPeerInitiatedUnidirectionalStreams(10_000)
				.maxOpenPeerInitiatedBidirectionalStreams(10_000);
		bikProtocol.configureConnection(builder);

		var connection = builder.build();

		var rootStructFuture = new CompletableFuture<BitClientStruct>();

		BikClientStreamFactory[] streamFactory = { null };

		connection.setPeerInitiatedStreamCallback(stream -> {

			if (streamFactory[0] == null) {
				try {
					//noinspection ResultOfMethodCallIgnored
					stream.getInputStream().read(); // Skip the first (dummy) byte

					bikProtocol.runHandshake(stream);

					var mainStreamOutput = new DataOutputStream(stream.getOutputStream());
					streamFactory[0] = new BikClientStreamFactory(mainStreamOutput);

					var rootConnection = new BitClientStruct(
							rootView,
							streamFactory[0].createStream(0, rootViewID),
							streamFactory[0],
							0
					);
					rootStructFuture.complete(rootConnection);
					runKeepAliveThread(connection, mainStreamOutput);
				} catch (Throwable failed) {
					rootStructFuture.completeExceptionally(failed);
				}

			} else {
				streamFactory[0].addStream(stream);
			}
		});
		connection.connect();

		try {
			return rootStructFuture.get(10, TimeUnit.SECONDS);
		} catch (Throwable failed) {
			throw new IOException(failed);
		}
	}

	private static void runKeepAliveThread(QuicConnection connection, DataOutputStream mainStreamOutput) {
		var keepAliveThread = new Thread(() -> {
			try {
				while (true) {
					synchronized (mainStreamOutput) {
						mainStreamOutput.writeInt(-1);
						mainStreamOutput.flush();
					}
					//noinspection BusyWait
					Thread.sleep(10_000L);
				}
			} catch (IOException lostConnection) {
				System.err.println("Keep-alive thread lost connection: " + lostConnection.getMessage());
			} catch (InterruptedException interrupted) {
				System.err.println("Keep-alive thread was interrupted");
			}
			finally {
				connection.close();
			}
		});
		keepAliveThread.setName("BikClient.keepAlive");
		keepAliveThread.setDaemon(true);
		keepAliveThread.start();
	}
}
