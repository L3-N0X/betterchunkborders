import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URL
import java.net.URLClassLoader
import me.modmuss50.mpp.ReleaseType

plugins {
//	id("fabric-loom") version "1.17-SNAPSHOT"
	id("net.fabricmc.fabric-loom") version "1.17-SNAPSHOT"
	`maven-publish`
	id("org.jetbrains.kotlin.jvm") version "2.4.20"
	id("me.modmuss50.mod-publish-plugin") version "2.0.0"
}

version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("maven_group").get()

repositories {
	// Add repositories to retrieve artifacts from in here.
	// You should only use this when depending on other mods because
	// Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
	// See https://docs.gradle.org/current/userguide/declaring_repositories.html
	// for more information about repositories.
	maven("https://maven.isxander.dev/releases") {
		name = "Xander Maven"
	}
	maven("https://maven.terraformersmc.com/") {
		name = "TerraformersMC"
	}
}

fabricApi {
	configureTests {
		createSourceSet = true
		modId = "betterchunkborders-gametest"
		enableGameTests = false
		enableClientGameTests = true
		eula = true
	}
}

loom {
	mods {
		register("betterchunkborders") {
			sourceSet(sourceSets.main.get())
		}
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
	implementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

	// YACL
	implementation("dev.isxander:yet-another-config-lib:${providers.gradleProperty("yacl_version").get()}")

	// ModMenu
	implementation("com.terraformersmc:modmenu:${providers.gradleProperty("modmenu_version").get()}")
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

kotlin {
	jvmToolchain(25)
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(25))
	}
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}

publishMods {
	file.set(tasks.jar.flatMap { it.archiveFile })
	changelog.set(providers.environmentVariable("CHANGELOG").orElse("No changelog provided"))
	type.set(
		if (version.toString().contains("beta", ignoreCase = true)) ReleaseType.BETA
		else if (version.toString().contains("alpha", ignoreCase = true)) ReleaseType.ALPHA
		else ReleaseType.STABLE
	)
	modLoaders.add("fabric")

	modrinth {
		projectId.set(providers.gradleProperty("modrinth_id"))
		accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
		minecraftVersions.add(providers.gradleProperty("minecraft_version").get())

		requires("fabric-api")
		requires("fabric-language-kotlin")
		requires("yacl")
		optional("modmenu")
	}
}







