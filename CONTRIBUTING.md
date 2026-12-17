# Contributing

- Keep changes focused on the browser's core workflow.
- Avoid adding analytics, ads, account systems, or background network services.
- Keep the app dark-only and the supported ABI limited to arm64-v8a.
- Put URL parsing, WebView navigation rules, and local persistence in their dedicated classes.
- Add or update unit tests when changing URL handling or stored data behavior.
- Before submitting a change, run `:app:testDebugUnitTest` and `:app:assembleDebug`.
