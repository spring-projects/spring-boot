/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationprocessor.fieldvalues.javac;

/**
 * Reflection base alternative for {@code com.sun.source.tree.TreeVisitor}.
 *
 * @author Phillip Webb
 */
interface TreeVisitor {

	void visitVariable(VariableTree variable) throws Exception;

}
