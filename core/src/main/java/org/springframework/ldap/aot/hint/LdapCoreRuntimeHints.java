/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.aot.hint;

import java.util.Collections;

import org.jspecify.annotations.Nullable;

import org.springframework.aot.hint.ExecutableMode;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;
import org.springframework.ldap.control.PagedResultsDirContextProcessor;
import org.springframework.ldap.control.SortControlDirContextProcessor;
import org.springframework.ldap.core.support.AbstractContextSource;
import org.springframework.ldap.core.support.DefaultDirObjectFactory;

/**
 * A {@link RuntimeHintsRegistrar} for LDAP Core classes.
 *
 * @author Marcus Da Coregio
 * @since 3.0
 */
class LdapCoreRuntimeHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
		hints.reflection()
			.registerType(TypeReference.of("com.sun.jndi.ldap.LdapCtxFactory"),
					(builder) -> builder.withMembers(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerType(AbstractContextSource.class, (builder) -> builder
				.withMembers(MemberCategory.INTROSPECT_DECLARED_METHODS, MemberCategory.DECLARED_FIELDS));
		hints.reflection()
			.registerType(DefaultDirObjectFactory.class,
					(builder) -> builder.withMembers(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "javax.naming.ldap.PagedResultsControl",
					(builder) -> builder.onReachableType(PagedResultsDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "com.sun.jndi.ldap.ctl.PagedResultsControl",
					(builder) -> builder.onReachableType(PagedResultsDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "javax.naming.ldap.PagedResultsResponseControl",
					(builder) -> builder.onReachableType(PagedResultsDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "com.sun.jndi.ldap.ctl.PagedResultsResponseControl",
					(builder) -> builder.onReachableType(PagedResultsDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "javax.naming.ldap.SortControl",
					(builder) -> builder.onReachableType(SortControlDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "com.sun.jndi.ldap.ctl.SortControl",
					(builder) -> builder.onReachableType(SortControlDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "javax.naming.ldap.SortResponseControl",
					(builder) -> builder.onReachableType(SortControlDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerTypeIfPresent(classLoader, "com.sun.jndi.ldap.ctl.SortResponseControl",
					(builder) -> builder.onReachableType(SortControlDirContextProcessor.class)
						.withMembers(MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
		hints.reflection()
			.registerType(TypeReference.of("javax.net.ssl.SSLSocketFactory"),
					(builder) -> builder.withMethod("getDefault", Collections.emptyList(), ExecutableMode.INVOKE)
						.onReachableType(TypeReference.of("com.sun.jndi.ldap.Connection")));
	}

}
