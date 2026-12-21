# Building SEISMO 3D

The `seismo-apk-build` branch contains a GitHub Actions workflow at
`.github/workflows/android-apk.yml`.

Pushes to this branch run the unit tests and assemble a debug APK. When the
workflow succeeds, download the `SEISMO-3D-debug-apk` artifact from the
workflow run's **Artifacts** section. The artifact is temporary and is retained
for 14 days.

The debug signing key is generated on the GitHub-hosted runner and is not
committed to this repository. A release APK requires a separate private
release keystore and GitHub Actions secrets; do not commit signing keys or
passwords to the repository.
