/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.ssl;

import java.io.InputStream;
import java.io.OutputStream;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStoreSpi;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * Mock Security Provider for testing purposes.
 *
 * @author Cyril Dangerville
 */
public class MockKeyStoreSpi extends KeyStoreSpi {

	private static final KeyPairGenerator KEYGEN;

	static {
		try {
			KEYGEN = KeyPairGenerator.getInstance("RSA");
			KEYGEN.initialize(2048);
		}
		catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException(ex);
		}
	}

	private final Map<String, KeyPair> aliases = new HashMap<>();

	@Override
	public Key engineGetKey(String alias, char[] password) {
		final KeyPair keyPair = this.aliases.get(alias);
		return (keyPair != null) ? keyPair.getPrivate() : null;
	}

	@Override
	public Certificate[] engineGetCertificateChain(String alias) {
		return new Certificate[0];
	}

	@Override
	public Certificate engineGetCertificate(String alias) {
		throw new UnsupportedOperationException();
	}

	@Override
	public Date engineGetCreationDate(String alias) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void engineSetKeyEntry(String alias, Key key, char[] password, Certificate[] chain) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void engineSetKeyEntry(String alias, byte[] key, Certificate[] chain) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void engineSetCertificateEntry(String alias, Certificate cert) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void engineDeleteEntry(String alias) {
		throw new UnsupportedOperationException();
	}

	@Override
	public Enumeration<String> engineAliases() {
		return Collections.enumeration(this.aliases.keySet());
	}

	@Override
	public boolean engineContainsAlias(String alias) {
		this.aliases.put(alias, KEYGEN.generateKeyPair());
		return true;
	}

	@Override
	public int engineSize() {
		throw new UnsupportedOperationException();
	}

	@Override
	public boolean engineIsKeyEntry(String alias) {
		return this.aliases.containsKey(alias);
	}

	@Override
	public boolean engineIsCertificateEntry(String alias) {
		return false;
	}

	@Override
	public String engineGetCertificateAlias(Certificate cert) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void engineStore(OutputStream stream, char[] password) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void engineLoad(InputStream stream, char[] password) {
	}

}
