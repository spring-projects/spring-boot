/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.webservices;

import java.io.StringReader;
import java.time.LocalDate;

import javax.xml.transform.stream.StreamSource;

import org.junit.jupiter.api.Test;
import smoketest.webservices.service.HumanResourceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webservices.test.autoconfigure.server.WebServiceServerTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.ws.test.server.MockWebServiceClient;
import org.springframework.ws.test.server.RequestCreators;
import org.springframework.ws.test.server.ResponseMatchers;

import static org.mockito.BDDMockito.then;

/**
 * Tests for {@link SampleWsApplicationTests} that use {@link WebServiceServerTest} and
 * {@link MockWebServiceClient}.
 *
 * @author Andy Wilkinson
 * @author Stephane Nicoll
 */
@WebServiceServerTest
class WebServiceServerTestSampleWsApplicationTests {

	@MockitoBean
	HumanResourceService service;

	@Autowired
	private MockWebServiceClient client;

	@Test
	void testSendingHolidayRequest() {
		String request = """
				<hr:HolidayRequest xmlns:hr="https://company.example.com/hr/schemas">
					<hr:Holiday>
						<hr:StartDate>2013-10-20</hr:StartDate>
						<hr:EndDate>2013-11-22</hr:EndDate>
					</hr:Holiday>
					<hr:Employee>
						<hr:Number>1</hr:Number>
						<hr:FirstName>John</hr:FirstName>
						<hr:LastName>Doe</hr:LastName>
					</hr:Employee>
				</hr:HolidayRequest>""";
		StreamSource source = new StreamSource(new StringReader(request));
		this.client.sendRequest(RequestCreators.withPayload(source)).andExpect(ResponseMatchers.noFault());
		then(this.service).should().bookHoliday(LocalDate.of(2013, 10, 20), LocalDate.of(2013, 11, 22), "John Doe");
	}

}
