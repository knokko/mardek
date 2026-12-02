package com.github.knokko.bitser.connection;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BitServer<T> {

	private static final BitServerContext.GlobalRunnable SERVER_STOPPED = () -> {};

	public final T rootStruct;
	private final List<BitStructConnectionView> rootViews;
	public final BitServerContext context;
	public final ReentrantReadWriteLock globalLock = new ReentrantReadWriteLock();
	public final BlockingQueue<BitServerContext.GlobalRunnable> globalQueue = new ArrayBlockingQueue<>(100);
	public final BitServerControllerMapping controllerMapping = new BitServerControllerMapping();

	private volatile boolean didStart, didStop;

	public BitServer(
			T rootStruct, List<BitStructConnectionView> rootViews,
			BitServerOperationRegistry operationRegistry, BitServerContext.RespondToClient respondToClient
	) {
		this.rootStruct = rootStruct;
		this.rootViews = rootViews;
		this.context = new BitServerContext(
				rootStruct, controllerMapping, operationRegistry,
				globalLock, globalQueue, respondToClient
		);
	}

	public void start() {
		if (didStart) throw new IllegalStateException("Already started");
		didStart = true;
		controllerMapping.addIfNotPresent(context, List.of(rootStruct), rootViews, new ArrayList<>());

		var globalThread = new Thread(() -> {
			while (true) {
				BitServerContext.GlobalRunnable nextTask;
				try {
					nextTask = globalQueue.take();
				} catch (InterruptedException e) {
					throw new RuntimeException(e);
				}
				if (nextTask == SERVER_STOPPED) return;

				globalLock.writeLock().lock();
				try {
					nextTask.run();
				} catch (Throwable taskFailed) {
					System.err.println("Global task failed:");
					//noinspection CallToPrintStackTrace
					taskFailed.printStackTrace();
				} finally {
					globalLock.writeLock().unlock();
				}
			}
		});
		globalThread.setName("BikServer.globalQueue");
		globalThread.setDaemon(true);
		globalThread.start();

	}

	public void stop() {
		if (!didStart) throw new IllegalStateException("Not yet started");
		if (didStop) throw new IllegalStateException("Already stopped");
		didStop = true;

		controllerMapping.close();
		try {
			globalQueue.put(SERVER_STOPPED);
		} catch (InterruptedException e) {
			System.err.println("Interrupted during SERVER_STOPPED insertion");
		}
	}
}
