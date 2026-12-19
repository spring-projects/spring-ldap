/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package io.spring.gradle;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Enumeration;

import org.apache.commons.io.FileUtils;
import org.gradle.testkit.runner.GradleRunner;

public class TestKit {
	final File buildDir;

	public TestKit(File buildDir) {
		this.buildDir = buildDir;
	}

	public File getRootDir() {
		return buildDir;
	}

	public GradleRunner withProjectDir(File projectDir) throws IOException {
		FileUtils.copyDirectory(projectDir, buildDir);
		return GradleRunner.create()
			.withProjectDir(buildDir)
			.withPluginClasspath();
	}

	public GradleRunner withProjectResource(String projectResourceName) throws IOException, URISyntaxException {
		ClassLoader classLoader = getClass().getClassLoader();
		Enumeration<URL> resources = classLoader.getResources(projectResourceName);
		if(!resources.hasMoreElements()) {
			throw new IOException("Cannot find resource " + projectResourceName + " with " + classLoader);
		}
		URL resourceUrl = resources.nextElement();
		File projectDir = Paths.get(resourceUrl.toURI()).toFile();
		return withProjectDir(projectDir);
	}
}
