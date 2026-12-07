/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.lombok;

import lombok.Data;

/**
 * Lombok POJO for use with samples.
 *
 * @author Stephane Nicoll
 */
@Data
@SuppressWarnings("unused")
public class SimpleLombokPojo {

	private int value;

}
