/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.jpa.repository;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import smoketest.jpa.domain.Note;

import org.springframework.stereotype.Repository;

@Repository
class JpaNoteRepository implements NoteRepository {

	@PersistenceContext
	@SuppressWarnings("NullAway.Init")
	private EntityManager entityManager;

	@Override
	public List<Note> findAll() {
		return this.entityManager.createQuery("SELECT n FROM Note n", Note.class).getResultList();
	}

}
