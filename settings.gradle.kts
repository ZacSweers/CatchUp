/*
 * Copyright (C) 2026. Zac Sweers
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

pluginManagement {
  // Non-delegate APIs are annoyingly not public so we have to use withGroovyBuilder
  fun hasProperty(key: String): Boolean {
    return settings.withGroovyBuilder { "hasProperty"(key) as Boolean }
  }

  fun findProperty(key: String): String? {
    return if (hasProperty(key)) {
      settings.withGroovyBuilder { "getProperty"(key) as String }
    } else {
      null
    }
  }

  repositories {
    val snapshots = hasProperty("foundry.gradle.enableSnapshots")
    val local = hasProperty("catchup.config.enableMavenLocal")

    // Snapshots
    if (snapshots) {
      maven(findProperty("catchup.mavenUrls.snapshots.sonatype")!!) {
        name = "snapshots-maven-central"
        mavenContent { snapshotsOnly() }
      }
      maven(findProperty("catchup.mavenUrls.snapshots.androidx")!!) {
        name = "snapshots-androidx"
        mavenContent { snapshotsOnly() }
        content { includeGroupByRegex("androidx.*") }
      }
    }

    // MavenLocal, used when consuming a locally-installed artifact
    if (local) {
      mavenLocal()
    }

    // Keep the snapshot and local repositories eligible for these groups.
    fun ArtifactRepository.exclusiveUnlessOverridden(
      groups: Action<InclusiveRepositoryContentDescriptor>
    ) {
      if (snapshots || local) {
        content(groups)
      } else {
        exclusiveContent {
          forRepositories(this@exclusiveUnlessOverridden)
          filter(groups)
        }
      }
    }

    mavenCentral {
      // Kotlin dev and Compose builds can also come from JetBrains.
      content { includeGroupAndSubgroups("org.jetbrains") }
      exclusiveUnlessOverridden {
        includeGroupAndSubgroups("app.cash")
        includeGroupAndSubgroups("com.almworks")
        includeGroupAndSubgroups("com.apollographql")
        includeGroupAndSubgroups("com.autonomousapps")
        includeGroupAndSubgroups("com.bugsnag")
        includeGroupAndSubgroups("com.fasterxml")
        includeGroupAndSubgroups("com.fueledbycaffeine")
        includeGroupAndSubgroups("com.github")
        includeGroupAndSubgroups("com.google.auto")
        includeGroupAndSubgroups("com.google.code")
        includeGroupAndSubgroups("com.google.crypto")
        includeGroupAndSubgroups("com.google.dagger")
        includeGroupAndSubgroups("com.google.devtools")
        includeGroupAndSubgroups("com.google.errorprone")
        includeGroupAndSubgroups("com.google.flatbuffers")
        includeGroupAndSubgroups("com.google.guava")
        includeGroupAndSubgroups("com.google.j2objc")
        includeGroupAndSubgroups("com.google.jimfs")
        includeGroupAndSubgroups("com.google.protobuf")
        includeGroupAndSubgroups("com.google.testparameterinjector")
        includeGroupAndSubgroups("com.googlecode")
        includeModule("com.gradle", "develocity-gradle-plugin-adapters")
        includeGroupAndSubgroups("com.gradleup")
        includeGroupAndSubgroups("com.ibm")
        includeGroupAndSubgroups("com.osacky")
        includeGroupAndSubgroups("com.slack")
        includeGroupAndSubgroups("com.squareup")
        includeGroupAndSubgroups("com.sun")
        includeGroupAndSubgroups("com.tickaroo")
        includeGroupAndSubgroups("commons-codec")
        includeGroupAndSubgroups("commons-io")
        includeGroupAndSubgroups("commons-logging")
        includeGroupAndSubgroups("dev.drewhamilton")
        includeGroupAndSubgroups("dev.lysine")
        includeGroupAndSubgroups("dev.zacsweers.metro")
        includeGroupAndSubgroups("dev.zacsweers.moshix")
        includeGroupAndSubgroups("dev.zacsweers.redacted")
        includeGroupAndSubgroups("eu.jrie")
        includeGroupAndSubgroups("io.github")
        includeGroupAndSubgroups("io.reactivex")
        includeGroupAndSubgroups("jakarta")
        includeGroupAndSubgroups("javax")
        includeGroupAndSubgroups("net.java")
        includeGroupAndSubgroups("net.sf")
        includeGroupAndSubgroups("org.apache")
        includeGroupAndSubgroups("org.apfloat")
        includeGroupAndSubgroups("org.bitbucket")
        includeGroupAndSubgroups("org.bouncycastle")
        includeGroupAndSubgroups("org.checkerframework")
        includeGroupAndSubgroups("org.codehaus")
        includeGroupAndSubgroups("org.conscrypt")
        includeGroupAndSubgroups("org.eclipse")
        includeGroupAndSubgroups("org.glassfish")
        includeGroupAndSubgroups("org.jdom")
        includeGroupAndSubgroups("org.jgrapht")
        includeGroupAndSubgroups("org.jheaps")
        includeGroupAndSubgroups("org.jspecify")
        includeGroupAndSubgroups("org.junit")
        includeGroupAndSubgroups("org.jvnet")
        includeGroupAndSubgroups("org.ow2")
        includeGroupAndSubgroups("org.reactivestreams")
        includeGroupAndSubgroups("org.robolectric")
        includeGroupAndSubgroups("org.slf4j")
        includeGroupAndSubgroups("org.sonatype")
        includeGroupAndSubgroups("org.tensorflow")
        includeGroupAndSubgroups("org.xerial")
        includeGroupAndSubgroups("org.yaml")
        includeGroupAndSubgroups("org.zeroturnaround")
      }
    }

    google {
      // Leave the Compose compiler and R8 repositories eligible.
      content {
        includeGroupAndSubgroups("androidx")
        includeGroupAndSubgroups("com.android")
      }
      exclusiveUnlessOverridden {
        includeGroupAndSubgroups("com.google.testing")
      }
    }

    // Kotlin dev (previously bootstrap) repository, useful for testing against Kotlin dev builds.
    // Usually only tested on CI shadow jobs
    // https://kotlinlang.slack.com/archives/C0KLZSCHF/p1616514468003200?thread_ts=1616509748.001400&cid=C0KLZSCHF
    maven(findProperty("catchup.mavenUrls.kotlinDev")!!) {
      name = "Kotlin-Bootstrap"
      content {
        // this repository *only* contains Kotlin artifacts (don't try others here)
        includeGroupByRegex("org\\.jetbrains.*")
      }
    }

    // Pre-release artifacts of compose-compiler, used to test with future Kotlin versions
    // https://androidx.dev/storage/compose-compiler/repository
    maven("https://androidx.dev/storage/compose-compiler/repository/") {
      name = "compose-compiler"
      content {
        // this repository *only* contains compose-compiler artifacts
        includeGroup("androidx.compose.compiler")
      }
    }

    // R8 repo for R8/D8 releases
    exclusiveContent {
      forRepository {
        maven("https://storage.googleapis.com/r8-releases/raw") { name = "R8-releases" }
      }
      filter { includeModule("com.android.tools", "r8") }
    }

    // JB Compose Repo
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev") {
      name = "Compose-JB"
      content { includeGroupAndSubgroups("org.jetbrains.compose") }
    }

    gradlePluginPortal {
      exclusiveUnlessOverridden {
        includeModule("com.gradle", "develocity-gradle-plugin")
        includeGroupAndSubgroups("com.gradle.develocity")
        includeGroupAndSubgroups("com.jraska")
        includeGroupAndSubgroups("gradle")
        includeGroupAndSubgroups("org.gradle")
      }
    }
  }
}

dependencyResolutionManagement {
  versionCatalogs {
    if (System.getenv("DEP_OVERRIDES") == "true") {
      val overrides = System.getenv().filterKeys { it.startsWith("DEP_OVERRIDE_") }
      for (catalog in this) {
        for ((key, value) in overrides) {
          // Case-sensitive, don't adjust it after removing the prefix!
          val catalogKey = key.removePrefix("DEP_OVERRIDE_")
          println("Overriding $catalogKey with $value")
          catalog.version(catalogKey, value)
        }
      }
    }
  }

  // Always use repositories we define here and fail if any per-project plugin attempts to source
  // from their own. We want to keep this a (mostly) hermetic environment and keep repo declarations
  // consolidated in one place!
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

  // Non-delegate APIs are annoyingly not public so we have to use withGroovyBuilder
  fun hasProperty(key: String): Boolean {
    return settings.withGroovyBuilder { "hasProperty"(key) as Boolean }
  }

  fun findProperty(key: String): String? {
    return if (hasProperty(key)) {
      settings.withGroovyBuilder { "getProperty"(key) as String }
    } else {
      null
    }
  }

  repositories {
    // Repos are declared roughly in order of likely to hit.

    // Snapshots/local go first in order to preempt other repos that may contain unscrupulous
    // snapshot artifacts

    val snapshots = hasProperty("foundry.gradle.enableSnapshots")
    val local = hasProperty("catchup.config.enableMavenLocal")

    // Snapshots
    if (snapshots) {
      maven(findProperty("catchup.mavenUrls.snapshots.sonatype")!!) {
        name = "snapshots-maven-central"
        mavenContent { snapshotsOnly() }
      }
      maven(findProperty("catchup.mavenUrls.snapshots.androidx")!!) {
        name = "snapshots-androidx"
        mavenContent { snapshotsOnly() }
        content { includeGroupByRegex("androidx.*") }
      }
    }

    // MavenLocal, used when consuming a locally-installed artifact
    if (local) {
      mavenLocal()
    }

    // Keep the snapshot and local repositories eligible for these groups.
    fun ArtifactRepository.exclusiveUnlessOverridden(
      groups: Action<InclusiveRepositoryContentDescriptor>
    ) {
      if (snapshots || local) {
        content(groups)
      } else {
        exclusiveContent {
          forRepositories(this@exclusiveUnlessOverridden)
          filter(groups)
        }
      }
    }

    mavenCentral {
      // Kotlin dev and Compose builds can also come from JetBrains.
      content { includeGroupAndSubgroups("org.jetbrains") }
      exclusiveUnlessOverridden {
        includeGroupAndSubgroups("app.cash")
        includeGroupAndSubgroups("co.touchlab")
        includeGroupAndSubgroups("com.apollographql")
        includeGroupAndSubgroups("com.benasher44")
        includeGroupAndSubgroups("com.bugsnag")
        includeGroupAndSubgroups("com.facebook")
        includeGroupAndSubgroups("com.getkeepsafe")
        includeGroupAndSubgroups("com.github")
        includeGroupAndSubgroups("com.google.accompanist")
        includeGroupAndSubgroups("com.google.auto")
        includeGroupAndSubgroups("com.google.code")
        includeGroupAndSubgroups("com.google.dagger")
        includeGroupAndSubgroups("com.google.devtools")
        includeGroupAndSubgroups("com.google.errorprone")
        includeGroupAndSubgroups("com.google.guava")
        includeGroupAndSubgroups("com.google.j2objc")
        includeGroupAndSubgroups("com.google.jimfs")
        includeGroupAndSubgroups("com.google.protobuf")
        includeGroupAndSubgroups("com.google.truth")
        includeGroupAndSubgroups("com.gradleup")
        includeGroupAndSubgroups("com.jakewharton")
        includeGroupAndSubgroups("com.mattprecious")
        includeGroupAndSubgroups("com.mikepenz")
        includeGroupAndSubgroups("com.serjltt")
        includeGroupAndSubgroups("com.slack")
        includeGroupAndSubgroups("com.squareup")
        includeGroupAndSubgroups("com.sun")
        includeGroupAndSubgroups("com.tickaroo")
        includeGroupAndSubgroups("commons-codec")
        includeGroupAndSubgroups("commons-io")
        includeGroupAndSubgroups("commons-logging")
        includeGroupAndSubgroups("dev.chrisbanes")
        includeGroupAndSubgroups("dev.drewhamilton")
        includeGroupAndSubgroups("dev.lysine")
        includeGroupAndSubgroups("dev.zacsweers")
        includeGroupAndSubgroups("io.coil-kt")
        includeGroupAndSubgroups("io.github")
        includeGroupAndSubgroups("io.netty")
        includeGroupAndSubgroups("jakarta")
        includeGroupAndSubgroups("javax")
        includeGroupAndSubgroups("junit")
        includeGroupAndSubgroups("me")
        includeGroupAndSubgroups("net.java")
        includeGroupAndSubgroups("net.sf")
        includeGroupAndSubgroups("org.apache")
        includeGroupAndSubgroups("org.bouncycastle")
        includeGroupAndSubgroups("org.checkerframework")
        includeGroupAndSubgroups("org.eclipse")
        includeGroupAndSubgroups("org.glassfish")
        includeGroupAndSubgroups("org.hamcrest")
        includeGroupAndSubgroups("org.jsoup")
        includeGroupAndSubgroups("org.jspecify")
        includeGroupAndSubgroups("org.junit")
        includeGroupAndSubgroups("org.jvnet")
        includeGroupAndSubgroups("org.ow2")
        includeGroupAndSubgroups("org.sonatype")
        includeGroupAndSubgroups("org.unbescape")
        includeGroupAndSubgroups("org.xerial")
        includeGroupAndSubgroups("ru")
      }
    }

    google {
      // Leave the Compose compiler and R8 repositories eligible.
      content {
        includeGroupAndSubgroups("androidx")
        includeGroupAndSubgroups("com.android")
      }
      exclusiveUnlessOverridden {
        includeGroupAndSubgroups("com.google.android")
        includeGroupAndSubgroups("com.google.firebase")
      }
    }

    // Kotlin dev (previously bootstrap) repository, useful for testing against Kotlin dev builds.
    // Usually only tested on CI shadow jobs
    // https://kotlinlang.slack.com/archives/C0KLZSCHF/p1616514468003200?thread_ts=1616509748.001400&cid=C0KLZSCHF
    maven(findProperty("catchup.mavenUrls.kotlinDev")!!) {
      name = "Kotlin-Bootstrap"
      content {
        // this repository *only* contains Kotlin artifacts (don't try others here)
        includeGroupByRegex("org\\.jetbrains.*")
      }
    }

    // Pre-release artifacts of compose-compiler, used to test with future Kotlin versions
    // https://androidx.dev/storage/compose-compiler/repository
    maven("https://androidx.dev/storage/compose-compiler/repository/") {
      name = "compose-compiler"
      content {
        // this repository *only* contains compose-compiler artifacts
        includeGroup("androidx.compose.compiler")
      }
    }

    // R8 repo for R8/D8 releases
    exclusiveContent {
      forRepository {
        maven("https://storage.googleapis.com/r8-releases/raw") { name = "R8-releases" }
      }
      filter { includeModule("com.android.tools", "r8") }
    }

    // JB Compose Repo
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev") {
      name = "Compose-JB"
      content { includeGroupAndSubgroups("org.jetbrains.compose") }
    }
  }
}

plugins {
  id("com.gradle.develocity") version "4.6.2"
  id("com.fueledbycaffeine.spotlight") version "1.8.0"
}

develocity {
  buildScan {
    publishing {
      onlyIf { true }
      termsOfUseAgree = "yes"
      termsOfUseUrl = "https://gradle.com/terms-of-service"
    }

    tag(if (System.getenv("CI").isNullOrBlank()) "Local" else "CI")
    obfuscation {
      username { "redacted" }
      hostname { "redacted" }
      ipAddresses { addresses -> addresses.map { _ -> "0.0.0.0" } }
    }
  }
}

rootProject.name = "CatchUp"

inline fun configureIncludedBuild(key: String, body: (path: String) -> Unit) {
  System.getProperty("catchup.include-build.$key")?.let(body)
}

// See comments on systemProp.catchup.include-build.foundry property in gradle.properties
configureIncludedBuild("foundry") { path ->
  println("including build $path")
  includeBuild(path) {
    dependencySubstitution {
      substitute(module("com.slack.foundry:gradle-plugin"))
        .using(project(":platforms:gradle:foundry-gradle-plugin"))
      substitute(module("com.slack.foundry:agp-handler-api"))
        .using(project(":platforms:gradle:agp-handlers:agp-handler-api"))
      substitute(module("com.slack.foundry:foundry-common")).using(project(":tools:foundry-common"))
      substitute(module("com.slack.foundry:skippy")).using(project(":tools:skippy"))
      substitute(module("com.slack.foundry:tracing")).using(project(":tools:tracing"))
    }
  }
}

// See comments on systemProp.catchup.include-build.dagp property in gradle.properties
configureIncludedBuild("dagp") { path ->
  includeBuild(path) {
    dependencySubstitution {
      substitute(module("com.autonomousapps:dependency-analysis-gradle-plugin")).using(project(":"))
    }
  }
}

// See comments on systemProp.catchup.include-build.anvil property in gradle.properties
configureIncludedBuild("anvil") { path ->
  includeBuild(path) {
    dependencySubstitution {
      substitute(module("com.squareup.anvil:compiler")).using(project(":compiler"))
    }
  }
}

// https://docs.gradle.org/5.6/userguide/groovy_plugin.html#sec:groovy_compilation_avoidance
enableFeaturePreview("GROOVY_COMPILATION_AVOIDANCE")

// https://github.com/gradle/gradle/blob/9a08b2368ca049a33783781c7810a7d2f4aaeab2/subprojects/docs/src/docs/userguide/running-builds/configuration_cache.adoc#stable-configuration-cache
enableFeaturePreview("STABLE_CONFIGURATION_CACHE")
