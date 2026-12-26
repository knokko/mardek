package com.github.knokko.bitser.connection;

import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BitServerControllerMapping {

	record ViewEntry(
			Object targetObject,
			BitConnectionView view,
			String elementsReferenceLabel,
			String referenceTargetLabel
	) {}

	private final Map<BitServerController, Long> controllerToID = new IdentityHashMap<>();
	private final Map<Long, BitServerController> idToController = new HashMap<>();
	private final Map<Object, BitServerController> targetToController = new IdentityHashMap<>();
	private final ReadWriteLock lock = new ReentrantReadWriteLock();

	private long nextID = 0L;

	public void addIfNotPresent(
			BitServerContext context,
			Collection<?> objects,
			List<? extends BitConnectionView> views,
			String elementsReferenceLabel,
			String referenceTargetLabel
	) {
		lock.writeLock().lock();
		try {
			var remainingViews = new ArrayDeque<ViewEntry>();

			for (var object : objects) {
				for (var view : views.reversed()) remainingViews.push(new ViewEntry(
						object, view, elementsReferenceLabel, referenceTargetLabel
				));
			}

			while (!remainingViews.isEmpty()) {
				var nextViewPair = remainingViews.pop();

				var controller = targetToController.get(nextViewPair.targetObject);
				if (controller == null) {
					controller = nextViewPair.view.initializeController(
							context,
							nextViewPair.targetObject,
							nextViewPair.elementsReferenceLabel,
							nextViewPair.referenceTargetLabel
					);
					controllerToID.put(controller, nextID);
					idToController.put(nextID, controller);
					targetToController.put(controller.getTargetObject(), controller);
					nextID += 1;
				}

				boolean didModify = controller.addViewIfNotPresent(nextViewPair.view);
				if (didModify) {
					controller.getChildViews(remainingViews);
				}
			}
		} finally {
			lock.writeLock().unlock();
		}
	}

	public void remove(Object target) {
		lock.writeLock().lock();
		try {
			var controller = targetToController.remove(target);
			if (controller == null) throw new IllegalArgumentException("No controller was registered for " + target);
			long id = controllerToID.remove(controller);
			idToController.remove(id);
			controller.close();
		} finally {
			lock.writeLock().unlock();
		}
	}

	public long getIdForController(BitServerController controller) {
		lock.readLock().lock();
		try {
			return controllerToID.get(controller);
		} finally {
			lock.readLock().unlock();
		}
	}

	public BitServerController getControllerByIdOrNull(long id) {
		lock.readLock().lock();
		try {
			return idToController.get(id);
		} finally {
			lock.readLock().unlock();
		}
	}

	public BitServerController getControllerById(long id) {
		return Objects.requireNonNull(getControllerByIdOrNull(id));
	}

	public BitServerController getControllerByTargetOrNull(Object target) {
		lock.readLock().lock();
		try {
			return targetToController.get(target);
		} finally {
			lock.readLock().unlock();
		}
	}

	public BitServerController getControllerByTarget(Object target) {
		var controller = getControllerByTargetOrNull(target);
		if (controller == null) throw new IllegalArgumentException("No controller is registered for " + target);
		return controller;
	}

	public void close() {
		lock.writeLock().lock();
		idToController.values().forEach(BitServerController::close);
		idToController.clear();
		targetToController.clear();
		controllerToID.clear();
		lock.writeLock().unlock();
	}
}
