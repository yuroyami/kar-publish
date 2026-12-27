# kar-publish

A Kotlin Toolchain plugin that publishes Kotlin Multiplatform libraries in the KAR format.

<sub>AI tools wrote much of the code, tests and documentation in this project, under the
direction and review of its author.</sub>

[![CI](https://github.com/yuroyami/kar-publish/actions/workflows/ci.yml/badge.svg)](https://github.com/yuroyami/kar-publish/actions/workflows/ci.yml)
[![Kotlin Toolchain](https://img.shields.io/badge/Kotlin_Toolchain-0.15.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlin-toolchain.org)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

A Kotlin Archive (KAR) is one file with the common code and all JS, Wasm and Native platforms of a library. The standard
format has a separate module for each platform. Kotlin Toolchain 0.15.0 can use a KAR, but its own `publish` command
cannot create one. This plugin adds that.

Fewer files help with the [publishing limits of Maven Central](https://central.sonatype.org/publish/maven-central-publishing-limits/).
These are three real libraries, without signatures and checksums:

| Library | Platforms in the KAR | Files | Size |
|---|---|---|---|
| `archivekodec` | 20 | 115 → 16 | 34.4 MB → 4.0 MB |
| `kitecanvas-pixels` | 19 | 110 → 16 | 1.8 MB → 0.3 MB |
| `kiteplayer-output` | 18 | 111 → 16 | 9.0 MB → 2.1 MB |

JVM and Android keep their own modules, as in the standard format.

## Who can use a KAR

- Kotlin Toolchain 0.15.0 or newer
- Gradle with Kotlin 2.5.0 or newer

Older versions cannot read the format. A JVM project can depend on the `<artifact>-jvm` module with any version.

## Setup

1. Copy the [`kar-publish`](kar-publish) folder into your project. The toolchain cannot load a plugin from a repository yet.

2. Register it in `project.yaml`:

   ```yaml
   modules:
     - ./kar-publish
     - ./my-library

   plugins:
     - ./kar-publish
   ```

3. Enable it in the `module.yaml` of your library. Maven Local must be in the list of repositories, also when you
   publish to another place:

   ```yaml
   repositories:
     - url: mavenLocal
       publish: true

   settings:
     publishing:
       enabled: true
       group: com.example
       version: 1.0.0
       publishSources: true

   plugins:
     kar-publish: enabled
   ```

4. Publish:

   ```bash
   ./kotlin do publishKarToMavenLocal
   ```

## Commands

A command runs for every module that enables the plugin. Add `-m my-library` to pick one.

| Command | What it does |
|---|---|
| `packKar` | Writes the publication into the `build` folder. |
| `publishKarToMavenLocal` | Installs it in Maven Local. |
| `publishKarToRepository` | Uploads it to a Maven repository. |
| `packKarForMavenCentral` | Writes the signed zip file for Maven Central and does not upload it. |
| `publishKarToMavenCentral` | Uploads that zip file to Maven Central. |

### Maven Central

> The plugin was not used with the real Maven Central yet, only with a local copy of its API. Keep
> `publishingMode: manual`, the default, for your first upload. You can then drop the upload on the
> [Central Portal](https://central.sonatype.com/publishing/deployments).

The plugin reads the same settings and environment variables as `./kotlin publish mavenCentral`:

- `KOTLIN_TOOLCHAIN_MAVEN_CENTRAL_USERNAME` and `KOTLIN_TOOLCHAIN_MAVEN_CENTRAL_PASSWORD`
- `KOTLIN_TOOLCHAIN_SIGNING_KEY`
- `KOTLIN_TOOLCHAIN_SIGNING_KEY_PASSPHRASE` and `KOTLIN_TOOLCHAIN_SIGNING_KEY_ID`, if your key needs them

`publishKarToMavenCentral` uploads each module on its own. To release several modules together, merge their zip files and
upload the result yourself:

```bash
./kotlin do packKarForMavenCentral
rm -rf build/central build/central-bundle.zip
mkdir -p build/central
for zip in build/tasks/*packKarForMavenCentral*/central-bundle.zip; do unzip -q "$zip" -d build/central; done
(cd build/central && zip -qr ../central-bundle.zip .)
```

A module without JS, Wasm or Native platforms cannot become a KAR. Do not enable the plugin there. The toolchain makes the
zip file of such a module with `./kotlin task :my-module:prepareMavenCentralBundle`.

### Another Maven repository

Set the address in `module.yaml`:

```yaml
plugins:
  kar-publish:
    enabled: true
    repository:
      url: https://maven.example.com/releases
      credentials: # leave this out for anonymous uploads
        file: creds.properties
        usernameKey: username # the name of the property, not the user name itself
        passwordKey: password
```

The plugin signs the files if `settings.publishing.signArtifacts` is `true`.

## Good to know

- **Use a new version for each change.** Toolchain 0.15.0 does not see that a KAR changed under the same version, snapshots
  included. For quick local tests, use `./kotlin publish mavenLocal`.
- **Snapshots in a remote repository work only for Gradle.** Toolchain 0.15.0 cannot download the snapshot of a KAR.
- **One machine must build all platforms**, because they go into one file. C interop for Apple platforms needs a Mac. The
  plugin stops if a platform is missing.
- **Klibs contain the paths of your source files**, in the standard format too. The compiler option
  `-Xklib-relative-path-base=/path/to/your/project` in `settings.kotlin.freeCompilerArgs` makes the paths relative.
- **Do not publish a library that depends on a local Swift package.** The plugin does not check this.
- The KAR has a copy of the `LICENSE`, `NOTICE` and `COPYING` files of your project folder.
- The plugin does not notify klibs.io, also with `notifyKlibsIo: true`.

## How it works

The toolchain does not give a plugin access to compiled klibs yet. So `packKar` runs `./kotlin publish mavenLocal` with a
temporary folder as Maven Local. Then it repacks the result into one KAR, with the file layout and metadata that the Kotlin
Gradle plugin 2.5.0 writes. Klibs that are already compiled are not compiled again.

## Development

```bash
./kotlin test -m kar-publish
```

[`samples/greeting`](samples/greeting) is a small library with C interop to try the plugin on.

## License

[Apache 2.0](LICENSE)
