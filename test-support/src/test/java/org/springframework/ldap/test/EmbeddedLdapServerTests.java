/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ldap.test;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class EmbeddedLdapServerTests {

	private EmbeddedLdapServer server;

	@AfterEach
	void tearDown() throws Exception {
		if (this.server != null) {
			this.server.shutdown();
		}
	}

	@Test
	void defaultServerDoesNotListenOnNonLoopbackAddress() throws Exception {
		InetAddress external = findNonLoopbackAddress();
		assumeTrue(external != null);
		int port = freePort();
		this.server = EmbeddedLdapServer.newEmbeddedServer("test", "dc=jayway,dc=se", port);

		assertThat(canConnect(InetAddress.getLoopbackAddress(), port)).isTrue();
		assertThat(canConnect(external, port)).isFalse();
	}

	@Test
	void defaultServerAcceptsAdminBind() throws Exception {
		int port = freePort();
		this.server = EmbeddedLdapServer.newEmbeddedServer("test", "dc=jayway,dc=se", port);

		search(port, "uid=admin,ou=system", "secret");
	}

	private void search(int port, String principal, String credentials) throws NamingException {
		Hashtable<String, Object> env = new Hashtable<>();
		env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
		env.put(Context.PROVIDER_URL, "ldap://127.0.0.1:" + port + "/dc=jayway,dc=se");
		if (principal != null) {
			env.put(Context.SECURITY_AUTHENTICATION, "simple");
			env.put(Context.SECURITY_PRINCIPAL, principal);
			env.put(Context.SECURITY_CREDENTIALS, credentials);
		}
		else {
			env.put(Context.SECURITY_AUTHENTICATION, "none");
		}
		DirContext ctx = new InitialDirContext(env);
		try {
			ctx.getAttributes("");
		}
		finally {
			ctx.close();
		}
	}

	private static boolean canConnect(InetAddress address, int port) {
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress(address, port), 1000);
			return true;
		}
		catch (Exception ex) {
			return false;
		}
	}

	private static InetAddress findNonLoopbackAddress() throws Exception {
		for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
			if (!nic.isUp() || nic.isLoopback()) {
				continue;
			}
			for (InetAddress address : Collections.list(nic.getInetAddresses())) {
				if (address instanceof java.net.Inet4Address && !address.isLinkLocalAddress()) {
					return address;
				}
			}
		}
		return null;
	}

	private static int freePort() throws Exception {
		try (ServerSocket socket = new ServerSocket(0)) {
			return socket.getLocalPort();
		}
	}

}
