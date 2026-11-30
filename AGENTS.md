# Agent instructions

## Releases

The `client` module is published to GitHub Packages manually (see `INTERNAL-PUBLISH-JAR.md`), and the GitHub release
is created afterwards. The last step is easy to forget, so remind the user about it.

If your changes bump the `client` version in `client/pom.xml`, or the task changes `api` or `client` code that will
be published, end your final report with a reminder: after the artifact is published, create a GitHub release whose
tag equals the client version (no `v` prefix), as described in step 4 of `INTERNAL-PUBLISH-JAR.md`.
Users can run the `/release` skill to prepare the release title and notes.
