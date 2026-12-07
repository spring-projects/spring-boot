/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.web.thymeleaf;

import org.jspecify.annotations.Nullable;

public interface MessageRepository {

	Iterable<Message> findAll();

	Message save(Message message);

	@Nullable Message findMessage(Long id);

	void deleteMessage(Long id);

}
