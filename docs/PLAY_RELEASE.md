# Google Play release preparation

Status: not registered, submitted, or published. Prepared November 1, 2026.

1. Choose final name and unique package ID; confirm ownership and trademark availability. Influence Studio is a working name.
2. Set up your Play Console developer account, identity verification, payments if applicable, and the testing track required for that account. Do not share your Gmail password or private signing key in chat.
3. Complete Google Cloud OAuth configuration described in README, including Play app-signing certificate registration.
4. Build with SDK 36. Current official policy requires API 36 for new phone apps and updates from August 31, 2026. Recheck at submission: https://support.google.com/googleplay/android-developer/answer/11926878
5. Generate a protected upload key locally. Configure Android Studio's signed bundle wizard or secure CI signing. Do not commit keys, passwords or service-account JSON. Enable Play App Signing.
6. Test Google sign-in success/cancel/failure, account switching and restored sessions. Check airplane mode, rotation, process death, large fonts, screen reader, edge-to-edge insets and keyboard navigation.
7. Test Drive permission denial, expiry, save, restore, deletion, missing files, corrupted backups, two-device overwrite and signing-certificate mismatches. Backups are manual and last writer wins; there is no automatic conflict merge.
8. Measure APK/AAB sizes and per-device installed storage; the 150 MB installed ceiling is a target until measured. Review the dependency SDK data disclosures.
9. Publish a real privacy policy with the developer's verified contact and an external data-deletion instructions page. Fill Data Safety based on actual SDK behavior, Google's definitions, and data flows; a template is not a declaration that nothing is collected. If Google considers the app's sign-in an account-creation feature, meet its applicable account deletion requirements, including the required external link. There is no app-owned server account in this starter.
10. Complete content rating, audience selection, app access/reviewer access, ads declaration, store screenshots, icon, feature graphic, support contact and testing requirements shown by Play Console. Avoid unsupported claims such as “master manipulator” or guaranteed psychological outcomes.
11. Run a pre-launch report and internal test first. Resolve crashes, accessibility problems and policy issues, then request production review. Google determines approval.

Draft short description: Practice listening, fair negotiation, and recognizing manipulative messages.

Draft full description: Influence Studio offers 16 bite-sized lessons, everyday scenarios, practical reflection prompts, bookmarks, and progress tracking. Explore the research behind listening, negotiation, and misinformation awareness, with limitations clearly explained. Sign in with Google and optionally back up learning progress in your private Google Drive app data folder. Educational exercises are original and do not diagnose personality or guarantee social outcomes.
