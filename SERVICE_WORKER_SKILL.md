How to Make a Compose Web Application Work Offline


How to Make a Compose Web Application Work Offline
Approach
After a production build, a Compose Web application consists of a standard set of static files:
index.html, JavaScript, WebAssembly, and Compose Resources.
To allow the application to load without a network connection, these files can be stored in the browser's Cache Storage in advance using a Service Worker.

Workflow:

Gradle builds the production web distribution.
A separate task copies it to a new directory.
The task recursively finds all files in the resulting distribution.
A cache version is calculated from the file names and contents.
The generated output directory receives a service-worker.js file containing the list of all files.
Service Worker registration is added to index.html.
When the application is opened for the first time, the Service Worker preloads the files into Cache Storage.
When a new build is published, the cache version changes and the old cache is deleted.
In this implementation, the Service Worker intercepts only requests for preloaded files.
Other requests, such as application API calls, continue to use the network.

A Service Worker works only in a secure context: over HTTPS or on localhost.

Gradle Task Implementation
The implementation can be placed directly in webApp/build.gradle.kts: the task depends on wasmJsBrowserDistribution, copies its output, and generates a Service Worker.

Main implementation details:

input: build/dist/wasmJs/productionExecutable;
output: build/dist/wasmJs/productionExecutableWithServiceWorker;
SHA-256 of the file paths and contents is used as the cache version;
cache.addAll() preloads the entire distribution;
skipWaiting() activates the new Service Worker immediately;
clients.claim() allows it to start controlling open pages immediately;
during activate, old caches belonging to this application are deleted.
The output directory contains service-worker.js, and registration code is added to index.html.

@DisableCachingByDefault(because = "The task manages its own content-based Service Worker cache version")
abstract class ServiceWorkerDistributionTask : DefaultTask() {
@get:InputDirectory
abstract val sourceDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun buildDistribution() {
        val source = sourceDirectory.get().asFile
        val output = outputDirectory.get().asFile

        output.deleteRecursively()
        check(source.copyRecursively(output)) {
            "Could not copy the web distribution to ${output.absolutePath}"
        }

        val distributionFiles = output
            .walkTopDown()
            .filter { it.isFile }
            .sortedBy { it.relativeTo(output).invariantSeparatorsPath }
            .toList()

        check(distributionFiles.isNotEmpty()) {
            "Web distribution is empty: ${output.absolutePath}"
        }

        val relativePaths = distributionFiles.map {
            it.relativeTo(output).invariantSeparatorsPath
        }
        val digest = MessageDigest.getInstance("SHA-256")
        distributionFiles.forEachIndexed { index, file ->
            digest.update(relativePaths[index].toByteArray())
            digest.update(0.toByte())
            digest.update(file.readBytes())
        }
        val cacheVersion = digest.digest()
            .joinToString("") { it.toUByte().toString(16).padStart(2, '0') }
            .take(16)

        val precachePaths = buildList {
            if ("index.html" in relativePaths) add("./")
            addAll(relativePaths.map { "./$it" })
        }
        val precacheEntries = precachePaths.joinToString(",\n") { "    ${it.toJsString()}" }

        output.resolve("service-worker.js").writeText(
            """
            const CACHE_PREFIX = `cmp-app-precache:${'$'}{self.registration.scope}:`;
            const CACHE_NAME = CACHE_PREFIX + ${cacheVersion.toJsString()};
            const PRECACHE_PATHS = [
            $precacheEntries
            ];
            const PRECACHE_URLS = new Set(
                PRECACHE_PATHS.map(path => new URL(path, self.location.href).href)
            );

            self.addEventListener("install", event => {
                event.waitUntil(
                    caches.open(CACHE_NAME)
                        .then(cache => cache.addAll(PRECACHE_PATHS))
                        .then(() => self.skipWaiting())
                );
            });

            self.addEventListener("activate", event => {
                event.waitUntil(
                    caches.keys()
                        .then(names => Promise.all(
                            names
                                .filter(name => name.startsWith(CACHE_PREFIX) && name !== CACHE_NAME)
                                .map(name => caches.delete(name))
                        ))
                        .then(() => self.clients.claim())
                );
            });

            self.addEventListener("fetch", event => {
                if (event.request.method !== "GET" || !PRECACHE_URLS.has(event.request.url)) return;
                event.respondWith(caches.match(event.request));
            });
            """.trimIndent() + "\n"
        )

        val indexFile = output.resolve("index.html")
        check(indexFile.isFile) { "index.html was not found in the web distribution" }

        val registration = """
            <script>
                if ("serviceWorker" in navigator) {
                    window.addEventListener("load", () => {
                        navigator.serviceWorker.register("./service-worker.js", { scope: "./" });
                    });
                }
            </script>
        """.trimIndent()
        val indexHtml = indexFile.readText()
        check("</html>" in indexHtml) { "Closing </html> tag was not found in index.html" }
        indexFile.writeText(indexHtml.replace("</html>", "$registration\n</html>"))
    }

    private fun String.toJsString(): String = buildString {
        append('"')
        this@toJsString.forEach { character ->
            when (character) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(character)
            }
        }
        append('"')
    }
}

Task Registration
tasks.register<ServiceWorkerDistributionTask>("wasmJsBrowserDistributionWithServiceWorker") {
group = "distribution"
description = "Builds the production web distribution and adds a precaching Service Worker"

    dependsOn("wasmJsBrowserDistribution")
    sourceDirectory.set(layout.buildDirectory.dir("dist/wasmJs/productionExecutable"))
    outputDirectory.set(layout.buildDirectory.dir("dist/wasmJs/productionExecutableWithServiceWorker"))
}

Local Verification
Start an HTTP server from the output directory:

cd webApp/build/dist/wasmJs/productionExecutableWithServiceWorker
python3 -m http.server 8000

Open:

http://localhost:8000/

You can verify the installation in Chrome DevTools:

Application → Service Workers — service-worker.js should be active.
Application → Cache Storage — the distribution files should be present in the cache.
After the first successful load, disable the network in DevTools and reload the page.
Preloading is performed only when a new Service Worker version is installed.
Therefore, a normal page reload does not show all files being downloaded again in the Network panel.
To test it again, delete the site data or unregister the Service Worker.

Limitations
If at least one file from the list cannot be loaded, cache.addAll() will fail the Service Worker installation.
All distribution files are added to the cache, including source maps and other auxiliary files. If necessary, they can be excluded when building distributionFiles.
This approach makes the application's shell available offline, but it does not cache external API responses or user data.
The new application version becomes available to the user after the next page visit, when the browser detects the changed service-worker.js.