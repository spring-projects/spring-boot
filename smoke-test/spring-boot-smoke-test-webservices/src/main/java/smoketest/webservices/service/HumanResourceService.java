/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.webservices.service;

import java.time.LocalDate;

public interface HumanResourceService {

	void bookHoliday(LocalDate startDate, LocalDate endDate, String name);

}
