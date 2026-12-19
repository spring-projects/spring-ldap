/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.gradle.maven;

import java.util.concurrent.Callable;

import org.gradle.api.Action;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.publish.Publication;
import org.gradle.api.publish.PublishingExtension;
import org.gradle.plugins.signing.SigningExtension;
import org.gradle.plugins.signing.SigningPlugin;

public class SpringSigningPlugin implements Plugin<Project> {
	@Override
	public void apply(Project project) {
		project.getPluginManager().apply(SigningPlugin.class);
		project.getPlugins().withType(SigningPlugin.class).all(new Action<>() {
			@Override
			public void execute(SigningPlugin signingPlugin) {
				boolean hasSigningKey = project.hasProperty("signing.keyId") || project.hasProperty("signingKey");
				if (hasSigningKey) {
					sign(project);
				}
			}
		});
	}

	private void sign(Project project) {
		SigningExtension signing = project.getExtensions().findByType(SigningExtension.class);
		signing.setRequired(new Callable<Boolean>() {
			@Override
			public Boolean call() throws Exception {
				return project.getGradle().getTaskGraph().hasTask("publishArtifacts");
			}
		});
		sign(project, signing);
		project.getPlugins().withType(PublishAllJavaComponentsPlugin.class).all(new Action<>() {
			@Override
			public void execute(PublishAllJavaComponentsPlugin publishingPlugin) {
				PublishingExtension publishing = project.getExtensions().findByType(PublishingExtension.class);
				Publication maven = publishing.getPublications().getByName("mavenJava");
				signing.sign(maven);
			}
		});
	}

	private void sign(Project project, SigningExtension signing) {
		if (project.hasProperty("signing.keyId")) {
			return; // use Gradle defaults
		}
		String signingKeyId = (String) project.findProperty("signingKeyId");
		String signingKey = (String) project.findProperty("signingKey");
		String signingPassword = (String) project.findProperty("signingPassword");
		if (signingKeyId != null) {
			signing.useInMemoryPgpKeys(signingKeyId, signingKey, signingPassword);
		} else {
			signing.useInMemoryPgpKeys(signingKey, signingPassword);
		}
	}
}
