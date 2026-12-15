package fr.patch.createadapted;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logs each event once, so that code called every frame does not flood the log. */
public final class PatchLog {
	static final Logger LOGGER = LoggerFactory.getLogger("Create Adapted Registry Fix");
	private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

	private PatchLog() {}

	public static void active(String where) {
		if (LOGGED.add(where))
			LOGGER.info("Fix active: {}", where);
	}

	public static void skippedModel(Object state, IllegalArgumentException cause) {
		if (LOGGED.add("model:" + state))
			LOGGER.warn("Fix active: skipped a Create model that no longer matches its block ({})", state, cause);
	}
}
