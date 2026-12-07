/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr;

import java.util.Collection;
import java.util.List;

import org.springframework.boot.build.bom.Library;

/**
 * Resolves upgrades for the libraries in a bom.
 *
 * @author Andy Wilkinson
 */
interface UpgradeResolver {

	/**
	 * Resolves the upgrades to be applied to the given {@code libraries}.
	 * @param librariesToUpgrade the libraries to upgrade
	 * @param libraries all libraries
	 * @return the upgrades
	 */
	List<Upgrade> resolveUpgrades(Collection<Library> librariesToUpgrade, Collection<Library> libraries);

}
