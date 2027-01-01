import kotlin.reflect.KProperty
import me.modmuss50.mpp.ReleaseType

plugins {
    id("dev.kikugie.stonecutter")
    id("me.modmuss50.mod-publish-plugin") version "2.1.1"
}

stonecutter active "1.8.9-ornithe"

val modrinthLogoLink: String by project
val versionType: String by project
val githubBranch: String by project

stonecutter parameters {
    val loader = current.project.split("-")[1]

    constants {
        match(loader, "ornithe")
    }

    val shared = mutableMapOf<String, Any?>()
    extra[current.project] = shared

    class Declare<T>(private val value: T) {
        operator fun provideDelegate(thisRef: Any?, property: KProperty<*>): Declare<T> {
            shared[property.name] = value
            return this
        }

        operator fun getValue(thisRef: Any?, property: KProperty<*>): T = value
    }
    val modName by Declare(extra["mod.name"])
    val modId by Declare(extra["mod.id"])
    val modDescription by Declare(extra["mod.description"])
    val modIcon by Declare(extra["modIcon"])
    val fabricLoaderVersion by Declare(properties.getAs<String>("versions.fabricloader"))
    val oneconfigVersion by Declare(properties.getAs<String>("versions.oneconfig"))
    val rangedVersion by Declare(properties.getAs<String>("versioning") == "range")
    val maxMc by Declare(if (rangedVersion) properties.getAs<String>("mc.max") else null)
    val minecraftTarget by Declare(if (rangedVersion) "${current.version}-$maxMc" else current.version)
    val finalFileName by Declare("$modName-$version+$minecraftTarget-$loader.jar")


    val modrinthReadme by Declare(rootProject.file("README.md").readText()
        .replace("src/main/resources/assets/$modId/$modId.png", modrinthLogoLink)
    )
}

publishMods {
    github {
        accessToken.set(providers.environmentVariable("GITHUB_TOKEN"))
        repository.set("Yedelo/${project.property("mod.name")}")
        commitish.set(githubBranch)
        tagName.set(version)
        allowEmptyFiles.set(true)
        changelog.set(rootProject.file("CHANGELOG.md").readText())
        type.set(ReleaseType.of(versionType))
    }
}