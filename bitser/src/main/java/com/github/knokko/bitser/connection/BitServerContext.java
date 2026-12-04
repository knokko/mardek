package com.github.knokko.bitser.connection;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public record BitServerContext(
		Object rootStruct,
		BitServerControllerMapping controllerMapping,
		BitServerChangeNotifier changeNotifier,
		BitServerOperationRegistry operationRegistry,
		ReentrantReadWriteLock globalLock,
		BlockingQueue<GlobalRunnable> globalQueue,
		RespondToClient respondToClient
) {

	@FunctionalInterface
	public interface GlobalRunnable {

		void run() throws Throwable;
	}

	@FunctionalInterface
	public interface RespondToClient {

		void send(Object connectionHandle, int responseID, ConnectionHelper.BitWriter writeData);
	}
}
