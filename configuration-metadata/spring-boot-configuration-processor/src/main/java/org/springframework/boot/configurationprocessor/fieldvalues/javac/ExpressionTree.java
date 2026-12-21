/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationprocessor.fieldvalues.javac;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Reflection based access to {@code com.sun.source.tree.ExpressionTree}.
 *
 * @author Phillip Webb
 * @author Stephane Nicoll
 * @author Ali Hossam
 */
class ExpressionTree extends ReflectionWrapper {

	private final Class<?> literalTreeType = findClass("com.sun.source.tree.LiteralTree");

	private final Method literalValueMethod = findMethod(this.literalTreeType, "getValue");

	private final Class<?> methodInvocationTreeType = findClass("com.sun.source.tree.MethodInvocationTree");

	private final Method methodInvocationArgumentsMethod = findMethod(this.methodInvocationTreeType, "getArguments");

	private final Class<?> newClassTreeType = findClass("com.sun.source.tree.NewClassTree");

	private final Class<?> memberSelectTreeType = findClass("com.sun.source.tree.MemberSelectTree");

	private final Method memberSelectTreeExpressionMethod = findMethod(this.memberSelectTreeType, "getExpression");

	private final Method memberSelectTreeIdentifierMethod = findMethod(this.memberSelectTreeType, "getIdentifier");

	private final Class<?> newArrayTreeType = findClass("com.sun.source.tree.NewArrayTree");

	private final Method arrayValueMethod = findMethod(this.newArrayTreeType, "getInitializers");

	ExpressionTree(Object instance) {
		super("com.sun.source.tree.ExpressionTree", instance);
	}

	String getKind() throws Exception {
		return findMethod("getKind").invoke(getInstance()).toString();
	}

	Object getLiteralValue() throws Exception {
		return getLiteralValue(getInstance());
	}

	private Object getLiteralValue(Object expression) throws Exception {
		return this.literalTreeType.isInstance(expression) ? this.literalValueMethod.invoke(expression) : null;
	}

	Object[] getListValues() throws Exception {
		Object instance = getInstance();
		if (this.newClassTreeType.isInstance(instance)) {
			instance = getArrayListArgument(instance);
		}
		if (!this.methodInvocationTreeType.isInstance(instance)) {
			return null;
		}
		String method = findMethod(this.methodInvocationTreeType, "getMethodSelect").invoke(instance).toString();
		if (!method.equals("List.of") && !method.equals("java.util.List.of")) {
			return null;
		}
		List<?> arguments = (List<?>) this.methodInvocationArgumentsMethod.invoke(instance);
		Object[] values = new Object[arguments.size()];
		for (int i = 0; i < arguments.size(); i++) {
			values[i] = getLiteralValue(arguments.get(i));
			if (values[i] == null) {
				return null;
			}
		}
		return values;
	}

	private Object getArrayListArgument(Object instance) throws Exception {
		String type = findMethod(this.newClassTreeType, "getIdentifier").invoke(instance).toString();
		int index = type.indexOf('<');
		String rawType = (index != -1) ? type.substring(0, index) : type;
		if (!rawType.equals("ArrayList") && !rawType.equals("java.util.ArrayList")) {
			return null;
		}
		List<?> arguments = (List<?>) findMethod(this.newClassTreeType, "getArguments").invoke(instance);
		if (arguments.size() != 1 || findMethod(this.newClassTreeType, "getClassBody").invoke(instance) != null) {
			return null;
		}
		return arguments.get(0);
	}

	Object getFactoryValue() throws Exception {
		if (this.methodInvocationTreeType.isInstance(getInstance())) {
			List<?> arguments = (List<?>) this.methodInvocationArgumentsMethod.invoke(getInstance());
			if (arguments.size() == 1) {
				return getLiteralValue(arguments.get(0));
			}
		}
		return null;
	}

	Member getSelectedMember() throws Exception {
		if (this.memberSelectTreeType.isInstance(getInstance())) {
			String expression = this.memberSelectTreeExpressionMethod.invoke(getInstance()).toString();
			String identifier = this.memberSelectTreeIdentifierMethod.invoke(getInstance()).toString();
			if (expression != null && identifier != null) {
				return new Member(expression, identifier);
			}
		}
		return null;
	}

	List<? extends ExpressionTree> getArrayExpression() throws Exception {
		if (this.newArrayTreeType.isInstance(getInstance())) {
			List<?> elements = (List<?>) this.arrayValueMethod.invoke(getInstance());
			List<ExpressionTree> result = new ArrayList<>();
			if (elements == null) {
				return result;
			}
			for (Object element : elements) {
				result.add(new ExpressionTree(element));
			}
			return result;
		}
		return null;
	}

	record Member(String expression, String identifier) {
	}

}
