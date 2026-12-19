/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.ldap;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import javax.naming.directory.InitialDirContext;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the NamingException class.
 *
 * @author Ulrik Sandberg
 */
public class NamingExceptionTests {

	private ByteArrayOutputStream byteArrayOutputStream;

	@Test
	public void testNamingExceptionWithNonSerializableResolvedObj() throws Exception {
		javax.naming.NameAlreadyBoundException wrappedException = new javax.naming.NameAlreadyBoundException(
				"some error");
		wrappedException.setResolvedObj(new InitialDirContext());
		NamingException exception = new NameAlreadyBoundException(wrappedException);
		writeToStream(exception);
		NamingException deSerializedException = readFromStream();
		assertThat(exception.getResolvedObj())
			.withFailMessage("Original exception resolvedObj after serialization should not be null")
			.isNotNull();
		assertThat(deSerializedException.getResolvedObj())
			.withFailMessage("De-serialized exception resolvedObj should be null")
			.isNull();
	}

	private NamingException readFromStream() throws IOException, ClassNotFoundException {
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(this.byteArrayOutputStream.toByteArray());
		ObjectInputStream in = new ObjectInputStream(byteArrayInputStream);
		NamingException deSerializedException;
		try {
			deSerializedException = (NamingException) in.readObject();
		}
		finally {
			in.close();
		}
		return deSerializedException;
	}

	private void writeToStream(NamingException exception) throws IOException {
		this.byteArrayOutputStream = new ByteArrayOutputStream();
		ObjectOutputStream out = new ObjectOutputStream(this.byteArrayOutputStream);
		try {
			out.writeObject(exception);
			out.flush();
		}
		finally {
			out.close();
		}
	}

}
