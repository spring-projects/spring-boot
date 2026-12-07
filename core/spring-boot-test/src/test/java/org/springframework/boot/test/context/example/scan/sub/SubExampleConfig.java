/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context.example.scan.sub;

import org.springframework.boot.SpringBootConfiguration;

/**
 * Example config used in {@code AnnotatedClassFinderTests}. Should not be found since
 * scanner should only search upwards.
 *
 * @author Phillip Webb
 */
@SpringBootConfiguration
public class SubExampleConfig {

}
