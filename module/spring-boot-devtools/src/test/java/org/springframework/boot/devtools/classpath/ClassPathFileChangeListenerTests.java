/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.classpath;

import java.io.File;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.boot.devtools.filewatch.ChangedFile;
import org.springframework.boot.devtools.filewatch.ChangedFiles;
import org.springframework.boot.devtools.filewatch.FileSystemWatcher;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

/**
 * Tests for {@link ClassPathFileChangeListener}.
 *
 * @author Phillip Webb
 */
@ExtendWith(MockitoExtension.class)
class ClassPathFileChangeListenerTests {

	@Mock
	private ApplicationEventPublisher eventPublisher;

	@Mock
	private ClassPathRestartStrategy restartStrategy;

	@Mock
	private FileSystemWatcher fileSystemWatcher;

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void eventPublisherMustNotBeNull() {
		assertThatIllegalArgumentException()
			.isThrownBy(() -> new ClassPathFileChangeListener(null, this.restartStrategy, this.fileSystemWatcher))
			.withMessageContaining("'eventPublisher' must not be null");
	}

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void restartStrategyMustNotBeNull() {
		assertThatIllegalArgumentException()
			.isThrownBy(() -> new ClassPathFileChangeListener(this.eventPublisher, null, this.fileSystemWatcher))
			.withMessageContaining("'restartStrategy' must not be null");
	}

	@Test
	void sendsEventWithoutRestart() {
		testSendsEvent(false);
		then(this.fileSystemWatcher).should(never()).stop();
	}

	@Test
	void sendsEventWithRestart() {
		testSendsEvent(true);
		then(this.fileSystemWatcher).should().stop();
	}

	private void testSendsEvent(boolean restart) {
		ClassPathFileChangeListener listener = new ClassPathFileChangeListener(this.eventPublisher,
				this.restartStrategy, this.fileSystemWatcher);
		File directory = new File("s1");
		File file = new File("f1");
		ChangedFile file1 = new ChangedFile(directory, file, ChangedFile.Type.ADD);
		ChangedFile file2 = new ChangedFile(directory, file, ChangedFile.Type.ADD);
		Set<ChangedFile> files = new LinkedHashSet<>();
		files.add(file1);
		files.add(file2);
		ChangedFiles changedFiles = new ChangedFiles(new File("source"), files);
		Set<ChangedFiles> changeSet = Collections.singleton(changedFiles);
		if (restart) {
			given(this.restartStrategy.isRestartRequired(file2)).willReturn(true);
		}
		listener.onChange(changeSet);
		then(this.eventPublisher).should()
			.publishEvent(assertArg((applicationEvent) -> assertThat(applicationEvent)
				.isInstanceOfSatisfying(ClassPathChangedEvent.class, (classPathChangedEvent) -> {
					assertThat(classPathChangedEvent.getChangeSet()).isEqualTo(changeSet);
					assertThat(classPathChangedEvent.isRestartRequired()).isEqualTo(restart);
				})));
	}

}
