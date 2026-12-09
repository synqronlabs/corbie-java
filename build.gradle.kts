import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.external.javadoc.StandardJavadocDocletOptions
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.plugins.signing.SigningExtension

allprojects {
    group = "sh.corbie"
    version = providers.gradleProperty("releaseVersion").getOrElse("4.0.0")

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "maven-publish")
    apply(plugin = "signing")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(17))
        }
    }

    dependencies {
        add("testImplementation", platform("org.junit:junit-bom:5.11.4"))
        add("testImplementation", "org.junit.jupiter:junit-jupiter")
        add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    // Compile every source set as UTF-8 so non-ASCII string literals (subjects,
    // bodies, display names) are read correctly regardless of the build host.
    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    tasks.withType<Javadoc>().configureEach {
        // Fail on broken references and malformed HTML. The `missing` group is
        // excluded because JDK doclint reports record compact constructors and
        // explicitly declared record accessors even when the record documents
        // its components via @param.
        (options as StandardJavadocDocletOptions).addBooleanOption("Xdoclint:all,-missing", true)
    }

    // --- Examples -------------------------------------------------------------
    // A separate `examples` source set, kept out of `main`: never published,
    // never bundled in the jars or fatJar, and not compiled by `build`. Compile
    // with `./gradlew :<module>:compileExamplesJava` and run a single example
    // with `./gradlew :<module>:runExample -Pexample=<fully.qualified.Main>`.
    val sourceSets = extensions.getByType<SourceSetContainer>()
    val mainSourceSet = sourceSets.getByName("main")
    val examplesSourceSet = sourceSets.create("examples") {
        java.srcDir("src/examples/java")
        compileClasspath += mainSourceSet.output
        runtimeClasspath += mainSourceSet.output
    }
    configurations.named(examplesSourceSet.implementationConfigurationName) {
        extendsFrom(configurations.getByName("implementation"))
    }
    configurations.named(examplesSourceSet.runtimeOnlyConfigurationName) {
        extendsFrom(configurations.getByName("runtimeOnly"))
    }

    tasks.register<JavaExec>("runExample") {
        group = "application"
        description = "Runs one example. Usage: ./gradlew :<module>:runExample -Pexample=<fqcn>"
        dependsOn(examplesSourceSet.classesTaskName)
        classpath = examplesSourceSet.runtimeClasspath
        mainClass.set(providers.gradleProperty("example"))
    }

    tasks.register<Jar>("sourcesJar") {
        group = "build"
        description = "Builds a jar containing the main source files."
        archiveClassifier.set("sources")
        from(project.extensions.getByType(JavaPluginExtension::class).sourceSets.getByName("main").allSource)
    }

    tasks.register<Jar>("javadocJar") {
        group = "build"
        description = "Builds a jar containing the generated javadoc."
        archiveClassifier.set("javadoc")
        from(tasks.named("javadoc"))
    }

    tasks.register<Jar>("fatJar") {
        group = "build"
        description = "Builds a jar bundling all runtime dependencies."
        archiveClassifier.set("all")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(project.extensions.getByType(JavaPluginExtension::class).sourceSets.getByName("main").output)
        val runtimeClasspath = project.configurations.getByName("runtimeClasspath")
        dependsOn(runtimeClasspath)
        from(runtimeClasspath.map { if (it.isDirectory) it else project.zipTree(it) }) {
            exclude("module-info.class")
            exclude("META-INF/versions/**")
        }
    }

    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("maven") {
                from(components["java"])
                artifact(project.tasks.named("sourcesJar"))
                artifact(project.tasks.named("javadocJar"))
                pom {
                    name.set("Corbie ${project.name} SDK")
                    description.set("Corbie ${project.name} Java SDK")
                    url.set("https://github.com/synqronlabs/corbie-java")
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                            distribution.set("repo")
                        }
                    }
                    developers {
                        developer {
                            id.set("shivam1608")
                            name.set("Shivam")
                            email.set("notshivzee@gmail.com")
                        }
                    }
                    scm {
                        connection.set("scm:git:https://github.com/synqronlabs/corbie-java.git")
                        developerConnection.set("scm:git:ssh://git@github.com/synqronlabs/corbie-java.git")
                        url.set("https://github.com/synqronlabs/corbie-java")
                    }
                }
            }
        }
    }

    // Signing is required by Maven Central but should not break local builds or
    // JitPack, which run publishToMavenLocal without a key.
    val publications = extensions.getByType(PublishingExtension::class).publications
    val signingKey = providers.gradleProperty("signingKey").orNull
    val signingPassword = providers.gradleProperty("signingPassword").orNull
    extensions.configure<SigningExtension> {
        if (signingKey != null && signingPassword != null) {
            useInMemoryPgpKeys(signingKey, signingPassword)
            sign(publications)
        }
    }
}
