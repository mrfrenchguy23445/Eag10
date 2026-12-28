plugins {
	id("java")
}

allprojects {
	apply(plugin = "eclipse")

	configurations.all {
		// Eaglercraft: the 1.8/1.10 sources are written against these exact library versions,
		// newer transitive versions drop APIs the vanilla code still calls and pull in
		// JVM-only classes that cannot be linked by TeaVM
		resolutionStrategy.force("com.google.guava:guava:17.0")
		resolutionStrategy.force("com.google.code.gson:gson:2.6.2")
		resolutionStrategy.force("commons-codec:commons-codec:1.23.0")
		resolutionStrategy.force("commons-io:commons-io:2.4")
	}

	repositories {
		mavenCentral()
		maven {
			name = "minecraft"
			url = uri("https://libraries.minecraft.net")
		}
	}

	plugins.withId("java") {
		java {
			toolchain {
				languageVersion = JavaLanguageVersion.of(17)
			}
		}
	}
}

java {
	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
}

sourceSets {
	named("main") {
		java.srcDirs(
			"src/main/java",
			"src/protocol-game/java",
			"src/protocol-relay/java",
			"src/platform-api/java"
		)
		java.exclude (
			"dev/redstudio/**",
			// Eaglercraft replaces the paulscode sound manager with EaglercraftSoundManager;
			// the vanilla one needs paulscode classes that are not distributed here.
			"net/minecraft/client/audio/SoundManager.java"
		)
	}
}

dependencies {
	implementation(libs.bundles.common)
	implementation("com.google.code.gson:gson:2.6.2")

	// Vanilla 1.10 client libraries: Eaglercraft replaces these at runtime with its
	// browser/platform implementations, but they are needed to compile the sources.
	implementation("org.apache.logging.log4j:log4j-api:2.0-beta9")
	implementation("org.apache.logging.log4j:log4j-core:2.0-beta9")
	implementation("com.mojang:authlib:1.5.25")
	implementation("io.netty:netty-all:4.0.32.Final")
	implementation("commons-io:commons-io:2.4")
	implementation("commons-codec:commons-codec:1.23.0")
	implementation("org.lwjgl.lwjgl:lwjgl:2.9.4-nightly-20150209")
	implementation("org.lwjgl.lwjgl:lwjgl_util:2.9.4-nightly-20150209")
	implementation("it.unimi.dsi:fastutil:7.0.12")
	implementation("net.sf.jopt-simple:jopt-simple:4.6")
	implementation("com.ibm.icu:icu4j:51.2")
	implementation("com.google.guava:guava:17.0")
	implementation("com.github.dblock:oshi-core:3.4.0")
	implementation(files("desktopRuntime/soundsystem-20120107.jar"))
}


tasks.withType<Jar> {
	entryCompression = ZipEntryCompression.STORED
	// TeaVM will fail if anything from platform-api is in the JAR
	fileTree("src/platform-api/java").visit {
		if (!isDirectory) {
			if (path.endsWith(".java")) {
				exclude(path.substring(0, path.length - 5) + ".class")
			}
		}
	}
}

tasks.withType<JavaCompile> {
	options.compilerArgs.addAll(listOf("-Xmaxerrs", "100000"))
}
