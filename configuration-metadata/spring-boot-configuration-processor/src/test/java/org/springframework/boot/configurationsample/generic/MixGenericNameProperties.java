/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.generic;

/**
 * Properties with unresolved generic types that use identical generic parameter names but
 * differ in their positions.
 *
 * @param <C> mapping name type
 * @param <B> mapping value type
 * @author Dmytro Nosan
 */
public class MixGenericNameProperties<B, C extends Number> extends AbstractGenericProperties<String, C, B> {

}
