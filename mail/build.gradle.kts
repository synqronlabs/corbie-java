// The root build.gradle.kts applies the Java toolchain, JUnit 5, and test wiring
// to every subproject. The mail module needs Jackson to decode webhook and
// feedback payloads and the official NATS client for the notification consumer;
// SMTP submission itself is pure JDK.
dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.23.1")
    implementation("io.nats:jnats:2.27.0")
}
