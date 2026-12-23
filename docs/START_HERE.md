# Learn app development with Influence Studio

This guide uses your own project as the example. You do not need to understand every file before making a useful change.

## 1. What you are building

The app has two parts. The learning interface uses HTML, CSS and JavaScript. A small native Android shell uses Kotlin to display that interface and communicate with Google. Google Drive stores an optional backup of each learner's progress. It does not run the app's code.

| Language or tool | Its job here | Example |
|---|---|---|
| HTML | Describes the screen's structure | A navigation bar and a lesson dialog |
| CSS | Controls appearance and layout | Colors, spacing, mobile layout |
| JavaScript | Makes screens respond | Open a lesson, check an answer, save progress |
| Kotlin | Connects to Android services | Google sign-in and Drive authorization |
| JSON | Stores structured data | Completed lesson IDs and answers |
| XML | Describes Android configuration and resources | App permissions, theme and icon |
| Gradle | Downloads dependencies and builds Android | Turn the source into an APK or AAB |
| Git / GitHub | Records changes / hosts the project | Compare an edit or run an automated build |

## 2. Understand the folders

The Code folder in Google Drive mirrors this structure. Drive lets you inspect individual source files. Download and extract the ZIP to work on the whole project: Drive's browser interface is not an Android compiler.

| Path from the project root | Purpose | Beginner priority |
|---|---|---|
| `README.md` | Setup, current limitations and build steps | Read first |
| `app/src/main/assets/index.html` | Screen structure | Start here |
| `app/src/main/assets/style.css` | Interface design | Change colors and spacing |
| `app/src/main/assets/curriculum.js` | Lessons, scenarios and research references | Change lesson wording |
| `app/src/main/assets/app.js` | Navigation, progress and interface behavior | Read after the first three files |
| `app/src/main/assets/beginner-guide.html` | A readable version of this guide | Open in a browser |
| `app/src/main/java/com/angelo/influence/MainActivity.kt` | Android activity, Google identity and Drive calls | Advanced step |
| `app/src/main/AndroidManifest.xml` | App entry point and permissions | Learn before adding permissions |
| `app/src/main/res/values/styles.xml` | Native Android theme | Small native design changes |
| `app/src/main/res/drawable/ic_launcher.xml` | Vector app icon | Explore later |
| `app/build.gradle.kts` | Android version, package ID and dependencies | Needed for Android builds |
| `settings.gradle.kts` | Project name, modules and repositories | Usually leave alone initially |
| `build.gradle.kts` | Build plugin versions | Usually leave alone initially |
| `gradle.properties` | Build settings | Keep private keys out |
| `app/proguard-rules.pro` | Keeps the interface bridge working after shrinking | Advanced |
| `.github/workflows/android.yml` | Automated build instructions | Useful after a GitHub repository exists |
| `tests/curriculum.test.cjs` | Checks lesson data for basic mistakes | Run after edits |
| `docs/RESEARCH.md` | Source provenance and evidence limits | Read before adding claims |
| `docs/PLAY_RELEASE.md` | Steps still needed before publication | Read before publishing |
| `docs/PRIVACY_DRAFT.md` | Privacy draft requiring production review | Do not publish unchanged |
| `docs/VALIDATION.md` | What was checked and what remains unverified | Read before installing a release |

## 3. Your first five-minute change

1. Download and extract the project ZIP on your computer. Keep an unchanged copy.
2. Open the extracted folder in a code editor. Android Studio is needed later for native Android work; a text editor is enough for these first changes.
3. Open `app/src/main/assets/index.html` in a modern browser and choose **Explore interface preview**. This is a preview; it cannot use Android Google sign-in.
4. In `app.js`, find `A little insight.` and change only those words to `Learn one thing today.` Keep the surrounding punctuation and HTML tags.
5. Save the file, refresh the browser and check the home screen. You have edited the app's visible content.

If local-file restrictions prevent the preview loading, run `python3 -m http.server 8000` from the project folder and visit `http://localhost:8000/app/src/main/assets/index.html`. Windows may use `py -m http.server 8000` instead. Python is optional; a local preview server in your editor is another option.

## 4. Make a design change

Open `style.css`. The first rule defines reusable color variables. For example:

```css
--lime: #d5f3a4;
```

Try changing the value to `#c7ddff`. Save and refresh. Buttons and accents change because several rules use `var(--lime)`. Check that text is still readable. A pleasing color is useful only if the interface remains easy to use.

## 5. Understand variables, functions and events

A variable stores information. In `app.js`, `page` stores the active screen, such as `home` or `learn`.

A function groups steps into a named action. `render()` updates the visible screen. `save()` records progress. `openLesson(id)` displays a chosen lesson.

An event happens when someone interacts. A button's `onclick` function runs after a tap. In this simplified example:

```javascript
button.onclick = () => {
  page = 'learn';
  render();
};
```

The tap changes `page`, then asks the interface to redraw. This example explains the existing pattern; do not paste it by itself because `button` needs to refer to an actual HTML element.

## 6. Edit one lesson safely

Open `curriculum.js`. It contains `sources` and `lessons`. Each lesson starts as an array, then the final `.map(...)` converts the arrays into named objects.

| Array position | Meaning |
|---|---|
| 0 | Unique ID used for saving progress |
| 1 | Visible title |
| 2 | Learning path |
| 3 | Source ID, matching an entry in `sources` |
| 4 | Decorative symbol |
| 5 | Lesson explanation |
| 6 | Scenario question |
| 7 | Four answer options |
| 8 | Correct answer index: 0, 1, 2 or 3 |
| 9 | Explanation of the answer |
| 10 | Real-world practice prompt |

First change just a title or practice prompt. Keep the ID stable: stored progress depends on it. To add a lesson later, copy an existing array, give it a new unique ID and source reference, and carefully update its answer index. Update the lesson-count test when intentionally changing the curriculum size. Some descriptive counts in the interface and documentation also need updating.

Run from the project folder if Node.js is installed:

```sh
node --test tests/curriculum.test.cjs
```

These tests find some structural mistakes. They do not decide whether a psychology claim is true or an answer is educationally useful. Read the source and manually review the scenario too.

## 7. Follow the data through the app

When you answer a question, JavaScript records your first answer under the lesson ID. Local storage keeps that progress in an account-specific space. When you choose Back up now, the interface sends the progress JSON to Kotlin through `AndroidApp.drive(...)`.

Kotlin asks Google for Drive permission, then uses a short-lived access token to write a JSON file in your own Drive application data folder. The token never needs to enter the lesson interface. A restore replaces the local progress after your confirmation. The backup does not contain book chapters or a copy of your whole Drive.

Only the packaged local interface is loaded in the app's WebView. External paper links open in a separate browser. Do not change this to load arbitrary websites inside the privileged WebView: those pages must not gain access to the native bridge.

## 8. Build a phone app

The browser preview is the easiest first step. To install the Android app, open the project in Android Studio and follow the README's JDK, SDK and Gradle setup. The project does not yet include a Gradle wrapper binary; generate it with the documented command or use installed Gradle 8.11.1.

An **APK** is an Android package you can install for testing. An **AAB** is a publishing bundle used by Google Play to generate device-specific downloads. Uploading an AAB does not by itself publish the app.

Google sign-in requires your own configured Google Cloud OAuth client IDs and matching signing certificates. You can explore the browser preview before setting these up. The current native app requires Google sign-in and intentionally does not include a fake production login.

## 9. Learn in this order

| Session | Small task | What you learn |
|---|---|---|
| 1 | Change a heading | Find code and see a result |
| 2 | Change an accent color | CSS variables |
| 3 | Edit one practice prompt | Data and content |
| 4 | Read a button handler | Events and functions |
| 5 | Follow `save()` and `load()` | State and persistence |
| 6 | Inspect one test | Basic automated checks |
| 7 | Open the Android project | Native packaging |
| 8 | Configure Google access | Authentication versus authorization |
| 9 | Make a Git commit | Track a working version |
| 10 | Build and test on a phone | Check real device behavior |

For reliable learning references, use MDN's HTML/CSS/JavaScript guides, Android Developers' beginner courses and Kotlin's official documentation. You can also ask for explanations of individual functions from this project.

- https://developer.mozilla.org/en-US/docs/Learn_web_development
- https://developer.android.com/courses
- https://kotlinlang.org/docs/home.html

Start with one small change at a time. When something breaks, read the error, undo the last change if needed, and retry a smaller edit.
