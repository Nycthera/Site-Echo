"""Compile against locally cached Forge libraries and run the CI test checks without Gradle.
Useful in environments where Gradle's daemon sockets are unavailable. Not a release JAR build.
"""
from pathlib import Path
import os
import subprocess

ROOT = Path(__file__).resolve().parents[1]
cache = Path.home() / '.gradle/caches'
mapped = list((cache/'forge_gradle/minecraft_user_repo').rglob('forge-1.20.1-47.4.28_mapped_official_1.20.1.jar'))
if not mapped:
    raise SystemExit('Run ./gradlew compileJava first on a machine with network access to cache Forge.')
jars = mapped + sorted((cache/'modules-2/files-2.1').rglob('*.jar'))
classpath = os.pathsep.join(map(str, jars))
output = ROOT/'build/manual-classes'
output.mkdir(parents=True, exist_ok=True)
sources = sorted((ROOT/'src/main/java').rglob('*.java'))
checks = sorted((ROOT/'src/test/java').rglob('*Checks.java'))
subprocess.run(['javac', '-proc:none', '--release', '17', '-encoding', 'UTF-8', '-cp', classpath,
                '-d', str(output), *map(str, sources + checks)], cwd=ROOT, check=True)
for name in ['StoryLogicChecks', 'StoryNbtChecks', 'SpellChecks']:
    subprocess.run(['java', '-cp', str(output) + os.pathsep + classpath, 'com.siteecho.story.' + name], cwd=ROOT, check=True)
