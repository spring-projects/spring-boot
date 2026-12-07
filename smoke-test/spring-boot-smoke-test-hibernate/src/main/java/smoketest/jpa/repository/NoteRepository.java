/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.jpa.repository;

import java.util.List;

import smoketest.jpa.domain.Note;

public interface NoteRepository {

	List<Note> findAll();

}
