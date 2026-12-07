/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigureprocessor;

import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

/**
 * Test @AutoConfiguration aliases together with @AutoConfigureBefore
 * and @AutoConfigureAfter.
 *
 * @author Moritz Halbritter
 */
@TestAutoConfigureBefore(value = InputStream.class, name = { "test.before1", "test.before2" })
@TestAutoConfigureAfter(value = OutputStream.class, name = { "test.after1", "test.after2" })
@TestAutoConfiguration(before = ObjectInputStream.class, beforeName = { "test.before3", "test.before4" },
		after = ObjectOutputStream.class, afterName = { "test.after3", "test.after4" })
class TestMergedAutoConfigurationConfiguration {

}
