/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.availability;

/**
 * Tagging interface used on {@link ApplicationAvailability} states. This interface is
 * usually implemented on an {@code enum} type.
 *
 * @author Phillip Webb
 * @since 2.3.0
 * @see LivenessState
 * @see ReadinessState
 */
public interface AvailabilityState {

}
