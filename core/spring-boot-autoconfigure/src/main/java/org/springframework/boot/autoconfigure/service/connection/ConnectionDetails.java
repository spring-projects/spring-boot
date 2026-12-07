/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.service.connection;

import org.springframework.boot.origin.OriginProvider;

/**
 * Base interface for types that provide the details required to establish a connection to
 * a remote service.
 * <p>
 * Implementation classes can also implement {@link OriginProvider} in order to provide
 * origin information.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @since 3.1.0
 */
public interface ConnectionDetails {

}
