/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.autoconfigureprocessor;

import org.springframework.boot.autoconfigureprocessor.TestManagementContextConfiguration.Type;

/**
 * Tests {@code @ManagementContextConfiguration} with an explicit type.
 *
 * @author Manthan Sharma
 */
@TestManagementContextConfiguration(Type.CHILD)
class TestManagementContextConfigurationConfiguration {

}
