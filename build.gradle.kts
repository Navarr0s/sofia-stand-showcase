plugins {
    kotlin("jvm") version "2.2.10"
    application
}
repositories { mavenCentral() }
kotlin { jvmToolchain(17) }
dependencies { testImplementation("junit:junit:4.13.2") }
application { mainClass = "solutions.sofia.stand.ShowcaseKt" }
