/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.sql.init;

/**
 * Helper to get the settings used by the {@link AbstractScriptDatabaseInitializer}.
 *
 * @author Phillip Webb
 */
public final class ScriptDatabaseInitializerSettings {

	private ScriptDatabaseInitializerSettings() {
	}

	public static DatabaseInitializationSettings get(AbstractScriptDatabaseInitializer initializer) {
		return initializer.getSettings();
	}

}
