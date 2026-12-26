package com.github.knokko.bitser.connection;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Deque;

public abstract class BitServerController {

	static final int WRITE_KEEP_ALIVE_TEST_PERIOD = 100;

	final BitServerContext context;

	BitServerController(BitServerContext context) {
		this.context = context;
	}

	abstract Object getTargetObject();

	public abstract void addClient(
			OutputStream toClient, InputStream fromClient, Runnable closeStream,
			Object connectionHandle, int viewID
	);

	public abstract boolean shouldBeBidirectional(int viewID);

	abstract boolean addViewIfNotPresent(BitConnectionView view);

	abstract void getChildViews(Deque<BitServerControllerMapping.ViewEntry> destination);

	abstract void close();
}
