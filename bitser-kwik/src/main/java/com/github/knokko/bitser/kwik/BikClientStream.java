package com.github.knokko.bitser.kwik;

import com.github.knokko.bitser.connection.BitClientStream;
import com.github.knokko.bitser.connection.ConnectionHelper;
import com.github.knokko.bitser.io.BitInputStream;
import com.github.knokko.bitser.io.BitOutputStream;
import tech.kwik.core.QuicStream;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

class BikClientStream implements BitClientStream {

	private final Supplier<CompletableFuture<QuicStream>> requestStream;
	final Factory factory;
	private final Object sendLock = new Object();
	private CompletableFuture<QuicStream> getStream;

	BikClientStream(Supplier<CompletableFuture<QuicStream>> requestStream, Factory factory) {
		this.requestStream = requestStream;
		this.factory = factory;
	}

	@Override
	public Factory getFactory() {
		return factory;
	}

	@Override
	public synchronized void start(ConnectionHelper.BitReader processInput) {
		if (getStream != null) throw new IllegalStateException("Already started");
		getStream = requestStream.get();
		getStream.whenComplete((quicStream, failed) -> {
			if (quicStream == null) return;
			var readThread = new Thread(() -> {
				try {
					processInput.read(new BitInputStream(quicStream.getInputStream()));
				} catch (Throwable closed) {
					if (!(closed instanceof IOException)) {
						System.err.println("BikClientStream.start: read thread died: " + closed.getMessage());
					}
					quicStream.resetStream(0L);
				} finally {
					quicStream.abortReading(0L);
				}
			});
			readThread.setName("BikClientStream.start.processInput");
			readThread.setDaemon(true);
			readThread.start();
		});
	}

	@Override
	public void send(ConnectionHelper.BitWriter sendFrame) {
		if (getStream == null) throw new IllegalStateException("Not yet started");

		synchronized(sendLock) {
			try {
				var output = new BitOutputStream(getStream.get(1, TimeUnit.MINUTES).getOutputStream());
				sendFrame.write(output);
				output.flush();
			} catch (Throwable failed) {
				throw new RuntimeException(failed);
			}
		}
	}

	@Override
	public void close() {
		if (getStream != null) {
			try {
				var stream = getStream.get(1, TimeUnit.MINUTES);
				stream.resetStream(0L);
				stream.abortReading(0L);
			} catch (Throwable e) {
				throw new RuntimeException(e);
			}
		}
	}
}
