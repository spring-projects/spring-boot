/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.webservices.service;

import java.time.LocalDate;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.stereotype.Service;

@Service
class StubHumanResourceService implements HumanResourceService {

	private static final Log logger = LogFactory.getLog(StubHumanResourceService.class);

	@Override
	public void bookHoliday(LocalDate startDate, LocalDate endDate, String name) {
		logger.info("Booking holiday for [" + startDate + " - " + endDate + "] for [" + name + "]");
	}

}
