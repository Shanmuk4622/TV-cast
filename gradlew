#!/bin/sh
set -eu
cd "$(dirname "$0")"
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$PWD/.local/gradle}"
export ANDROID_USER_HOME="${ANDROID_USER_HOME:-$PWD/.local/android}"
java scripts/Bootstrap.java
exec java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain "$@"
