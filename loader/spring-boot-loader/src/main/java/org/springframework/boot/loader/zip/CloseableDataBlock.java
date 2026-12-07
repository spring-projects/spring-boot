/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.zip;

import java.io.Closeable;

/**
 * A {@link Closeable} {@link DataBlock}.
 *
 * @author Phillip Webb
 * @since 3.2.0
 */
public interface CloseableDataBlock extends DataBlock, Closeable {

}
