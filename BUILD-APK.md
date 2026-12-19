# Building Widsign

## Build an APK with GitHub Actions
1. Create a GitHub repository named `Widsign`.
2. Upload the contents of this ZIP into the repository (the `.github/workflows/android-build.yml` file must be included).
3. Push/commit the files to the `main` or `master` branch.
4. Open the repository's **Actions** tab.
5. Select **Build Android APK** and wait for the run to finish.
6. Open the successful run and download the **Widsign-debug-apk** artifact.
7. Extract the downloaded artifact ZIP; it contains `app-debug.apk`. Install it on your Android phone.

You can also run the project in Android Studio: open the project folder, allow Gradle sync, then select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Notes
- This workflow creates a debug APK for testing, not a Play Store release.
- GitHub Actions needs internet access to download Gradle and Android dependencies.
- The first build may take several minutes.
