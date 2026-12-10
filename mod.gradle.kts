// This mod's own build logic, applied to every target after its build.<toolchain>.gradle.kts. The other build files
// (build.*.gradle.kts, buildSrc/, settings.gradle.kts, stonecutter.gradle.kts) belong to the template and are replaced
// by a template sync (dev/template.json), so anything only this mod needs goes here or in the gradle.properties files.
//
// Most dependencies on other mods need no code: list maven coordinates in versions/<target>/gradle.properties as
// deps.compile_mods (compile against), deps.dev_mods (present in runClient / runServer and the playtests) and
// deps.dev_mods_client (runClient only: client-only mods such as Sodium).
//
// Loader plugins have no typed accessors in this file, so name configurations as strings; `t` knows the right ones.

val t = extra["target"] as ModTarget

// Examples:
//
// repositories {
//     maven("https://maven.sample.org/releases") { name = "Sample" }
// }
//
// dependencies {
//     // a library shipped inside the jar (jar-in-jar) on every target
//     "implementation"("org.sample:library:1.0")
//     t.includeConfiguration("org.sample:library:1.0")
//
//     // only some targets: t.loader ("fabric", "neoforge", "forge"), t.mc, t.matches(">=1.21 <26.1"), t.optional("deps.x")
//     // Fabric API (the template does everything with mixins): add deps.fabric_api to every Fabric target's
//     // versions/<target>/gradle.properties and "fabric-api": "*" to fabric.mod.json "depends"
//     if (t.loader == "fabric") {
//         t.modConfiguration("implementation")("net.fabricmc.fabric-api:fabric-api:${t.prop("deps.fabric_api")}")
//     }
// }

// NeoForge 26.1+: the release jar is a shell around the real mod, so the title bar is dark from the loading screen's
// first frame. NeoForge only runs a graphics bootstrapper (toni.darkwindowbar.early.EarlyWindowWatcher) from a jar in
// mods/ that it then treats as an early service and not as a mod; the mod itself rides along nested in META-INF/jarjar,
// which NeoForge loads from early service jars like any jar-in-jar. 1.21.1 and Forge 1.20.1 put such a jar in a
// separate module layer where the nested mod is never found, so they keep the plain jar (and DarkWindowBarMixinPlugin,
// a second or two into the loading screen). Dev runs use the classes, not the jar: there the watcher never runs.
if (t.loader == "neoforge" && t.matches(">=26.1")) {
    val modId = t.modId
    val early = "toni/darkwindowbar/early/**"
    val modJarDir = layout.buildDirectory.dir("modjar")
    val jar = tasks.named<Jar>("jar") {
        exclude(early)
        destinationDirectory.set(modJarDir)
    }
    val jarJarMetadata = tasks.register("shellJarMetadata") {
        val out = layout.buildDirectory.file("shelljar/META-INF/jarjar/metadata.json")
        val version = project.version.toString()
        val group = project.group.toString()
        inputs.property("version", version)
        outputs.file(out)
        doLast {
            out.get().asFile.apply { parentFile.mkdirs() }.writeText("""
                {
                  "jars": [
                    {
                      "identifier": {"group": "$group", "artifact": "$modId"},
                      "version": {"range": "[$version,)", "artifactVersion": "$version"},
                      "path": "META-INF/jarjar/$modId-$version.jar",
                      "isObfuscated": false
                    }
                  ]
                }
            """.trimIndent() + "\n")
        }
    }
    val shellJar = tasks.register<Jar>("shellJar") {
        group = "build"
        description = "The release jar: the early loading screen hook, with the mod nested inside"
        archiveBaseName.set(modId)
        archiveVersion.set(project.version.toString())
        archiveClassifier.set("")
        destinationDirectory.set(layout.buildDirectory.dir("libs"))
        from(project.extensions.getByType<SourceSetContainer>()["main"].output.classesDirs) { include(early) }
        from(rootProject.file("src/early"))
        from(rootProject.file("LICENSE.md"))
        into("META-INF/jarjar") {
            from(jar)
            from(jarJarMetadata)
        }
        manifest.attributes("FMLModType" to "LIBRARY", "Implementation-Title" to "${t.prop("mod.name")} early window",
            "Implementation-Version" to project.version.toString())
    }
    tasks.named("assemble") { dependsOn(shellJar) }
}
