kotlinc -cp "app/build/intermediates/javac/debug/classes:~/.gradle/caches/modules-2/files-2.1/androidx.media3/media3-ui/1.1.1/*" get_methods.kt -include-runtime -d get_methods.jar
# actually gradle can just run a quick grep on the source tree or we can use javap
