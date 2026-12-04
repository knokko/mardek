package com.github.knokko.bitser.connection;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Semaphore;

public class BitServerChangeNotifier {

	private final Map<Class<?>, Collection<Semaphore>> subscriptions = new ConcurrentHashMap<>();

	public void subscribe(Semaphore toSignal, Class<?> classOfInterest) {
		var listForClass = subscriptions.computeIfAbsent(classOfInterest, _ -> new CopyOnWriteArrayList<>());
		listForClass.add(toSignal);
	}

	public void notify(Class<?> classOfWhichAnObjectChanged) {
		var subscribers = subscriptions.get(classOfWhichAnObjectChanged);
		if (subscribers != null) subscribers.forEach(Semaphore::release);
	}
}
