/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

//
// This script can be used in the `pluginManagement` block of a `settings.gradle` file to provide
// support for spring maven repositories.
//
// To use the script add the following as the first line in the `pluginManagement` block:
//
//     evaluate(new File("${rootDir}/buildSrc/SpringRepositorySupport.groovy")).apply(this)
//
// You can then use `spring.mavenRepositories()` to add the Spring repositories required for the
// version being built.
//

import java.util.function.*

def apply(settings) {
	def version =  property(settings, 'version')
	def buildType = property(settings, 'spring.build-type')
	SpringRepositoriesExtension.addTo(settings.pluginManagement.repositories, version, buildType)
	settings.gradle.allprojects {
		SpringRepositoriesExtension.addTo(repositories, version, buildType)
	}
}

private def property(settings, name) {
	def value = null
	try {
		value = settings.gradle.parent?.rootProject?.findProperty(name)
	}
	catch (Exception ex) {
	}
	try {
		value = (value != null) ? value : settings.ext.find(name)
	}
	catch (Exception ex) {
	}
	value = (value != null) ? value : loadProperty(settings, name)
	return value
}

private def loadProperty(settings, name) {
	def scriptDir = new File(getClass().protectionDomain.codeSource.location.path).parent
	new File(scriptDir, "../gradle.properties").withInputStream {
		def properties = new Properties()
		properties.load(it)
		return properties.get(name)
	}
}

return this

class SpringRepositoriesExtension {

	private final def repositories
	private final def version
	private final def buildType
	private final UnaryOperator<String> environment

	@javax.inject.Inject
	SpringRepositoriesExtension(repositories, version, buildType) {
		this(repositories, version, buildType, System::getenv)
	}

	SpringRepositoriesExtension(repositories, version, buildType, environment) {
		this.repositories = repositories
		this.version = version
		this.buildType = buildType
		this.environment = environment
	}

	def mavenRepositories() {
		addRepositories { }
	}

	def mavenRepositoriesFor(version) {
		addRepositories(version) { }
	}

	def mavenRepositoriesExcludingBootGroup() {
		addRepositories { maven ->
			maven.content { content ->
				content.excludeGroup("org.springframework.boot")
			}
		}
	}

	private void addRepositories(action) {
		addRepositories(this.version, action)
	}

	private void addRepositories(version, action) {
		addReleaseTrainRepositoryIfNecessary("spring-release-train", action)
		addCommercialRepositoryIfNecessary("release", false, "/spring-enterprise-maven-prod-local", action)
		if (version.endsWith("-SNAPSHOT")) {
			addCommercialRepositoryIfNecessary("snapshot", true, "/spring-enterprise-maven-dev-local", action)
			addOssRepository("snapshot", true, "/snapshot", action)
		}
	}

	private void addOssRepository(id, snapshot, path, action) {
		def name = "spring-oss-" + id
		def url = "https://repo.spring.io" + path
		addRepository(name, snapshot, url, false, action)
	}

	private void addCommercialRepositoryIfNecessary(id, snapshot, path, action) {
		if (!"commercial".equalsIgnoreCase(this.buildType)) return
		def name = "spring-commercial-" + id
		def url = fromEnv("COMMERCIAL_%SREPO_URL", id, "https://usw1.packages.broadcom.com" + path)
		def allowInsecureProtocol = (boolean) fromEnv("ALLOW_INSECURE_COMMERCIAL_REPO", id, "false")
		def username = fromEnv("COMMERCIAL_%SREPO_USERNAME", id)
		def password = fromEnv("COMMERCIAL_%SREPO_PASSWORD", id)
		addRepository(name, snapshot, url, allowInsecureProtocol, { maven ->
			maven.credentials { credentials ->
				credentials.setUsername(username)
				credentials.setPassword(password)
			}
			action(maven)
		})
	}

	private void addReleaseTrainRepositoryIfNecessary(id, action) {
		def url = this.environment.apply("RELEASE_TRAIN_MAVEN_REPOSITORY_URL")
		if (url != null) {
			def username = this.environment.apply("RELEASE_TRAIN_MAVEN_REPOSITORY_USERNAME")
			def password = this.environment.apply("RELEASE_TRAIN_MAVEN_REPOSITORY_PASSWORD")
			addRepository(id, false, url, false, { maven ->
				maven.credentials { credentials ->
					credentials.setUsername(username)
					credentials.setPassword(password)
				}
				action(maven)
			})
		}
	}

	private void addRepository(name, snapshot, url, allowInsecureProtocol, action) {
		this.repositories.maven { maven ->
			maven.setName(name)
			maven.setUrl(url)
			maven.setAllowInsecureProtocol(allowInsecureProtocol)
			maven.mavenContent { mavenContent ->
				if (snapshot) {
					mavenContent.snapshotsOnly()
				} else {
					mavenContent.releasesOnly()
				}
			}
			action(maven)
		}
	}

	private String fromEnv(template, id) {
		return fromEnv(template, id, null)
	}

	private String fromEnv(template, id, defaultValue) {
		String value = this.environment.apply(template.formatted(id.toUpperCase() + "_"))
		value = (value != null) ? value : this.environment.apply(template.formatted(""))
		return (value != null) ? value : defaultValue
	}

	static def addTo(repositories, version, buildType) {
		repositories.extensions.create("spring", SpringRepositoriesExtension.class, repositories, version, buildType)
	}

}