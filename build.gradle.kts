plugins {
 id("java-library")
 id("maven-publish")
 id("net.neoforged.moddev") version "2.0.150"
 id("idea")
}

tasks.named<Wrapper>("wrapper") {
 distributionType = Wrapper.DistributionType.BIN
}

val mod_version: String by project
val modGroupId = "com.muhibiscr1t1kal"
val mod_id: String by project
val mod_name: String by project
val mod_license: String by project
val minecraft_version: String by project
val minecraft_version_range: String by project

version = mod_version
group = modGroupId

sourceSets.main {
 resources {
 srcDir("src/generated/resources")
 exclude("**/*.bbmodel")
 exclude("src/generated/**/.cache")
 }
}

repositories {
 mavenCentral()
}

base {
 archivesName.set(mod_id)
}

java {
 toolchain.languageVersion.set(JavaLanguageVersion.of(25))
 withSourcesJar()
}

neoForge {
 enable {
 neoFormVersion = "26.4.1-1"
 setDisableRecompilation(true)
 }

 runs {
 create("client") {
 client()
 }

 create("server") {
 server()
 programArgument("--nogui")
 }

 create("data") {
 clientData()
 programArguments.addAll(
 "--mod", mod_id,
 "--all",
 "--output", file("src/generated/resources/").absolutePath,
 "--existing", file("src/main/resources/").absolutePath
 )
 }

 configureEach {
 logLevel = org.slf4j.event.Level.DEBUG
 }
 }
}

val localRuntime: Configuration by configurations.creating

configurations {
 runtimeClasspath.get().extendsFrom(localRuntime)
}

dependencies {
 compileOnly("net.fabricmc:sponge-mixin:0.17.5+mixin.0.8.7")
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
 val replaceProperties = mapOf(
 "minecraft_version" to minecraft_version,
 "minecraft_version_range" to minecraft_version_range,
 "mod_id" to mod_id,
 "mod_name" to mod_name,
 "mod_license" to mod_license,
 "mod_version" to mod_version
 )
 inputs.properties(replaceProperties)
 expand(replaceProperties)
 from("src/main/templates")
 into("build/generated/sources/modMetadata")
}

sourceSets.main {
 resources.srcDir(generateModMetadata)
}

neoForge.ideSyncTask(generateModMetadata)

publishing {
 publications {
 register<MavenPublication>("mavenJava") {
 from(components["java"])
 }
 }
 repositories {
 maven {
 url = uri("${project.projectDir}/repo")
 }
 }
}

tasks.withType<JavaCompile>().configureEach {
 options.encoding = "UTF-8"
}

idea {
 module {
 isDownloadSources = true
 isDownloadJavadoc = true
    }
}