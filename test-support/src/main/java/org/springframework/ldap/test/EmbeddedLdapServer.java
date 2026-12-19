/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap.test;

import java.io.File;
import java.nio.file.Files;

import org.apache.commons.io.FileUtils;
import org.apache.directory.server.core.DefaultDirectoryService;
import org.apache.directory.server.core.DirectoryService;
import org.apache.directory.server.core.entry.ServerEntry;
import org.apache.directory.server.core.partition.impl.btree.jdbm.JdbmPartition;
import org.apache.directory.server.ldap.LdapServer;
import org.apache.directory.server.protocol.shared.transport.TcpTransport;
import org.apache.directory.shared.ldap.name.LdapDN;

/**
 * Helper class for embedded Apache Directory Server. The server listens only on the
 * loopback interface.
 *
 * @author Mattias Hellborg Arthursson
 * @since 1.3.2
 */
public final class EmbeddedLdapServer {

	private final DirectoryService directoryService;

	private final LdapServer ldapServer;

	private final File workingDirectory;

	private EmbeddedLdapServer(DirectoryService directoryService, LdapServer ldapServer, File workingDirectory) {
		this.directoryService = directoryService;
		this.ldapServer = ldapServer;
		this.workingDirectory = workingDirectory;
	}

	public static EmbeddedLdapServer newEmbeddedServer(String defaultPartitionName, String defaultPartitionSuffix,
			int port) throws Exception {
		File workingDirectory = Files.createTempDirectory("apacheds-test").toFile();
		DefaultDirectoryService directoryService = null;
		try {
			directoryService = new DefaultDirectoryService();
			directoryService.setShutdownHookEnabled(true);
			directoryService.setAllowAnonymousAccess(true);

			directoryService.setWorkingDirectory(workingDirectory);
			directoryService.getChangeLog().setEnabled(false);

			JdbmPartition partition = new JdbmPartition();
			partition.setId(defaultPartitionName);
			partition.setSuffix(defaultPartitionSuffix);
			directoryService.addPartition(partition);

			directoryService.startup();

			// Inject the apache root entry if it does not already exist
			if (!directoryService.getAdminSession().exists(partition.getSuffixDn())) {
				ServerEntry entry = directoryService.newEntry(new LdapDN(defaultPartitionSuffix));
				entry.add("objectClass", "top", "domain", "extensibleObject");
				entry.add("dc", defaultPartitionName);
				directoryService.getAdminSession().add(entry);
			}

			LdapServer ldapServer = new LdapServer();
			ldapServer.setDirectoryService(directoryService);

			TcpTransport ldapTransport = new TcpTransport("127.0.0.1", port);
			ldapServer.setTransports(ldapTransport);
			ldapServer.start();

			return new EmbeddedLdapServer(directoryService, ldapServer, workingDirectory);
		}
		catch (Exception ex) {
			if (directoryService != null) {
				try {
					directoryService.shutdown();
				}
				catch (Exception suppressed) {
					ex.addSuppressed(suppressed);
				}
			}
			FileUtils.deleteQuietly(workingDirectory);
			throw ex;
		}
	}

	public void shutdown() throws Exception {
		try {
			this.ldapServer.stop();
			this.directoryService.shutdown();
		}
		finally {
			FileUtils.deleteDirectory(this.workingDirectory);
		}
	}

}
