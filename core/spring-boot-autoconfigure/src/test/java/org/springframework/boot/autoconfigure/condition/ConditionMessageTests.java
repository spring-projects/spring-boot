/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.condition;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.condition.ConditionMessage.Style;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ConditionMessage}.
 *
 * @author Phillip Webb
 */
class ConditionMessageTests {

	@Test
	void isEmptyWhenEmptyShouldReturnTrue() {
		ConditionMessage message = ConditionMessage.empty();
		assertThat(message.isEmpty()).isTrue();
	}

	@Test
	void isEmptyWhenNotEmptyShouldReturnFalse() {
		ConditionMessage message = ConditionMessage.of("Test");
		assertThat(message.isEmpty()).isFalse();
	}

	@Test
	void toStringWhenEmptyShouldReturnEmptyString() {
		ConditionMessage message = ConditionMessage.empty();
		assertThat(message).hasToString("");
	}

	@Test
	void toStringWhenHasMessageShouldReturnMessage() {
		ConditionMessage message = ConditionMessage.of("Test");
		assertThat(message).hasToString("Test");
	}

	@Test
	void appendWhenHasExistingMessageShouldAddSpace() {
		ConditionMessage message = ConditionMessage.of("a").append("b");
		assertThat(message).hasToString("a b");
	}

	@Test
	void appendWhenAppendingNullShouldDoNothing() {
		ConditionMessage message = ConditionMessage.of("a").append(null);
		assertThat(message).hasToString("a");
	}

	@Test
	void appendWhenNoMessageShouldNotAddSpace() {
		ConditionMessage message = ConditionMessage.empty().append("b");
		assertThat(message).hasToString("b");
	}

	@Test
	void andConditionWhenUsingClassShouldIncludeCondition() {
		ConditionMessage message = ConditionMessage.empty().andCondition(Test.class).because("OK");
		assertThat(message).hasToString("@Test OK");
	}

	@Test
	void andConditionWhenUsingStringShouldIncludeCondition() {
		ConditionMessage message = ConditionMessage.empty().andCondition("@Test").because("OK");
		assertThat(message).hasToString("@Test OK");
	}

	@Test
	void andConditionWhenIncludingDetailsShouldIncludeCondition() {
		ConditionMessage message = ConditionMessage.empty().andCondition(Test.class, "(a=b)").because("OK");
		assertThat(message).hasToString("@Test (a=b) OK");
	}

	@Test
	void ofCollectionShouldCombine() {
		List<ConditionMessage> messages = new ArrayList<>();
		messages.add(ConditionMessage.of("a"));
		messages.add(ConditionMessage.of("b"));
		ConditionMessage message = ConditionMessage.of(messages);
		assertThat(message).hasToString("a; b");
	}

	@Test
	void ofCollectionWhenNullShouldReturnEmpty() {
		ConditionMessage message = ConditionMessage.of((List<ConditionMessage>) null);
		assertThat(message.isEmpty()).isTrue();
	}

	@Test
	void forConditionShouldIncludeCondition() {
		ConditionMessage message = ConditionMessage.forCondition("@Test").because("OK");
		assertThat(message).hasToString("@Test OK");
	}

	@Test
	void forConditionShouldNotAddExtraSpaceWithEmptyCondition() {
		ConditionMessage message = ConditionMessage.forCondition("").because("OK");
		assertThat(message).hasToString("OK");
	}

	@Test
	void forConditionWhenClassShouldIncludeCondition() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class, "(a=b)").because("OK");
		assertThat(message).hasToString("@Test (a=b) OK");
	}

	@Test
	void foundExactlyShouldConstructMessage() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).foundExactly("abc");
		assertThat(message).hasToString("@Test found abc");
	}

	@Test
	void foundWhenSingleElementShouldUseSingular() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).found("bean", "beans").items("a");
		assertThat(message).hasToString("@Test found bean a");
	}

	@Test
	void foundNoneAtAllShouldConstructMessage() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).found("no beans").atAll();
		assertThat(message).hasToString("@Test found no beans");
	}

	@Test
	void foundWhenMultipleElementsShouldUsePlural() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class)
			.found("bean", "beans")
			.items("a", "b", "c");
		assertThat(message).hasToString("@Test found beans a, b, c");
	}

	@Test
	void foundWhenQuoteStyleShouldQuote() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class)
			.found("bean", "beans")
			.items(Style.QUOTE, "a", "b", "c");
		assertThat(message).hasToString("@Test found beans 'a', 'b', 'c'");
	}

	@Test
	void didNotFindWhenSingleElementShouldUseSingular() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).didNotFind("class", "classes").items("a");
		assertThat(message).hasToString("@Test did not find class a");
	}

	@Test
	void didNotFindWhenMultipleElementsShouldUsePlural() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class)
			.didNotFind("class", "classes")
			.items("a", "b", "c");
		assertThat(message).hasToString("@Test did not find classes a, b, c");
	}

	@Test
	void resultedInShouldConstructMessage() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).resultedIn("Green");
		assertThat(message).hasToString("@Test resulted in Green");
	}

	@Test
	void notAvailableShouldConstructMessage() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).notAvailable("JMX");
		assertThat(message).hasToString("@Test JMX is not available");
	}

	@Test
	void availableShouldConstructMessage() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).available("JMX");
		assertThat(message).hasToString("@Test JMX is available");
	}

	@Test
	void quotedItemsUseSingularWhenOnlyOneItemIsNotNull() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class)
			.found("bean", "beans")
			.items(Style.QUOTE, Arrays.asList(null, "a", null));
		assertThat(message).hasToString("@Test found bean 'a'");
	}

	@Test
	void itemsUseSingularWithoutTrailingSpaceWhenAllItemsAreNull() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class)
			.didNotFind("bean", "beans")
			.items(Arrays.asList(null, null));
		assertThat(message).hasToString("@Test did not find bean");
	}

	@Test
	void itemsPreserveEmptyStringsAndSkipNullsBetweenItems() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class)
			.found("bean", "beans")
			.items(Arrays.asList("", null, "b"));
		assertThat(message).hasToString("@Test found beans , b");
	}

	@Test
	void itemsFallBackToPluralWhenSingularIsEmpty() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).found("", "beans").items("a");
		assertThat(message).hasToString("@Test found beans a");
	}

	@Test
	void itemsKeepSeparatorBeforeSingleEmptyString() {
		ConditionMessage message = ConditionMessage.forCondition(Test.class).found("bean", "beans").items("");
		assertThat(message).hasToString("@Test found bean ");
	}

	@Test
	void itemsTolerateNullInput() {
		Collection<?> items = null;
		ConditionMessage message = ConditionMessage.forCondition(Test.class).didNotFind("item").items(items);
		assertThat(message).hasToString("@Test did not find item");
	}

	@Test
	void quotedItemsTolerateNullInput() {
		Collection<?> items = null;
		ConditionMessage message = ConditionMessage.forCondition(Test.class)
			.didNotFind("item")
			.items(Style.QUOTE, items);
		assertThat(message).hasToString("@Test did not find item");
	}

}
