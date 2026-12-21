# CI notes

The Android build uses the Android SDK preinstalled on the GitHub-hosted
Ubuntu runner, then installs the project's compile SDK platform with
`sdkmanager`. A temporary debug keystore is generated for each run and is
never stored in Git.
